# coverflex-sure-sync

A small Kotlin + Spring Boot service that copies [Coverflex](https://www.coverflex.com) movements into [Sure](https://github.com/we-promise/sure) and/or [Actual Budget](https://actualbudget.org) (through the official [`@actual-app/api`](https://actualbudget.org/docs/api/) Node client, bundled in the Docker image; no extra container needed).

Sync is one-way (Coverflex → target) and runs:

- once at startup,
- Monday–Saturday at 08:00,
- on demand with `POST /sync`.

For each target, the sync starts the day after the latest transaction already in the destination account and fetches Coverflex movements up to today.

## Requirements

- Java 21 (to build/run locally), or Docker
- A Coverflex account
- A Sure instance and/or an Actual Budget server
- For Actual when running outside Docker: Node.js 22+ and `cd actual && npm ci` (the Docker image already includes both)

## Configuration

Settings are Spring properties, so they can be set as environment variables (`SURE_API_KEY`) or in any other Spring-supported way. Keep secrets out of the repository.

| Property | Env var | Default | Description |
| --- | --- | --- | --- |
| `sync.targets` | `SYNC_TARGETS` | `actual` (see `application.properties`) | `sure`, `actual` or `sure,actual` |
| `coverflex.url` | `COVERFLEX_URL` | `https://menhir-api.coverflex.com/api/` | Coverflex API base URL |
| `coverflex.token` | `COVERFLEX_TOKEN` | – | Coverflex user agent token (see below) |
| `coverflex.email` | `COVERFLEX_EMAIL` | – | Coverflex login email |
| `coverflex.password` | `COVERFLEX_PASSWORD` | – | Coverflex password |
| `sure.url` | `SURE_URL` | – | Sure base URL |
| `sure.api-key` | `SURE_API_KEY` | – | Sure API key |
| `sure.target-account-name` | `SURE_TARGET_ACCOUNT_NAME` | `coverflex` | Sure destination account |
| `actual.url` | `ACTUAL_URL` | – | Actual server URL, e.g. `http://actual:5006` |
| `actual.api-key` | `ACTUAL_API_KEY` | – | Actual API key: Settings → General → Security → API keys |
| `actual.budget-sync-id` | `ACTUAL_BUDGET_SYNC_ID` | – | Actual: Settings → Show advanced settings → **Sync ID** (not the account ID) |
| `actual.target-account-name` | `ACTUAL_TARGET_ACCOUNT_NAME` | `coverflex` | Actual destination account (case-insensitive substring match, open accounts only) |
| `actual.data-dir` | `ACTUAL_DATA_DIR` | `actual-data` | Local cache of the downloaded budget. Mount a volume to keep it between restarts |

The `sure.*` properties are only needed when `sure` is in `sync.targets`; likewise for `actual.*`. The Coverflex properties are always required.

### Get the Coverflex token

1. Log in to Coverflex in your browser.
2. Open Developer Tools → Network and reload the page.
3. Select the request to `https://menhir-api.coverflex.com/api/employee/sessions/trust-user-agent`.
4. In its response, copy the `user_agent_token` value into `COVERFLEX_TOKEN`.

The service renews the Coverflex JWT on its own while running.

## Run

### Locally

```sh
export COVERFLEX_TOKEN='...' COVERFLEX_EMAIL='...' COVERFLEX_PASSWORD='...'
export SYNC_TARGETS=sure
export SURE_URL='...' SURE_API_KEY='...'

./gradlew bootRun
```

### Docker

```sh
docker run -d --name coverflex-sure-sync -p 33030:33030 \
  -e COVERFLEX_TOKEN=... -e COVERFLEX_EMAIL=... -e COVERFLEX_PASSWORD=... \
  -e SYNC_TARGETS=sure -e SURE_URL=... -e SURE_API_KEY=... \
  fredericoapolonia/coverflex-sure-sync:latest
```

The service listens on port `33030`.

## HTTP endpoints

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/sync` | Run a sync now |
| `POST` | `/token/update` | Replace the Coverflex token. JSON body: `{"token": "..."}` |
| `GET` | `/token/expiry` | Expiry date of the current Coverflex token |

These endpoints have no authentication. Do not expose the service publicly.

## Development

```sh
./gradlew test      # NOTE: see below
./gradlew bootJar   # build/libs/*.jar
```

The existing tests are integration tests that call the real Coverflex and Sure APIs, so they need valid credentials in the environment (as above) and will fail without them.

## Publish a version

The Docker image is `fredericoapolonia/coverflex-sure-sync`. The version comes from the latest git tag (axion-release). On a clean, reviewed commit:

```sh
git tag v0.1.8       # choose the next version
git push origin v0.1.8
docker login
./gradlew pushDocker
```

`pushDocker` publishes both the version tag and `latest` for amd64 and arm64. `buildDockerArm` / `buildDockerX86` build a single-platform image locally.
