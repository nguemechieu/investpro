# Build Python dependencies into a virtual environment for a small runtime stage.
FROM python:3.11-slim AS build
ENV VIRTUAL_ENV=/opt/venv
RUN python -m venv "$VIRTUAL_ENV"
ENV PATH="$VIRTUAL_ENV/bin:$PATH"
WORKDIR /build
COPY requirements.txt ./requirements.txt
RUN --mount=type=cache,target=/root/.cache/pip \
    pip install --no-cache-dir -r requirements.txt

FROM python:3.11-slim AS runtime
ENV VIRTUAL_ENV=/opt/venv \
    PATH="/opt/venv/bin:$PATH" \
    PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    AI_LOCAL_HOST=0.0.0.0 \
    AI_LOCAL_PORT=8010
WORKDIR /app
RUN groupadd --system --gid 10001 app \
    && useradd --system --uid 10001 --gid app --home-dir /app --shell /usr/sbin/nologin app \
    && install -d --owner=app --group=app /app/models
COPY --from=build /opt/venv /opt/venv
COPY --chown=app:app app/ ./app/
COPY --chown=app:app proto/ ./proto/
COPY --chown=app:app ai-service.toml ./ai-service.toml
USER app:app
EXPOSE 8010
HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
    CMD ["python", "-c", "import socket; s=socket.create_connection(('127.0.0.1', 8010), 3); s.close()"]
CMD ["python", "-m", "app.server"]
