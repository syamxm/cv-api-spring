# cv-api-spring

My CV and resume, served by Spring Boot. It's a reimplementation of my original
[`cv-api`](https://github.com/syamxm/cv-api) (Node/Express), built to learn the Spring
ecosystem properly rather than to fix anything that was broken — the Node version still
runs fine.

**Live at https://cv-spring.syamxm.com**

Java 21, Spring Boot 3.5.16, PostgreSQL with Flyway migrations.

## What's in it

The CV data lives in Postgres and comes out as JSON. The frontend is the same one from the
Node version, copied across unchanged, so both sites render identically. On top of that
there's an ATS-friendly resume that can be downloaded as a PDF or plain text, and a small
live viewer counter fed by my self-hosted Umami.

| Route | What you get |
|---|---|
| `/` | One-page résumé |
| `/cv` | Full CV |
| `/?view=ats` | ATS resume as A4 pages — add `&layout=side` for side-by-side |
| `/api/cv` | Everything as JSON |
| `/api/cv/resume` | The curated one-page subset |
| `/api/cv/{profile,experience,education,skills,projects,awards,languages}` | Individual sections |
| `/api/cv/ats` | ATS resume — HTML, PDF or plain text depending on `Accept`, or `?format=pdf` / `?format=txt` |
| `/api/cv/ats/pages/{n}` | A single rendered A4 page as a PNG |
| `/api/v1/stats/live` | How many people are reading right now |
| `/swagger-ui.html` | API docs |

The JSON responses are byte-for-byte identical to the Node API — same keys, same order,
same nulls — so I can diff the two directly and know nothing drifted.

## How it's organised

```
cv/       controller, service, repository, DTOs and entities for the CV data
ats/      the ATS document model, its Thymeleaf template, PDF and PNG rendering
stats/    Umami client and the live visitor count
web/      controllers for the HTML pages
common/   error payload and the exception handler
config/   security and caching
```

Entities stay behind the service layer; DTOs are what cross the boundary.

## Running it locally

```bash
cp .env.example .env          # fill in DB_PASSWORD and the UMAMI_* values
docker compose -f docker-compose.dev.yml --env-file .env up -d
./mvnw spring-boot:run
```

My homeserver has no JDK or Maven installed, so I usually build in a container instead:

```bash
docker run --rm --network host \
  -v /var/run/docker.sock:/var/run/docker.sock \
  -v "$PWD":/app -v cv_spring_m2:/root/.m2 -w /app \
  -e TESTCONTAINERS_RYUK_DISABLED=true \
  maven:3.9-eclipse-temurin-21 mvn verify
```

The Docker socket mount and host network are what let Testcontainers start its own Postgres
from inside the build container.

If you want the live counter to work locally, the app has to be on `proxy-net`, because
`umami:3000` is a Docker network name and won't resolve anywhere else:

```bash
docker run --rm --network proxy-net --env-file .env \
  -e DB_HOST=cv_spring_db_dev -e DB_PORT=5432 \
  -p 127.0.0.1:2125:2125 -v "$PWD/target":/app -w /app \
  eclipse-temurin:21-jre java -jar cv-api-0.0.1-SNAPSHOT.jar
```

## Tests

55 of them: `@DataJpaTest` against a real Postgres via Testcontainers, `@WebMvcTest` slices
for the controllers, and a full-context test that checks the security setup. The PDF test
generates the resume, pulls the text back out with PDFBox, and asserts the section headings
come out in the right order.

## Configuration

All of it comes from the environment — see `.env.example`.

| Variable | Notes |
|---|---|
| `DB_HOST` `DB_PORT` `DB_NAME` `DB_USER` `DB_PASSWORD` | Compose sets host and port itself |
| `SERVER_PORT` | Defaults to 2125 |
| `MANAGEMENT_PORT` | Defaults to 9125 — actuator only, never proxied |
| `UMAMI_BASE_URL` | The internal URL, e.g. `http://umami:3000` |
| `UMAMI_SCRIPT_URL` | The public one — this is what the browser loads |
| `UMAMI_USERNAME` `UMAMI_PASSWORD` `UMAMI_WEBSITE_ID` | Leave blank and the counter just turns itself off |

## In production

```bash
docker compose up -d --build
```

That brings up `cv-spring-db` and `cv-spring-api`. The app runs as a non-root user with no
published ports, and joins three networks: its own private one for Postgres, `proxy-net` so
nginx and Umami can be reached, and the monitoring network so Prometheus can scrape it.
Flyway runs the migrations on startup. The nginx and Prometheus configs are in `deploy/`.

## Deploying

Pushing to `main` kicks off `.github/workflows/deploy.yml`, which builds and tests, then
connects over Tailscale and SSHes into the server to pull and rebuild. It waits for the
container healthcheck before calling the deploy a success, so a container that won't start
fails the run instead of quietly reporting green.

It needs these secrets: `TS_OAUTH_CLIENT_ID`, `TS_OAUTH_SECRET`, `DEPLOY_HOST`,
`DEPLOY_USER`, `DEPLOY_SSH_KEY`, `DEPLOY_PORT`.

The `.env` file only exists on the server and isn't in git. If it disappears, the stack
won't come back up.

## Monitoring

Actuator listens on its own port with its own Tomcat, so `/actuator/**` simply doesn't
exist on the public one — nginx has nothing to forward to, which felt safer than relying on
a proxy rule someone (me) might delete later. Only `health`, `info` and `prometheus` are
exposed.

```bash
curl http://localhost:9125/actuator/health
```

## A few things I learned the hard way

Most of these cost me an afternoon, so they're written down.

**Don't put underscores in container names.** Tomcat rejects a `Host` header containing `_`
with a 400 before it even routes the request, so `proxy_pass` to `cv_spring_api` fails on
every single page. Express never minded. Took a while to find because the error is a bare
400 with nothing useful in it.

**`UMAMI_BASE_URL` and `UMAMI_SCRIPT_URL` are not the same URL.** One is internal, one is
public. Swap them and the site works perfectly while the counter is quietly dead.

**A wrong-but-valid `UMAMI_WEBSITE_ID` is worse than a typo.** A typo errors. A real ID
belonging to a different site shows you real numbers for the wrong website, and nothing
anywhere complains.

**Postgres only reads the credentials once.** They're baked in when the volume is first
created. Changing `DB_USER` or `DB_PASSWORD` afterwards does nothing until you delete the
volume, which also deletes the data.

**My shell is fish, and the deploy runs as me.** The SSH action uses the login shell, and
fish has no `VAR=$(...)` syntax and treats `status` as read-only. The deploy steps live in
`deploy/deploy.sh` and get run with bash explicitly.

**Prometheus won't tell you it's scraping nothing.** If the app isn't on the monitoring
network the target just sits there DOWN. The site works, the counter works, and you have no
metrics until you go looking.

## Why some of it is built the way it is

**There's only one definition of the ATS resume.** The Thymeleaf template renders the
document, the PDF is generated from that HTML, and the A4 pages you see on screen are that
same PDF rasterised. I didn't want a separate stylesheet for the on-screen version, because
two definitions of "the ATS view" would eventually disagree.

**The PDF embeds its font.** It used to use base-14 Times, which never gets embedded, so
every viewer substituted whatever it had and the preview didn't match the download. It now
ships Liberation Serif inside the file.

**Things fail quietly, on purpose.** If Umami is down the endpoint reports
`available:false`, that result gets cached so it can't slow anything down, and the counter
hides itself. The CV renders either way — nobody reading my resume should ever see an
analytics error.
