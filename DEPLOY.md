# Deploy — Backend on Render, Frontend on Vercel

Architecture: `location-service` (Redis Geo) · `ride-service` (Postgres + Kafka producer) ·
`matching-service` (Kafka consumer → Feign → location-service) · static Leaflet frontend.

Free-tier reality check: Render free web services **sleep after ~15 min idle** (first request
then takes ~1 min to wake), free Postgres expires after 90 days, and a sleeping
matching-service won't consume Kafka until something wakes it (open its `/actuator/health`).
Good enough for a portfolio demo; upgrade plans remove all three limits.

---

## 1. Kafka — Upstash (free, do this first)

Render has no managed Kafka, so use Upstash:

1. https://console.upstash.com → **Kafka** → Create Cluster (region near Singapore, e.g. `ap-southeast-1`).
2. Create two topics: `ride.requested` and `ride.matched` (3 partitions each if offered).
3. From the cluster page copy: **Endpoint** (`xxxx-kafka.upstash.io:9092`), **Username**, **Password**.
   You'll paste these into Render in step 2 (`KAFKA_BOOTSTRAP_SERVERS`, `KAFKA_USERNAME`, `KAFKA_PASSWORD`).
   The services add `SASL_SSL` + `SCRAM-SHA-256` automatically when username/password are set.

## 2. Backend — Render Blueprint

1. Push this repo to GitHub (see §5), then https://dashboard.render.com → **New → Blueprint** →
   connect the repo. Render reads [`render.yaml`](render.yaml) and proposes:
   - `uber-location-service`, `uber-ride-service`, `uber-matching-service` (Docker, free, Singapore)
   - `uber-redis` (Key Value, free) — wired into location-service as `SPRING_DATA_REDIS_URL`
   - `uber-db` (Postgres, free) — wired into ride-service as `DATABASE_URL`
     (the app converts Render's `postgres://…` URL to JDBC itself)
   - `LOCATION_SERVICE_URL` for matching-service — wired to location-service's internal `host:port`
2. When prompted for `sync: false` values, paste the Upstash Kafka endpoint/username/password
   (asked for both ride-service and matching-service — same values).
3. **Apply**. First Docker builds take ~5–10 min each.
4. Verify (wake each service):
   ```bash
   curl https://uber-location-service.onrender.com/actuator/health
   curl https://uber-ride-service.onrender.com/actuator/health
   curl https://uber-matching-service.onrender.com/actuator/health
   ```
   If Render added a random suffix to a service name, note the real URLs — the frontend needs them.
5. Smoke test:
   ```bash
   curl -X POST https://uber-location-service.onrender.com/api/v1/locations/drivers/update \
     -H 'Content-Type: application/json' \
     -d '{"driverId":"driver-1","latitude":13.054,"longitude":80.285}'
   curl "https://uber-location-service.onrender.com/api/v1/locations/drivers/nearby?latitude=13.05&longitude=80.2824&radius=5"
   curl -X POST https://uber-ride-service.onrender.com/api/v1/rides/request \
     -H 'Content-Type: application/json' \
     -d '{"riderId":"rider-1","pickupLatitude":13.05,"pickupLongitude":80.2824,"pickupAddress":"Marina Beach, Chennai","dropLatitude":13.0827,"dropLongitude":80.2707,"dropAddress":"Chennai Central Station"}'
   ```

### Environment variables (reference)

| Service | Variable | Source |
|---|---|---|
| location | `SPRING_DATA_REDIS_URL` | Blueprint → `uber-redis` connectionString |
| location | `REDIS_HOST/PORT/PASSWORD/SSL` | only if not using the URL (local/compose) |
| ride | `DATABASE_URL` | Blueprint → `uber-db` connectionString |
| ride | `DB_URL/DB_USERNAME/DB_PASSWORD/DB_DRIVER` | local MySQL override |
| ride + matching | `KAFKA_BOOTSTRAP_SERVERS` | Upstash endpoint (you paste) |
| ride + matching | `KAFKA_USERNAME`, `KAFKA_PASSWORD` | Upstash credentials (you paste) |
| ride + matching | `KAFKA_SECURITY_PROTOCOL=SASL_SSL`, `KAFKA_SASL_MECHANISM=SCRAM-SHA-256` | preset in blueprint |
| matching | `LOCATION_SERVICE_URL` | Blueprint → location-service hostport |
| location + ride | `CORS_ALLOWED_ORIGINS` | preset `https://*.vercel.app,http://localhost:*` |
| all | `PORT` | injected by Render |

## 3. Frontend — Vercel

1. Point the frontend at your real Render URLs: edit [`frontend/config.js`](frontend/config.js)
   (`locationApiBase`, `rideApiBase`) and commit. *(Or skip and use the ⚙ API settings panel
   in the deployed app — but that only saves in your own browser.)*
2. https://vercel.com → **Add New → Project** → import this GitHub repo.
3. **Root Directory: `frontend`** ← important. Framework preset: **Other**. No build command,
   output directory: leave default (static). Deploy.
4. Open the Vercel URL → status pill should say **“Live APIs connected”** (first load may take
   ~1 min while Render wakes). If it says demo mode, check config.js URLs and Render logs.
5. Optional: set `CORS_ALLOWED_ORIGINS` on Render to your exact Vercel domain instead of `*.vercel.app`.

## 4. Local full stack

```bash
docker compose up --build
# frontend http://localhost:5173 · location :8002 · ride :8003 · matching :8004
```
Local uses MySQL + plain Kafka + Redis from compose; the frontend auto-detects localhost.

## 5. Push to GitHub

```bash
git add -A && git commit -m "Deploy-ready: Render backend, Vercel frontend"
git push origin main
```
Render/Vercel auto-deploy on every push after the first setup.

## ⚠️ Security notes

- An old MySQL root password was committed in `docker-compose.yml` / `application.yaml` in this
  repo's history. It's removed from the current files, but **rotate it** anywhere it was reused —
  history still contains it.
- Never commit Upstash/Render credentials; they live only in the Render dashboard env vars.
- Demo mode in the frontend is simulated data, clearly labelled — it is not your backend.

## Known limitations / next steps

- No consumer for `ride.matched` yet, so a matched driver isn't written back to the ride row;
  ride status stays `MATCHING` (Start is allowed from `MATCHING` for the demo).
- No auth on APIs; add Spring Security + JWT before calling this production.
- Free Render matching-service sleeps → Kafka matching pauses until woken.
