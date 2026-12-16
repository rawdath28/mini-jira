# =====================================================================
# Image Docker du frontend Mini Jira (Angular servi par Caddy)
# =====================================================================
# Étape 1 : Node compile l'application Angular en fichiers statiques.
# Étape 2 : Caddy sert ces fichiers, redirige /api vers le backend
#           et obtient tout seul un certificat HTTPS (Let's Encrypt).

# ---- Étape 1 : build Angular ----
FROM node:22-alpine AS build
WORKDIR /app

# Même astuce que pour Maven : on installe les dépendances avant de copier
# le code, pour que Docker garde ce cache tant que package*.json ne change pas.
COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN npx ng build --configuration production

# ---- Étape 2 : serveur web ----
FROM caddy:2-alpine
COPY Caddyfile /etc/caddy/Caddyfile
COPY --from=build /app/dist/frontend/browser /srv
