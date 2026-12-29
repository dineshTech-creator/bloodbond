# Free Deployment Guide — BloodBond

BloodBond is now ready to deploy for free using **Docker** + **Render** (free HTTPS web service) + any free MySQL database (such as **Aiven**, **TiDB Cloud**, or **FreeSQLDatabase**), OR for instant mobile testing via **Cloudflare Tunnel**.

> **Important:** Browser GPS tracking works on `http://localhost:8080` locally, and requires **HTTPS** on real phones/domains. Both options below give you free HTTPS.

---

## Option 1: Free Cloud Hosting (Render + Free MySQL)

1. **Create a free MySQL database**
   - Sign up on a free MySQL provider (e.g. **Aiven for MySQL** free tier or **TiDB Cloud** Serverless).
   - Import `database/bloodbond.sql` (or create an empty database named `bloodbond` — Hibernate creates/updates tables automatically).
   - Note your `host`, `port`, `database`, `username`, and `password`.
   - **If your host uses MySQL 8.0**: update `mysql-connector-java` in `pom.xml` to `com.mysql:mysql-connector-j:8.0.33` and set:
     - `DB_DRIVER=com.mysql.cj.jdbc.Driver`
     - `HIBERNATE_DIALECT=org.hibernate.dialect.MySQL8Dialect`

2. **Push this project to GitHub**
   - Wait before pushing: rotate/remove your real Gmail app password and DB password from `src/main/resources/application.properties` if the repo is public.

3. **Deploy on Render (Free Tier)**
   - Go to [render.com](https://render.com) → **New → Blueprint** → select your GitHub repository.
   - Render automatically detects `render.yaml` and `Dockerfile`.
   - Fill in these environment variables:
     | Variable | Example Value |
     |---|---|
     | `APP_BASE_URL` | `https://your-app-name.onrender.com` *(used in email tracking map links)* |
     | `DB_URL` | `jdbc:mysql://HOST:PORT/bloodbond?useUnicode=true&characterEncoding=UTF-8&useSSL=true` |
     | `DB_USERNAME` | your DB user |
     | `DB_PASSWORD` | your DB password |
     | `MAIL_USERNAME` | your Gmail address |
     | `MAIL_PASSWORD` | your 16-character Gmail App Password |
     | `MAIL_FROM` | your Gmail address |
     | `ADMIN_USERNAME` | `admin` |
     | `ADMIN_PASSWORD` | strong password |
   - Click **Deploy**. Render builds the Docker image and gives you a free `https://...onrender.com` URL.

---

## Option 2: Fastest Free Demo on Your Phone (Cloudflare Tunnel)

No cloud database needed — runs directly from your PC with a free HTTPS link:

1. Start BloodBond locally:
   ```cmd
   java -jar target\bloodbond-1.0.0.jar
   ```
2. In another terminal, run:
   ```cmd
   cloudflared tunnel --url http://localhost:8080
   ```
3. Copy the `https://....trycloudflare.com` URL, stop BloodBond, and restart it with `APP_BASE_URL` set so emailed map links open that HTTPS link:
   ```cmd
   set APP_BASE_URL=https://YOUR-URL.trycloudflare.com
   java -jar target\bloodbond-1.0.0.jar
   ```

---

## How the Email Tracking Map Link Works

When an admin approves a donor response:
- Live tracking turns **ON** automatically (seeded with the donor's saved GPS coordinates).
- BloodBond sends an HTML email to the receiver with:
  - **Open Live Tracking Map** button → `{APP_BASE_URL}/track/{requestId}?token={token}` (opens the live updating Leaflet/OpenStreetMap web page directly — no login required for read-only viewing).
  - **View Donor Pin on OpenStreetMap** link (direct pin link when coordinates are saved).
- Once the receiver marks the request **Complete / Stop**, live tracking stops and further GPS updates are blocked.
