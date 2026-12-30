# CivicConnect

Smart Citizen Services & Grievance Management Platform by Akash Pandi S.
Built with HTML, CSS, JavaScript, Java (HttpServer + JDBC) and MySQL.

Features: submit complaint, view complaints, update complaint status.

## Run locally
```bash
javac Server.java
java -cp ".:mysql-connector.jar" Server
# open http://localhost:8080
```

## Deploy (Render)
Connect this repo on Render as a Docker web service (free plan), or use the included `render.yaml` Blueprint.
Optional environment variables for a hosted MySQL database:
- `DB_URL` e.g. `jdbc:mysql://HOST:3306/civicconnect`
- `DB_USER`
- `DB_PASSWORD`

Without DB variables the app still runs with in-memory storage (data resets on restart).
Never commit real passwords to this repo.
