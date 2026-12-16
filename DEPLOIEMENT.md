# Déployer Mini Jira sur un serveur (VPS) avec Docker

Ce guide met en ligne toute l'application (Angular + Spring Boot + PostgreSQL)
sur un serveur Linux **gratuit** (Oracle Cloud Always Free), en HTTPS, avec une
seule commande Docker Compose.

## Architecture en production

```
Navigateur ──HTTPS──▶ Caddy (conteneur "web", ports 80/443)
                        ├── /            → fichiers Angular compilés
                        ├── /api/*       → backend Spring Boot (conteneur "backend", 8080)
                        └── /swagger-ui  → backend
                                              └── PostgreSQL (conteneur "db", 5432)
```

Seul Caddy est accessible depuis Internet. Le backend et la base restent
dans le réseau privé de Docker. Caddy obtient et renouvelle seul le
certificat HTTPS (Let's Encrypt).

Fichiers utilisés : `docker-compose.prod.yml`, `frontend/Dockerfile`,
`frontend/Caddyfile`, `backend/Dockerfile` et `.env` (créé à partir de `.env.example`).

---

## 1. Créer le serveur gratuit (Oracle Cloud Always Free)

Oracle Cloud offre une machine virtuelle **ARM (Ampere A1) gratuite à vie**,
dans la limite de **2 OCPU et 12 Go de RAM** au total. Toutes les images
Docker du projet (postgres, maven, eclipse-temurin, node, caddy) existent
en version ARM (arm64) : rien à changer dans le code.

### 1.1 Créer le compte

1. Va sur https://signup.cloud.oracle.com.
2. Choisis ta **Home Region** avec soin : elle est **définitive**, et les
   ressources gratuites n'existent que dans celle-ci. Prends une région proche
   (Frankfurt, Paris, Marseille, Amsterdam...).
3. Une **carte bancaire** est demandée pour vérifier ton identité. Une petite
   somme peut être bloquée puis rendue. Tant que le compte reste en
   « Free Tier », rien n'est facturé.

### 1.2 Créer la clé SSH (sur Windows, PowerShell)

```powershell
ssh-keygen -t ed25519 -C "mini-jira"
Get-Content $env:USERPROFILE\.ssh\id_ed25519.pub
```

Appuie sur Entrée pour garder l'emplacement par défaut. La ligne affichée
(elle commence par `ssh-ed25519`) est ta clé **publique**. Ne partage jamais
le fichier **sans** `.pub` : c'est ta clé privée.

### 1.3 Créer l'instance

Menu **Compute > Instances > Create instance** :

- Name : `mini-jira` ;
- Image : **Canonical Ubuntu 24.04** ;
- Shape : **Change shape > Ampere > VM.Standard.A1.Flex**, avec
  **2 OCPU et 4 Go de RAM** (voir la remarque sur l'inactivité plus bas) ;
- Networking : garde le VCN créé automatiquement, avec
  **« Assign a public IPv4 address »** coché ;
- Add SSH keys : **Paste public keys**, et colle ta clé publique ;
- Boot volume : la taille par défaut (environ 50 Go) est incluse dans le gratuit.

Clique sur **Create**, puis note l'**adresse IP publique** de l'instance.

**Si tu as l'erreur « Out of capacity »** (c'est fréquent : les machines
gratuites sont très demandées) :
- réessaie en changeant l'**Availability Domain** (AD-1, AD-2, AD-3) ;
- réessaie plus tard (tôt le matin ou tard le soir, ça passe souvent mieux) ;
- en dernier recours, passer le compte en **Pay As You Go** donne la priorité
  sur les machines, et reste gratuit tant que tu restes dans les limites
  « Always Free ». Dans ce cas, crée une **alerte de budget à 1 €**
  (menu Billing > Budgets) pour être prévenu au moindre centime.

**Remarque sur l'inactivité :** Oracle peut récupérer une instance gratuite si,
pendant 7 jours, son CPU, son réseau **et** sa mémoire restent tous sous
20 % d'utilisation. Avec 4 Go de RAM, Mini Jira (Java + PostgreSQL) utilise
plus de 20 % de la mémoire, donc l'instance n'est pas considérée comme inactive.
C'est pour ça qu'on ne prend pas les 12 Go.

### 1.4 Ouvrir les ports 80 et 443 dans Oracle Cloud

Sur la page de l'instance : clique sur le **subnet**, puis sur la
**Security List** par défaut, puis **Add Ingress Rules**. Ajoute deux règles :

| Source CIDR | IP Protocol | Destination Port |
|---|---|---|
| `0.0.0.0/0` | TCP | `80` |
| `0.0.0.0/0` | TCP | `443` |

Le port 22 (SSH) est déjà ouvert par défaut.

## 2. Se connecter au serveur

Sur Oracle, l'utilisateur s'appelle `ubuntu` (pas `root`) :

```powershell
ssh ubuntu@IP_DU_SERVEUR
```

Réponds `yes` la première fois. Tu es maintenant dans le terminal du serveur.

## 3. Ouvrir les ports dans le pare-feu d'Ubuntu

Les images Ubuntu d'Oracle ont leur propre pare-feu (iptables) qui bloque
tout sauf SSH. Il faut donc ouvrir 80 et 443 **aussi** ici. N'utilise pas
`ufw` sur Oracle : il entre en conflit avec ces règles.

```bash
sudo iptables -I INPUT 6 -m state --state NEW -p tcp --dport 80 -j ACCEPT
sudo iptables -I INPUT 6 -m state --state NEW -p tcp --dport 443 -j ACCEPT
sudo netfilter-persistent save      # garde les règles après un redémarrage
```

## 4. Préparer le serveur et installer Docker

```bash
# Mises à jour
sudo apt update && sudo apt upgrade -y

# 2 Go de swap : de la marge pour la compilation Maven et Angular
sudo fallocate -l 2G /swapfile && sudo chmod 600 /swapfile
sudo mkswap /swapfile && sudo swapon /swapfile
echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab

# Docker (script officiel)
curl -fsSL https://get.docker.com | sudo sh

# Permet d'utiliser docker sans sudo (il faut se reconnecter ensuite)
sudo usermod -aG docker ubuntu
exit
```

Reconnecte-toi avec `ssh ubuntu@IP_DU_SERVEUR`, puis vérifie :

```bash
docker compose version
```

## 5. Récupérer le projet

```bash
git clone https://github.com/rawdath28/mini-jira.git
cd mini-jira
```

## 6. Configurer les secrets

```bash
cp .env.example .env
openssl rand -base64 24   # copie le résultat pour DB_PASSWORD
openssl rand -base64 48   # copie le résultat pour JWT_SECRET
nano .env
```

Exemple sans nom de domaine, pour un serveur d'IP `203.0.113.10` :

```
DOMAIN=203-0-113-10.sslip.io
DB_PASSWORD=...
JWT_SECRET=...
ADMIN_EMAIL=ton.email@exemple.com
ADMIN_PASSWORD=un-mot-de-passe-solide
```

`sslip.io` est un service gratuit qui transforme une IP en nom de domaine :
`203-0-113-10.sslip.io` pointe vers `203.0.113.10`. Ça suffit pour avoir le HTTPS.

Dans `nano` : Ctrl+O puis Entrée pour enregistrer, Ctrl+X pour quitter.

## 7. Lancer l'application

```bash
docker compose -f docker-compose.prod.yml up -d --build
```

La première fois, compter 5 à 10 minutes (téléchargement des images,
compilation Maven et Angular). Ensuite :

```bash
docker compose -f docker-compose.prod.yml ps            # 3 services "running"
docker compose -f docker-compose.prod.yml logs -f web   # certificat HTTPS
docker compose -f docker-compose.prod.yml logs -f backend
```

Ctrl+C pour quitter les logs (l'application continue de tourner).

## 8. Vérifier

- `https://TON_DOMAINE` : la page de connexion s'affiche, avec le cadenas ;
- connexion avec `ADMIN_EMAIL` / `ADMIN_PASSWORD` ;
- `https://TON_DOMAINE/swagger-ui.html` : la documentation de l'API.

## 9. Mettre à jour après un `git push`

```bash
cd ~/mini-jira
git pull
docker compose -f docker-compose.prod.yml up -d --build
```

Les données restent dans le volume `pgdata`.

## Optionnel : un vrai nom de domaine

1. Achète un domaine (environ 10 €/an chez OVH, Porkbun, Gandi...).
2. Dans sa zone DNS, crée un enregistrement **A** : `minijira.tondomaine.fr` → IP du serveur.
3. Mets `DOMAIN=minijira.tondomaine.fr` dans `.env`, puis relance l'étape 7.

## Dépannage

| Problème | Piste |
|---|---|
| `DOMAIN manquant dans .env` | Le fichier `.env` est absent ou une valeur est vide. |
| Pas de HTTPS, erreur de certificat | Ports 80/443 fermés (Security List Oracle **et** iptables, étapes 1.4 et 3), ou `DOMAIN` ne pointe pas vers l'IP du serveur. Voir `logs web`. |
| Le site ne répond pas du tout | Même vérification des ports. Test depuis le serveur : `curl -I http://localhost`. |
| La page s'affiche mais la connexion échoue | Voir `logs backend` (base pas prête, `JWT_SECRET` trop court...). |
| Le build s'arrête (« Killed ») | Manque de mémoire : vérifier que le swap est actif (`free -h`). |

## Autre option : un VPS payant

Le même guide marche sur un VPS classique (Hetzner, OVH, Scaleway...,
environ 5 €/mois, 2 vCPU et 4 Go de RAM). Seules les étapes 1 et 3 changent :
pas de Security List, et le pare-feu se règle avec
`ufw allow OpenSSH && ufw allow 80 && ufw allow 443 && ufw --force enable`.
