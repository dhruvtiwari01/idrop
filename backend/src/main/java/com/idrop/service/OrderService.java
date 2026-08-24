package com.idrop.service;

import com.idrop.dsa.*;
import com.idrop.dto.*;
import com.idrop.entity.*;
import com.idrop.exception.AppException;
import com.idrop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final DeliveryAgentRepository agentRepository;
    private final PredictionRecordRepository predictionRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final DijkstraRouteOptimizer routeOptimizer;
    private final AgentPriorityQueue agentQueue;
    private final EtaPredictionService etaPredictionService;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    @CacheEvict(value = "orders", allEntries = true)
    public OrderResponse create(CreateOrderRequest request, String email) {
        AppUser user = userRepository.findByEmail(email).orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
        var route = routeOptimizer.shortestPath(routeOptimizer.coordinateToNode(request.pickupLat(), request.pickupLng()), routeOptimizer.coordinateToNode(request.dropLat(), request.dropLng()));
        long activeOrders = activeOrderCount();
        var prediction = etaPredictionService.predict(route.distanceKm(), activeOrders);
        DeliveryOrder order = DeliveryOrder.builder()
                .orderNumber("ORD-" + System.currentTimeMillis()).user(user)
                .pickupAddress(request.pickupAddress()).pickupLat(request.pickupLat()).pickupLng(request.pickupLng())
                .dropAddress(request.dropAddress()).dropLat(request.dropLat()).dropLng(request.dropLng())
                .amount(request.amount()).itemCount(request.itemCount()).status(OrderStatus.PENDING)
                .routeDistanceKm(route.distanceKm()).predictedEtaMinutes(prediction.minutes()).explainabilityReason(prediction.reason()).build();
        orderRepository.save(order);
        predictionRepository.save(PredictionRecord.builder().order(order).distanceKm(route.distanceKm()).activeOrdersAtPrediction(activeOrders)
                .predictedMinutes(prediction.minutes()).reason(prediction.reason()).build());
        history(order, null, OrderStatus.PENDING, user, "Order created. Optimized route: " + route.path());
        assignBestAgent(order);
        publish(order, "Order created. " + prediction.reason());
        return toResponse(order);
    }

    @Transactional
    @CacheEvict(value = "orders", allEntries = true)
    public OrderResponse updateStatus(Long id, UpdateOrderStatusRequest request, String email) {
        DeliveryOrder order = orderRepository.findById(id).orElseThrow(() -> new AppException("Order not found", HttpStatus.NOT_FOUND));
        AppUser user = userRepository.findByEmail(email).orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
        OrderStatus old = order.getStatus();
        validate(old, request.status(), user.getRole());
        order.setStatus(request.status());
        if (request.status() == OrderStatus.DELIVERED) {
            order.setDeliveredAt(Instant.now());
            if (order.getAgent() != null) {
                DeliveryAgent agent = order.getAgent();
                agent.setActiveOrders(Math.max(0, agent.getActiveOrders() - 1));
                agent.setCompletedOrders(agent.getCompletedOrders() + 1);
            }
        }
        orderRepository.save(order);
        if (request.status() == OrderStatus.DELIVERED) updateLearning(order);
        history(order, old, request.status(), user, request.note());
        publish(order, "Status changed to " + request.status());
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "orders", key = "#id")
    public OrderResponse get(Long id) {
        return toResponse(orderRepository.findById(id).orElseThrow(() -> new AppException("Order not found", HttpStatus.NOT_FOUND)));
    }

    @Transactional(readOnly = true) public List<OrderResponse> mine(String email) { return orderRepository.findByUserEmailOrderByCreatedAtDesc(email).stream().map(this::toResponse).toList(); }
    @Transactional(readOnly = true) public List<OrderResponse> all() { return orderRepository.findAll().stream().map(this::toResponse).toList(); }
    @Transactional(readOnly = true) public List<OrderResponse> agentOrders(String email) { return orderRepository.findByAgentUserEmailOrderByCreatedAtDesc(email).stream().map(this::toResponse).toList(); }
    @Transactional(readOnly = true) public long activeOrderCount() { return orderRepository.countByStatusIn(Arrays.asList(OrderStatus.PENDING, OrderStatus.ASSIGNED, OrderStatus.PICKED_UP, OrderStatus.IN_TRANSIT)); }

    private void assignBestAgent(DeliveryOrder order) {
        agentQueue.bestAgent(agentRepository.findAssignableAgents(), order.getPickupLat(), order.getPickupLng()).ifPresent(agent -> {
            order.setAgent(agent);
            order.setStatus(OrderStatus.ASSIGNED);
            order.setAssignedAt(Instant.now());
            agent.setActiveOrders(agent.getActiveOrders() + 1);
            history(order, OrderStatus.PENDING, OrderStatus.ASSIGNED, null, "Priority queue selected least loaded nearest agent");
            publish(order, "Assigned to " + agent.getUser().getName());
        });
    }

    private void validate(OrderStatus oldStatus, OrderStatus newStatus, Role role) {
        if (role == Role.ADMIN) return;
        if ((role == Role.CUSTOMER || role == Role.USER) && newStatus == OrderStatus.CANCELLED && (oldStatus == OrderStatus.PENDING || oldStatus == OrderStatus.ASSIGNED)) return;
        if ((role == Role.RIDER || role == Role.AGENT) && ((oldStatus == OrderStatus.ASSIGNED && newStatus == OrderStatus.PICKED_UP) || (oldStatus == OrderStatus.PICKED_UP && newStatus == OrderStatus.IN_TRANSIT) || (oldStatus == OrderStatus.IN_TRANSIT && newStatus == OrderStatus.DELIVERED))) return;
        throw new AppException("Status change not allowed for your role", HttpStatus.FORBIDDEN);
    }

    private void updateLearning(DeliveryOrder order) {
        predictionRepository.findByOrderId(order.getId()).ifPresent(record -> {
            record.setActualMinutes(order.getActualDeliveryMinutes() == null ? order.getPredictedEtaMinutes() : order.getActualDeliveryMinutes());
            predictionRepository.save(record);
        });
    }

    private void history(DeliveryOrder order, OrderStatus oldStatus, OrderStatus newStatus, AppUser user, String note) {
        historyRepository.save(OrderStatusHistory.builder().order(order).oldStatus(oldStatus).newStatus(newStatus).changedBy(user).note(note).build());
    }

    private void publish(DeliveryOrder order, String message) {
        Double lat = order.getAgent() == null ? null : order.getAgent().getCurrentLat();
        Double lng = order.getAgent() == null ? null : order.getAgent().getCurrentLng();
        messagingTemplate.convertAndSend("/topic/orders/" + order.getOrderNumber(), new TrackingMessage(order.getOrderNumber(), order.getStatus().name(), message, order.getPredictedEtaMinutes(), lat, lng, Instant.now()));
    }

    public OrderResponse toResponse(DeliveryOrder o) {
        return new OrderResponse(o.getId(), o.getOrderNumber(), o.getUser().getName(), o.getAgent() == null ? null : o.getAgent().getUser().getName(), o.getPickupAddress(), o.getDropAddress(), o.getStatus().name(), o.getAmount(), o.getItemCount(), o.getRouteDistanceKm(), o.getPredictedEtaMinutes(), o.getActualDeliveryMinutes(), o.getExplainabilityReason(), o.getAgent() == null ? null : o.getAgent().getCurrentLat(), o.getAgent() == null ? null : o.getAgent().getCurrentLng(), o.getCreatedAt());
    }
}
