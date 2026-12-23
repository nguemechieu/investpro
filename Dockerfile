# syntax=docker/dockerfile:1

FROM maven:3.9.7-eclipse-temurin-21 AS maven
FROM eclipse-temurin:27-jdk AS build
COPY --from=maven /usr/share/maven /usr/share/maven
ENV MAVEN_HOME=/usr/share/maven \
    PATH="/usr/share/maven/bin:${PATH}"
WORKDIR /build

# Keep dependency resolution cached independently of source edits.
COPY pom.xml ./
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp -DskipTests dependency:go-offline
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp -Dmaven.test.skip=true package

# JDK image retains JavaFX's jdk.unsupported.desktop runtime module.
FROM eclipse-temurin:27-jdk AS runtime
ENV DEBIAN_FRONTEND=noninteractive \
    APP_HOME=/app \
    DISPLAY=:0 \
    GEOMETRY=1530x840 \
    DEPTH=24 \
    JAVA_OPTS="-Xmx2g -Xms512m -Djava.awt.headless=false -Dprism.order=sw -Dprism.verbose=false"
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends \
    autocutsel bash ca-certificates fluxbox libasound2t64 libdbus-1-3 libegl1 \
    libfontconfig1 libfreetype6 libgl1 libglib2.0-0 libgtk-3-0 libnss3 \
    libopengl0 libpulse0 libx11-6 libx11-xcb1 libxcb-cursor0 libxcb-icccm4 \
    libxcb-image0 libxcb-keysyms1 libxcb-randr0 libxcb-render-util0 \
    libxcb-shape0 libxcb-sync1 libxcb-xfixes0 libxcb-xinerama0 libxcb-xkb1 \
    libxcomposite1 libxdamage1 libxext6 libxi6 libxinerama1 libxrandr2 \
    libxrender1 libxkbcommon0 libxkbcommon-x11-0 libxtst6 novnc openssl \
    postgresql-client websockify x11-utils x11vnc xauth xclip xsel xvfb \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system --gid 10001 app \
    && useradd --system --uid 10001 --gid app --home-dir /app --shell /usr/sbin/nologin app \
    && install -d --owner=app --group=app /app/data /app/logs /app/output /app/scripts /app/lib
COPY --from=build --chown=app:app /build/target/*.jar /app/investpro.jar
COPY --from=build --chown=app:app /build/target/lib/ /app/lib/
COPY --chown=app:app docker-start.sh /app/scripts/docker-start.sh
COPY --chown=app:app scripts/initialize-desktop-data.sh /app/scripts/initialize-desktop-data.sh
RUN ln -s /app/data/investpro_db.sql /app/investpro_db.sql \
    && sed -i 's/\r$//' /app/scripts/docker-start.sh \
    && chmod 0555 /app/scripts/docker-start.sh /app/scripts/initialize-desktop-data.sh
USER app:app
EXPOSE 5900 6080 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD ["bash", "-c", "</dev/tcp/127.0.0.1/6080"]
CMD ["/app/scripts/docker-start.sh"]
