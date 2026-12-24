# 本番構成の API イメージ。
# ビルド → 実行を分け、Distroless には Java 実行環境、jar とヘルスチェックだけを置く。

FROM docker.io/library/eclipse-temurin:25.0.5.1_2-jdk@sha256:a3004be8af9de358fb952d3535a3c3475d16d32430b9dff29f91a6fb8f9c8677 AS build
WORKDIR /build

# 依存の解決結果をレイヤーキャッシュに残すため、まずビルド定義だけを入れる
COPY gradlew ./
COPY gradle gradle
COPY settings.gradle build.gradle gradle.lockfile settings-gradle.lockfile ./
COPY config config
RUN ./gradlew --no-daemon --console=plain dependencies --configuration runtimeClasspath > /dev/null

COPY src src
# 検証は CI で実施済みのため、ここでは jar を作るだけにする
RUN ./gradlew --no-daemon --console=plain bootJar -x test \
    && cp build/libs/*.jar /build/app.jar

# シェルを含まない実行イメージ用に、依存なしの TCP ヘルスチェックをコンパイルする。
COPY docker/HealthCheck.java ./HealthCheck.java
RUN mkdir -p /build/healthcheck && javac -d /build/healthcheck HealthCheck.java

FROM gcr.io/distroless/java25-debian13:nonroot@sha256:1824306a43ade0e23658a606e8b6bd4422778a5e5d437cfc7c4035dce32396ca
WORKDIR /app

# Distroless の既存 nonroot ユーザーを使う。シェルやユーザー追加コマンドは不要。
USER 65532:65532

COPY --from=build /build/app.jar app.jar
COPY --from=build /build/healthcheck /app/healthcheck

EXPOSE 8080
# APP_PEPPER は未設定だと起動しない (本番で必須)。DB_URL などは compose 側で渡す。
ENTRYPOINT ["/usr/bin/java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
