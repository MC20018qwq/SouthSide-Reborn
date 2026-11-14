FROM gradle:8.14.3-jdk21 AS build
WORKDIR /workspace
COPY build.gradle settings.gradle ./
COPY src ./src
RUN gradle --no-daemon installDist

FROM eclipse-temurin:21-jre-jammy
RUN groupadd --gid 10001 southside && useradd --uid 10001 --gid southside --no-create-home southside
WORKDIR /opt/southside
COPY --from=build --chown=10001:10001 /workspace/build/install/southside-auth-server/ ./
USER 10001:10001
ENV SOUTHSIDE_BIND=0.0.0.0
EXPOSE 13789
ENTRYPOINT ["/opt/southside/bin/southside-auth-server"]
CMD ["serve"]
