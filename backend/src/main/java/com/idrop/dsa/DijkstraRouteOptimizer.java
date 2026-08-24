package com.idrop.dsa;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class DijkstraRouteOptimizer {
    private final Map<Integer, List<Edge>> graph = new HashMap<>();

    public DijkstraRouteOptimizer() {
        for (int i = 0; i < 12; i++) graph.put(i, new ArrayList<>());
        add(0,1,2.0); add(1,2,2.5); add(2,3,2.0); add(3,4,3.0); add(4,5,2.2);
        add(0,6,3.5); add(6,7,1.8); add(7,5,2.6); add(1,7,2.2); add(2,8,1.4);
        add(8,9,2.1); add(9,5,1.9); add(3,10,2.4); add(10,11,2.0); add(11,5,1.6);
    }

    private void add(int a, int b, double km) {
        graph.get(a).add(new Edge(b, km));
        graph.get(b).add(new Edge(a, km));
    }

    public int coordinateToNode(double lat, double lng) {
        return Math.abs(Objects.hash(Math.round(lat * 100), Math.round(lng * 100))) % graph.size();
    }

    public RouteResult shortestPath(int source, int target) {
        double[] dist = new double[graph.size()];
        int[] prev = new int[graph.size()];
        Arrays.fill(dist, Double.MAX_VALUE);
        Arrays.fill(prev, -1);
        dist[source] = 0;
        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingDouble(Node::distance));
        pq.add(new Node(source, 0));
        while (!pq.isEmpty()) {
            Node current = pq.poll();
            if (current.distance() > dist[current.id()]) continue;
            for (Edge edge : graph.get(current.id())) {
                double next = current.distance() + edge.weightKm();
                if (next < dist[edge.to()]) {
                    dist[edge.to()] = next;
                    prev[edge.to()] = current.id();
                    pq.add(new Node(edge.to(), next));
                }
            }
        }
        List<Integer> path = new ArrayList<>();
        for (int at = target; at != -1; at = prev[at]) path.add(at);
        Collections.reverse(path);
        return new RouteResult(Math.round(dist[target] * 10.0) / 10.0, path);
    }

    private record Edge(int to, double weightKm) { }
    private record Node(int id, double distance) { }
    public record RouteResult(double distanceKm, List<Integer> path) { }
}
