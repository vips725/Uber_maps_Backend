// API endpoints. After Render deploys, replace these with your real
// service URLs (or use the ⚙ Settings panel in the app — stored in
// localStorage, no redeploy needed).
window.APP_CONFIG = {
  locationApiBase: "https://uber-location-service-95wl.onrender.com",
  rideApiBase: "https://uber-ride-service.onrender.com",
  // When running the full stack locally (docker compose), the app
  // auto-detects localhost and uses these instead:
  localLocationApiBase: "http://localhost:8002",
  localRideApiBase: "http://localhost:8003"
};
