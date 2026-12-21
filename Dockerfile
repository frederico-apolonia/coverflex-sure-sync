FROM eclipse-temurin:21-jre-alpine

# Node runs the official Actual client (actual/actual-cli.mjs)
RUN apk add --no-cache nodejs npm

WORKDIR /app

COPY actual/package.json actual/package-lock.json actual/
# better-sqlite3 has no prebuilt binary for Alpine/Node 24, so build it and drop the toolchain
RUN apk add --no-cache --virtual .build-deps python3 make g++ \
    && cd actual && npm ci --omit=dev && npm cache clean --force \
    && apk del .build-deps
COPY actual/actual-cli.mjs actual/

COPY build/libs/*.jar app.jar

EXPOSE 33030

ENTRYPOINT ["java", "-jar", "app.jar"]
