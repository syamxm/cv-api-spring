# cv-api-spring

Spring Boot reimplementation of the Node [`cv-api`](https://github.com/syamxm/cv-api),
serving the same CV data, the same frontend, and an ATS-friendly resume in three formats.

**Live:** https://cv-spring.syamxm.com

Java 21 · Spring Boot 3.5.16 · PostgreSQL + Flyway · Maven wrapper

## What it does

| Route | Returns |
|---|---|
| `/` | One-page résumé (client-rendered from the JSON API) |
| `/cv` | Full CV |
| `/?view=ats` | ATS resume as A4 page images, `&layout=side` for side-by-side |
| `/api/cv` | Full CV as JSON |
| `/api/cv/resume` | Curated resume subset |
| `/api/cv/{profile,experience,education,skills,projects,awards,languages}` | Individual sections |
| `/api/cv/ats` | ATS resume — `text/html`, `application/pdf`, or `text/plain` by `Accept`, or `?format=pdf\|txt` |
| `/api/cv/ats/pages/{n}` | One rendered A4 page as PNG |
| `/api/v1/stats/live` | Live viewer count from Umami |
| `/swagger-ui.html` | OpenAPI docs |

The JSON endpoints are **byte-for-byte identical** to the Node API — same keys, key order,
and nulls — so the two can be diffed directly during a cutover.

## Layout

```
cv/          controller / service / repository / dto / entity for CV data
ats/         ATS document model, Thymeleaf renderer, PDF and PNG rendering
stats/       Umami client, live visitor count
web/         page controllers for the HTML views
common/      error payload and @RestControllerAdvice
config/      security, cache
```

Entities never leave the service layer; DTOs are the boundary.

## Dev

```bash
cp .env.example .env          # fill in DB_PASSWORD and the UMAMI_* values
docker compose -f docker-compose.dev.yml --env-file .env up -d
./mvnw spring-boot:run
```

There is no JDK or Maven on the homeserver, so builds run in a container:

```bash
docker run --rm --network host \
  -v /var/run/docker.sock:/var/run/docker.sock \
  -v "$PWD":/app -v cv_spring_m2:/root/.m2 -w /app \
  -e TESTCONTAINERS_RYUK_DISABLED=true \
  maven:3.9-eclipse-temurin-21 mvn verify
```

The socket mount and host network are what let Testcontainers start its own Postgres
from inside the build container.

To exercise the live counter locally the app must be on `proxy-net`, since `umami:3000`
is a Docker network name:

```bash
docker run --rm --network proxy-net --env-file .env \
  -e DB_HOST=cv_spring_db_dev -e DB_PORT=5432 \
  -p 127.0.0.1:2125:2125 -v "$PWD/target":/app -w /app \
  eclipse-temurin:21-jre java -jar cv-api-0.0.1-SNAPSHOT.jar
```

## Tests

55 tests across `@DataJpaTest` (Testcontainers Postgres), `@WebMvcTest` slices, and a
full-context security test. The PDF test renders the resume and extracts the text back
out with PDFBox to assert section headings appear in order.

## Configuration

Everything comes from the environment; see `.env.example`.

| Variable | Notes |
|---|---|
| `DB_HOST` `DB_PORT` `DB_NAME` `DB_USER` `DB_PASSWORD` | Compose overrides host/port internally |
| `SERVER_PORT` | Default 2125 |
| `MANAGEMENT_PORT` | Default 9125 — actuator only, never proxied |
| `UMAMI_BASE_URL` | **Internal** URL, e.g. `http://umami:3000` |
| `UMAMI_SCRIPT_URL` | **Public** tracker URL — the browser loads this |
| `UMAMI_USERNAME` `UMAMI_PASSWORD` `UMAMI_WEBSITE_ID` | Blank disables the counter cleanly |

## Production

```bash
docker compose up -d --build
```

Runs two containers: `cv-spring-db` and `cv-spring-api` (non-root, no published ports).
The app joins three networks — its own internal one for Postgres, `proxy-net` so nginx
and Umami are reachable, and `homeserver-dashboard_monitoring` so Prometheus can scrape it.

Reverse proxy and scrape configs live in `deploy/`. Flyway migrates on startup.

## Deployment

Push to `main` runs `.github/workflows/deploy.yml`: build and test, then connect over
Tailscale and SSH to the server, pull, rebuild, and wait for the container healthcheck
before reporting success.

Required secrets: `TS_OAUTH_CLIENT_ID`, `TS_OAUTH_SECRET`, `DEPLOY_HOST`, `DEPLOY_USER`,
`DEPLOY_SSH_KEY`, `DEPLOY_PORT`.

`.env` lives only on the server and is not in git. Losing it means the stack won't start.

## Observability

Actuator binds to `MANAGEMENT_PORT`, a **separate Tomcat**, so `/actuator/**` returns 404
on the public port — it is unreachable through nginx by construction, not by a proxy rule.
Only `health`, `info`, and `prometheus` are exposed; everything else is denied.

```bash
curl http://localhost:9125/actuator/health
```

## Things that will bite you

- **Container names must not contain underscores.** Tomcat rejects a `Host` header
  containing `_` with 400 before routing, so `proxy_pass` to `cv_spring_api` would fail
  every request. Express never cared; Spring does.
- **`UMAMI_BASE_URL` vs `UMAMI_SCRIPT_URL`.** Internal vs public. Swapping them leaves the
  site working perfectly with a silently dead counter.
- **A valid but wrong `UMAMI_WEBSITE_ID`** shows real numbers for the wrong site. Nothing
  errors.
- **Postgres credentials are seeded on first volume init only.** Changing `DB_USER` or
  `DB_PASSWORD` later has no effect until the volume is destroyed.
- **The server's login shell is fish.** Deploy steps live in `deploy/deploy.sh` and are run
  with bash explicitly; inline `VAR=$(...)` in the workflow fails, and `status` is a
  reserved variable in fish.
- **Prometheus can't scrape what it can't reach.** If the app leaves the monitoring network
  the target sits DOWN forever and nothing else breaks.

## Design notes

- **One definition of the ATS view.** The Thymeleaf template renders the document; the PDF
  is generated from that HTML; the on-screen A4 pages are that PDF rasterised. There is no
  second stylesheet that can drift.
- **Liberation Serif is embedded in the PDF.** Base-14 fonts are never embedded, so every
  viewer substituted its own and the preview did not match the download.
- **Failures degrade instead of breaking.** A Umami outage returns `available:false`, is
  cached so it can't stall requests, and the counter hides itself. The CV always renders.
