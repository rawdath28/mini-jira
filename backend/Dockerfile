# =====================================================================
# Image Docker du backend Mini Jira
# =====================================================================
# Build "multi-stage" : une 1re image (lourde, avec Maven et le JDK) compile
# le projet, puis on ne garde que le .jar dans une 2e image légère (JRE seul).
# Résultat : une image finale plus petite et sans les outils de build.

# ---- Étape 1 : compilation ----
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app

# On copie d'abord le pom.xml seul : tant qu'il ne change pas, Docker réutilise
# le cache des dépendances au lieu de tout retélécharger à chaque build.
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 mvn -B -q dependency:go-offline || true

COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -q -DskipTests package \
    && cp target/*.jar app.jar

# ---- Étape 2 : exécution ----
FROM eclipse-temurin:25-jre
WORKDIR /app

# Bonne pratique : ne pas faire tourner l'appli en root dans le conteneur.
RUN groupadd --system app && useradd --system --gid app app
USER app

COPY --from=build /app/app.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
