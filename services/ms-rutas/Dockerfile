# Construcción desde la raíz del monorepo: mvn -pl services/ms-rutas -am
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY . .
RUN mvn -B -q -pl services/ms-rutas -am -DskipTests package

FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
RUN groupadd --system bicisafe && useradd --system --gid bicisafe bicisafe
COPY --from=build /build/services/ms-rutas/target/ms-rutas-0.0.1-SNAPSHOT.jar /app/app.jar
RUN chown -R bicisafe:bicisafe /app
USER bicisafe
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
