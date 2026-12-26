const API = "https://idrop-production.up.railway.app";
let token = localStorage.getItem("token") || "";
let role = localStorage.getItem("role") || "";
let name = localStorage.getItem("name") || "";
let lastOrders = [];
let stompClient = null;
let leafletMap = null;
let pickupMarker = null;
let dropMarker = null;
let agentMarker = null;
let routeLayer = null;
let agentAnimation = null;
let googleMap = null;
let googlePickupMarker = null;
let googleDropMarker = null;
let googleAgentMarker = null;
let googleRouteLine = null;
let googleMapsLoader = null;
let lastStats = null;
let ordersChart = null;
let efficiencyChart = null;

const $ = (id) => document.getElementById(id);
const page = document.body.dataset.page || "dashboard";
const authHeaders = () => ({
  "Content-Type": "application/json",
  Authorization: `Bearer ${token}`,
});
const isCustomerRole = () => role === "CUSTOMER" || role === "USER";
const isRiderRole = () => role === "RIDER" || role === "AGENT";

function show(message) {
  const box = $("liveBox");
  if (!box) return;
  box.textContent =
    typeof message === "string" ? message : JSON.stringify(message, null, 2);
}

function updateSession() {
  const label = $("sessionLabel");
  if (label) label.textContent = token ? `${name} (${role})` : "Not logged in";
}

async function api(path, options = {}) {
  const response = await fetch(API + path, options);
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data.error || `HTTP ${response.status}`);
  return data;
}

function bindEvents() {
  $("loginForm")?.addEventListener("submit", async (event) => {
    event.preventDefault();
    try {
      saveAuth(
        await api("/api/auth/login", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(Object.fromEntries(new FormData(event.target))),
        }),
      );
    } catch (error) {
      show(error.message);
    }
  });

  $("registerForm")?.addEventListener("submit", async (event) => {
    event.preventDefault();
    try {
      saveAuth(
        await api("/api/auth/register", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(Object.fromEntries(new FormData(event.target))),
        }),
      );
    } catch (error) {
      show(error.message);
    }
  });

  $("logoutBtn")?.addEventListener("click", () => {
    localStorage.clear();
    token = "";
    role = "";
    name = "";
    updateSession();
    if ($("orders")) $("orders").innerHTML = "";
    show("Logged out. Come back soon, the dashboard has separation anxiety.");
  });

  $("orderForm")?.addEventListener("submit", async (event) => {
    event.preventDefault();
    const body = Object.fromEntries(new FormData(event.target));
    [
      "pickupLat",
      "pickupLng",
      "dropLat",
      "dropLng",
      "amount",
      "itemCount",
    ].forEach((key) => {
      body[key] = Number(body[key]);
    });
    try {
      const order = await api("/api/orders", {
        method: "POST",
        headers: authHeaders(),
        body: JSON.stringify(body),
      });
      localStorage.setItem("lastOrderNumber", order.orderNumber);
      show({
        message:
          "Order launched. Dispatch is officially in its main-character era.",
        order,
      });
      setTimeout(() => {
        window.location.href = `track.html?order=${encodeURIComponent(order.orderNumber)}`;
      }, 650);
    } catch (error) {
      show(error.message);
    }
  });

  $("refreshBtn")?.addEventListener("click", refreshAll);
  $("trackBtn")?.addEventListener("click", () =>
    track(($("trackOrderNumber")?.value || "").trim()),
  );
}

function saveAuth(data) {
  token = data.token;
  role = data.role;
  name = data.name;
  localStorage.setItem("token", token);
  localStorage.setItem("role", role);
  localStorage.setItem("name", name);
  updateSession();
  show(`Welcome back, ${name}. Access granted. Smooth entry.`);
  refreshAll();
  if (page === "login") {
    setTimeout(() => (window.location.href = "index.html"), 500);
  }
}

async function refreshAll() {
  if (!token) return;
  await Promise.all([loadOrders(), loadStats()]);
}

async function loadStats() {
  if (!$("totalOrders") || role !== "ADMIN") return;
  try {
    const stats = await api("/api/admin/stats", { headers: authHeaders() });
    lastStats = stats;
    $("totalOrders").textContent = stats.totalOrders;
    $("activeOrders").textContent = stats.activeOrders;
    $("deliveredOrders").textContent = stats.deliveredOrders;
    $("agentCount").textContent = stats.agents;
    renderDashboardCharts();
  } catch (error) {
    show(error.message);
  }
}

async function loadOrders() {
  if (!$("orders")) return;
  const path =
    role === "ADMIN"
      ? "/api/admin/orders"
      : isRiderRole()
        ? "/api/agent/orders"
        : "/api/orders";
  try {
    const orders = await api(path, { headers: authHeaders() });
    lastOrders = orders;
    $("orders").innerHTML = orders.length
      ? orders.map(orderTemplate).join("")
      : "<p class='muted'>No orders found.</p>";
    renderDashboardCharts();
    autoTrackFromUrl();
  } catch (error) {
    show(error.message);
  }
}

function orderTemplate(order) {
  return `
    <article class="order-card">
      <div class="card-head">
        <strong>${order.orderNumber}</strong>
        <span class="badge">${order.status}</span>
      </div>
      <div class="route-line">${order.pickupAddress} to ${order.dropAddress}</div>
      <div class="meta">
        <span>Agent: ${order.agentName || "Assigning"}</span>
        <span>ETA: ${order.predictedEtaMinutes} min</span>
        <span>Reason: ${order.explainabilityReason}</span>
      </div>
      <div class="meta">
        <span>Distance: ${order.routeDistanceKm} km</span>
        <span>Items: ${order.itemCount}</span>
        <span>Amount: Rs.${order.amount}</span>
      </div>
      <div class="actions">
        <button onclick="goTrack('${order.orderNumber}')">Open Map</button>
        ${statusButtons(order)}
      </div>
    </article>
  `;
}

function statusButtons(order) {
  if (isCustomerRole())
    return `<button onclick="updateStatus(${order.id}, 'CANCELLED')">Cancel</button>`;
  if (isRiderRole()) {
    return `
      <button onclick="updateStatus(${order.id}, 'PICKED_UP')">Picked Up</button>
      <button onclick="updateStatus(${order.id}, 'IN_TRANSIT')">In Transit</button>
      <button onclick="updateStatus(${order.id}, 'DELIVERED')">Delivered</button>
    `;
  }
  if (role === "ADMIN") {
    return `
      <button onclick="updateStatus(${order.id}, 'ASSIGNED')">Assigned</button>
      <button onclick="updateStatus(${order.id}, 'PICKED_UP')">Picked Up</button>
      <button onclick="updateStatus(${order.id}, 'IN_TRANSIT')">In Transit</button>
      <button onclick="updateStatus(${order.id}, 'DELIVERED')">Delivered</button>
      <button onclick="updateStatus(${order.id}, 'CANCELLED')">Cancel</button>
    `;
  }
  return "";
}

function goTrack(orderNumber) {
  window.location.href = `track.html?order=${encodeURIComponent(orderNumber)}`;
}

async function updateStatus(orderId, status) {
  try {
    const updated = await api(`/api/orders/${orderId}/status`, {
      method: "PUT",
      headers: authHeaders(),
      body: JSON.stringify({
        status,
        note: `Updated from frontend to ${status}`,
      }),
    });
    show(updated);
    refreshAll();
    if (page === "track") renderMap(updated);
  } catch (error) {
    show(error.message);
  }
}

function autoTrackFromUrl() {
  if (page !== "track") return;
  const orderFromUrl =
    new URLSearchParams(window.location.search).get("order") ||
    localStorage.getItem("lastOrderNumber") ||
    "";
  if (orderFromUrl && $("trackOrderNumber")) {
    $("trackOrderNumber").value = orderFromUrl;
    track(orderFromUrl);
  }
}

function track(orderNumber) {
  if (!orderNumber) return show("Enter an order number first.");
  const order = lastOrders.find((item) => item.orderNumber === orderNumber);
  if (order) {
    renderMap(order);
    show({
      tracking: "Live-ish tracking snapshot. The agent is moving with purpose.",
      orderNumber: order.orderNumber,
      status: order.status,
      agent: order.agentName || "Assigning",
      etaMinutes: order.predictedEtaMinutes,
      reason: order.explainabilityReason,
      agentLat: order.agentLat,
      agentLng: order.agentLng,
    });
  } else {
    show("Order not loaded yet. Hit Refresh Orders and let the map cook.");
  }

  if (!window.SockJS || !window.StompJs) return;
  if (stompClient) stompClient.deactivate();
  stompClient = new StompJs.Client({
    webSocketFactory: () => new SockJS(`${API}/ws`),
    reconnectDelay: 3000,
  });
  stompClient.onConnect = () => {
    stompClient.subscribe(`/topic/orders/${orderNumber}`, (message) =>
      show(JSON.parse(message.body)),
    );
  };
  stompClient.activate();
}

function renderMap(order) {
  const map = $("liveMap");
  if (!map) return;
  const orderLabel = $("mapOrder");
  const meta = $("mapMeta");
  const progressByStatus = {
    PENDING: 8,
    ASSIGNED: 22,
    PICKED_UP: 45,
    IN_TRANSIT: 72,
    DELIVERED: 92,
    CANCELLED: 12,
  };
  const progress = progressByStatus[order.status] ?? 30;
  if (hasGoogleMapsKey() && $("googleMap")) {
    renderGoogleMap(order, progress);
  } else if (window.L && $("leafletMap")) {
    renderLeafletMap(order, progress);
  } else {
    renderFallbackMap(order, progress);
  }
  orderLabel.textContent = order.orderNumber;
  meta.textContent = `${order.status} | ETA ${order.predictedEtaMinutes} min | ${order.explainabilityReason}`;
}

function renderFallbackMap(order, progress) {
  const map = $("liveMap");
  const agent = map.querySelector(".map-agent");
  const point = routePoint(progress);
  map.classList.remove("real-map", "google-map", "leaflet-map");
  map.classList.toggle(
    "moving",
    order.status !== "DELIVERED" && order.status !== "CANCELLED",
  );
  agent.style.left = `${point.x}%`;
  agent.style.top = `${point.y}%`;
}

function renderLeafletMap(order, progress) {
  const mapShell = $("liveMap");
  const pickup = [
    Number(order.pickupLat || 12.975),
    Number(order.pickupLng || 77.606),
  ];
  const drop = [
    Number(order.dropLat || 12.9784),
    Number(order.dropLng || 77.6408),
  ];
  const route = buildRoutePoints(pickup, drop);
  const agentPosition = pointOnRoute(route, progress / 100);

  mapShell.classList.add("real-map", "leaflet-map");
  mapShell.classList.remove("google-map");
  mapShell.classList.toggle(
    "moving",
    order.status !== "DELIVERED" && order.status !== "CANCELLED",
  );

  if (!leafletMap) {
    leafletMap = L.map("leafletMap", {
      zoomControl: true,
      attributionControl: true,
    });
    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
      maxZoom: 19,
      attribution: "OpenStreetMap",
    }).addTo(leafletMap);
  }

  if (pickupMarker) pickupMarker.remove();
  if (dropMarker) dropMarker.remove();
  if (agentMarker) agentMarker.remove();
  if (routeLayer) routeLayer.remove();
  if (agentAnimation) clearInterval(agentAnimation);

  routeLayer = L.polyline(route, {
    color: "#29e6c2",
    weight: 5,
    opacity: 0.92,
    lineCap: "round",
  }).addTo(leafletMap);

  pickupMarker = L.marker(pickup, { icon: mapIcon("P", "pickup-real") })
    .addTo(leafletMap)
    .bindPopup("Pickup");
  dropMarker = L.marker(drop, { icon: mapIcon("D", "drop-real") })
    .addTo(leafletMap)
    .bindPopup("Drop");
  agentMarker = L.marker(agentPosition, { icon: mapIcon("A", "agent-real") })
    .addTo(leafletMap)
    .bindPopup("Delivery Agent");

  leafletMap.fitBounds(L.latLngBounds(route), { padding: [44, 44] });
  setTimeout(() => leafletMap.invalidateSize(), 100);

  if (order.status !== "DELIVERED" && order.status !== "CANCELLED") {
    animateAgent(
      route,
      Math.max(0.08, progress / 100),
      Math.min(0.96, progress / 100 + 0.18),
    );
  }
}

function hasGoogleMapsKey() {
  return Boolean(window.IDROP_CONFIG?.googleMapsApiKey?.trim());
}

function ensureGoogleMaps() {
  if (window.google?.maps) return Promise.resolve();
  if (googleMapsLoader) return googleMapsLoader;
  googleMapsLoader = new Promise((resolve, reject) => {
    window.__initIdropGoogleMaps = () => resolve();
    const script = document.createElement("script");
    script.src = `https://maps.googleapis.com/maps/api/js?key=${encodeURIComponent(window.IDROP_CONFIG.googleMapsApiKey.trim())}&callback=__initIdropGoogleMaps`;
    script.async = true;
    script.onerror = reject;
    document.head.appendChild(script);
  });
  return googleMapsLoader;
}

function renderGoogleMap(order, progress) {
  ensureGoogleMaps()
    .then(() => drawGoogleMap(order, progress))
    .catch(() => {
      show("Google Maps key did not load. Falling back to the local map.");
      renderLeafletMap(order, progress);
    });
}

function drawGoogleMap(order, progress) {
  const mapShell = $("liveMap");
  const pickup = {
    lat: Number(order.pickupLat || 12.975),
    lng: Number(order.pickupLng || 77.606),
  };
  const drop = {
    lat: Number(order.dropLat || 12.9784),
    lng: Number(order.dropLng || 77.6408),
  };
  const route = buildRoutePoints(
    [pickup.lat, pickup.lng],
    [drop.lat, drop.lng],
  ).map(([lat, lng]) => ({ lat, lng }));
  const agentPosition = pointOnRoute(
    route.map((point) => [point.lat, point.lng]),
    progress / 100,
  );

  mapShell.classList.add("real-map", "google-map");
  mapShell.classList.remove("leaflet-map");
  mapShell.classList.toggle(
    "moving",
    order.status !== "DELIVERED" && order.status !== "CANCELLED",
  );

  if (!googleMap) {
    googleMap = new google.maps.Map($("googleMap"), {
      center: pickup,
      zoom: 14,
      mapTypeControl: false,
      streetViewControl: false,
      fullscreenControl: true,
      styles: googleDarkStyle(),
    });
  }

  [googlePickupMarker, googleDropMarker, googleAgentMarker].forEach((marker) =>
    marker?.setMap(null),
  );
  googleRouteLine?.setMap(null);
  if (agentAnimation) clearInterval(agentAnimation);

  googleRouteLine = new google.maps.Polyline({
    path: route,
    geodesic: true,
    strokeColor: "#29e6c2",
    strokeOpacity: 0.92,
    strokeWeight: 5,
  });
  googleRouteLine.setMap(googleMap);

  googlePickupMarker = new google.maps.Marker({
    position: pickup,
    map: googleMap,
    label: "P",
    title: "Pickup",
  });
  googleDropMarker = new google.maps.Marker({
    position: drop,
    map: googleMap,
    label: "D",
    title: "Drop",
  });
  googleAgentMarker = new google.maps.Marker({
    position: { lat: agentPosition[0], lng: agentPosition[1] },
    map: googleMap,
    label: "A",
    title: "Delivery Agent",
  });

  const bounds = new google.maps.LatLngBounds();
  route.forEach((point) => bounds.extend(point));
  googleMap.fitBounds(bounds, 48);

  if (order.status !== "DELIVERED" && order.status !== "CANCELLED") {
    animateGoogleAgent(
      route,
      Math.max(0.08, progress / 100),
      Math.min(0.96, progress / 100 + 0.18),
    );
  }
}

function animateGoogleAgent(route, start, end) {
  let t = start;
  const routePairs = route.map((point) => [point.lat, point.lng]);
  agentAnimation = setInterval(() => {
    t += 0.012;
    if (t > end) t = start;
    const [lat, lng] = pointOnRoute(routePairs, t);
    googleAgentMarker?.setPosition({ lat, lng });
  }, 260);
}

function googleDarkStyle() {
  return [
    { elementType: "geometry", stylers: [{ color: "#111827" }] },
    { elementType: "labels.text.fill", stylers: [{ color: "#d4dce8" }] },
    { elementType: "labels.text.stroke", stylers: [{ color: "#07080a" }] },
    {
      featureType: "road",
      elementType: "geometry",
      stylers: [{ color: "#273244" }],
    },
    {
      featureType: "road",
      elementType: "geometry.stroke",
      stylers: [{ color: "#0b1020" }],
    },
    {
      featureType: "water",
      elementType: "geometry",
      stylers: [{ color: "#061013" }],
    },
    { featureType: "poi", stylers: [{ visibility: "off" }] },
  ];
}

function mapIcon(label, className) {
  return L.divIcon({
    className: "",
    html: `<div class="map-marker ${className}">${label}</div>`,
    iconSize: [34, 34],
    iconAnchor: [17, 17],
  });
}

function buildRoutePoints(pickup, drop) {
  const midA = [
    pickup[0] + (drop[0] - pickup[0]) * 0.32 + 0.006,
    pickup[1] + (drop[1] - pickup[1]) * 0.18 - 0.006,
  ];
  const midB = [
    pickup[0] + (drop[0] - pickup[0]) * 0.68 - 0.005,
    pickup[1] + (drop[1] - pickup[1]) * 0.76 + 0.007,
  ];
  return [pickup, midA, midB, drop];
}

function pointOnRoute(route, t) {
  const clamped = Math.max(0, Math.min(1, t));
  const segmentCount = route.length - 1;
  const raw = clamped * segmentCount;
  const index = Math.min(segmentCount - 1, Math.floor(raw));
  const local = raw - index;
  const a = route[index];
  const b = route[index + 1];
  return [a[0] + (b[0] - a[0]) * local, a[1] + (b[1] - a[1]) * local];
}

function animateAgent(route, start, end) {
  let t = start;
  agentAnimation = setInterval(() => {
    t += 0.012;
    if (t > end) t = start;
    agentMarker?.setLatLng(pointOnRoute(route, t));
  }, 260);
}

function routePoint(progress) {
  if (progress <= 50) return { x: 17 + (66 * progress) / 50, y: 31 };
  return { x: 83, y: 31 + (38 * (progress - 50)) / 50 };
}

async function checkBackend() {
  try {
    await api("/api/public/status");
  } catch (error) {
    show(
      "Backend is asleep. Wake it from VS Code -> Run and Debug -> Run Local Backend - No Maven.",
    );
  }
}

function startRouteCanvas() {
  const canvas = $("routeCanvas");
  if (!canvas) return;
  const context = canvas.getContext("2d");
  const routes = [
    [
      [0.08, 0.28],
      [0.26, 0.22],
      [0.42, 0.36],
      [0.58, 0.31],
      [0.78, 0.44],
      [0.94, 0.38],
    ],
    [
      [0.12, 0.72],
      [0.28, 0.63],
      [0.45, 0.69],
      [0.62, 0.55],
      [0.82, 0.62],
    ],
    [
      [0.18, 0.48],
      [0.34, 0.52],
      [0.52, 0.47],
      [0.72, 0.28],
      [0.9, 0.2],
    ],
    [
      [0.05, 0.88],
      [0.2, 0.82],
      [0.36, 0.9],
      [0.55, 0.78],
      [0.76, 0.82],
      [0.95, 0.7],
    ],
  ];
  let width = 0;
  let height = 0;
  let frame = 0;

  function resize() {
    width = canvas.width = Math.floor(
      window.innerWidth * window.devicePixelRatio,
    );
    height = canvas.height = Math.floor(
      window.innerHeight * window.devicePixelRatio,
    );
    canvas.style.width = `${window.innerWidth}px`;
    canvas.style.height = `${window.innerHeight}px`;
  }

  function point(route, index) {
    return [route[index][0] * width, route[index][1] * height];
  }

  function drawRoute(route, color) {
    context.beginPath();
    route.forEach((_, index) => {
      const [x, y] = point(route, index);
      if (index === 0) context.moveTo(x, y);
      else context.lineTo(x, y);
    });
    context.strokeStyle = color;
    context.lineWidth = 1.4 * window.devicePixelRatio;
    context.stroke();
  }

  function movingPulse(route, offset, color) {
    for (let i = 0; i < route.length - 1; i++) {
      const segmentProgress = (offset + i * 0.19) % 1;
      const [ax, ay] = point(route, i);
      const [bx, by] = point(route, i + 1);
      const x = ax + (bx - ax) * segmentProgress;
      const y = ay + (by - ay) * segmentProgress;
      context.beginPath();
      context.arc(x, y, 5.5 * window.devicePixelRatio, 0, Math.PI * 2);
      context.fillStyle = color;
      context.fill();
    }
  }

  function draw() {
    frame += 0.006;
    context.clearRect(0, 0, width, height);
    context.fillStyle = "rgba(7, 8, 10, .34)";
    context.fillRect(0, 0, width, height);
    routes.forEach((route, index) => {
      drawRoute(
        route,
        index % 2 === 0
          ? "rgba(41, 230, 194, .22)"
          : "rgba(125, 211, 252, .18)",
      );
      movingPulse(
        route,
        (frame + index * 0.13) % 1,
        index % 2 === 0 ? "rgba(41, 230, 194, .95)" : "rgba(245, 184, 75, .92)",
      );
    });
    requestAnimationFrame(draw);
  }

  resize();
  window.addEventListener("resize", resize);
  draw();
}

bindEvents();
updateSession();
checkBackend();
refreshAll();
startRouteCanvas();
createChatWidget();

function renderDashboardCharts() {
  if (!window.Chart || !$("ordersChart") || !lastStats) return;
  const labels = ["Two days ago", "Yesterday", "Today"];
  const orderCounts = [
    Math.max(0, lastStats.totalOrders - 3),
    Math.max(0, lastStats.totalOrders - 1),
    lastStats.totalOrders,
  ];
  const completed = lastStats.deliveredOrders || 0;
  const active = lastStats.activeOrders || 0;
  const pending = Math.max(
    0,
    (lastStats.totalOrders || 0) - completed - active,
  );

  if (ordersChart) ordersChart.destroy();
  ordersChart = new Chart($("ordersChart"), {
    type: "line",
    data: {
      labels,
      datasets: [
        {
          label: "Orders",
          data: orderCounts,
          borderColor: "#29e6c2",
          backgroundColor: "rgba(41,230,194,.16)",
          tension: 0.38,
          fill: true,
        },
      ],
    },
    options: chartOptions(),
  });

  if (efficiencyChart) efficiencyChart.destroy();
  efficiencyChart = new Chart($("efficiencyChart"), {
    type: "doughnut",
    data: {
      labels: ["Delivered", "Active", "Other"],
      datasets: [
        {
          data: [completed, active, pending],
          backgroundColor: ["#29e6c2", "#f5b84b", "#ff4d5a"],
          borderColor: "rgba(255,255,255,.08)",
        },
      ],
    },
    options: chartOptions(false),
  });
}

function chartOptions(showScales = true) {
  return {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { labels: { color: "#d4dce8" } },
    },
    scales: showScales
      ? {
          x: {
            ticks: { color: "#97a4b5" },
            grid: { color: "rgba(255,255,255,.06)" },
          },
          y: {
            ticks: { color: "#97a4b5" },
            grid: { color: "rgba(255,255,255,.06)" },
          },
        }
      : {},
  };
}

function createChatWidget() {
  if (document.querySelector(".chat-launcher")) return;
  const launcher = document.createElement("button");
  launcher.className = "chat-launcher";
  launcher.textContent = "Ask iDrop";
  const widget = document.createElement("section");
  widget.className = "chat-widget";
  widget.innerHTML = `
    <div class="chat-head">
      <div>
        <p class="eyebrow">Support AI</p>
        <strong>Delivery assistant</strong>
      </div>
      <button type="button" class="danger" id="chatClose">Close</button>
    </div>
    <div class="chat-body" id="chatBody">Ask about order status, delay, rider help, or delivery issues.</div>
    <form class="chat-form" id="chatForm">
      <input id="chatInput" placeholder="Ask something..." />
      <button>Send</button>
    </form>
  `;
  document.body.appendChild(widget);
  document.body.appendChild(launcher);
  launcher.addEventListener("click", () => widget.classList.toggle("open"));
  widget
    .querySelector("#chatClose")
    .addEventListener("click", () => widget.classList.remove("open"));
  widget.querySelector("#chatForm").addEventListener("submit", askChatbot);
}

async function askChatbot(event) {
  event.preventDefault();
  const input = $("chatInput");
  const body = $("chatBody");
  const message = input.value.trim();
  if (!message) return;
  body.textContent = "Thinking...";
  try {
    const response = await api("/api/ai/chat", {
      method: "POST",
      headers: authHeaders(),
      body: JSON.stringify({
        message,
        orderNumber: localStorage.getItem("lastOrderNumber"),
        role,
      }),
    });
    body.textContent = `${response.reply}\n\nRecommendation: ${response.recommendation}`;
  } catch (error) {
    body.textContent =
      "I can help with order status, delays, rider issues, and tracking. Start the production backend for full AI support.";
  }
  input.value = "";
}
