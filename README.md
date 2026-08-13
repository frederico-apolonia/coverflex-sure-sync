# coverflex-sure-sync

Copies Coverflex movements to Sure and/or Actual. It runs at startup, Monday–Saturday at 08:00, or with `POST /sync`.

## Configure and run

Java 21 is required. Keep secrets outside the repository, for example in your shell:

```sh
export COVERFLEX_TOKEN='...'
export COVERFLEX_EMAIL='...'
export COVERFLEX_PASSWORD='...'
export SURE_URL='...'
export SURE_API_KEY='...'
```

Choose the destination with `SYNC_TARGETS=sure`, `actual`, or `sure,actual`.

For Actual, also set:

```sh
export ACTUAL_URL='http://actual-http-api:5007/' # actual-http-api base URL
export ACTUAL_API_KEY='...'                      # API key configured in actual-http-api
export ACTUAL_BUDGET_SYNC_ID='...'               # Actual Budget: Settings → Show advanced settings → Sync ID
export ACTUAL_TARGET_ACCOUNT_NAME='coverflex'    # destination account name
```

```sh
./gradlew test
./gradlew bootRun
```

The service listens on port 33030. Build a jar with `./gradlew bootJar`.

## Get the Coverflex token

1. Log in to Coverflex in your browser.
2. Open Developer Tools → Network and reload the page.
3. Select the request to `https://menhir-api.coverflex.com/api/employee/sessions/trust-user-agent`.
4. In its response, copy the `user_agent_token` value into `COVERFLEX_TOKEN`.

## Publish a version

The Docker image is `fredericoapolonia/coverflex-sure-sync`. After tests pass and you are on a clean, reviewed commit:

```sh
git tag v0.1.7       # choose the next version
git push origin v0.1.7
docker login
./gradlew pushDocker
```

`pushDocker` publishes both `v0.1.7` and `latest` for amd64 and arm64.
