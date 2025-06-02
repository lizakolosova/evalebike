# Team 3 - eVALeBike

---

##### Team members:
- **Geetika Sethi**
- **Liza Kolosova**
- **Tran Huong Tra**
- **Ervin Lepić**
- **Yiannis Anis Ftiti**

---

## Running the Project

1. Clone the repository (`git clone <repository_url>`)
2. Build the project (`./gradlew build`)
3. Run the application (`./gradlew bootRun`)
4. Access the application at: (`http://localhost:8080/`)



## Deploy project

1. ssh -i path/to/id_ed25519_new your_user@your_host
### If you have this project on your machine:
2. cd /your/path
3. git pull
4. sudo docker compose up -d --force-recreate app
### or it you don't
2. git clone https://gitlab.com/kdg-ti/integration-4/2024-2025/team-3/team-3-evalebike.git
3. cd team-3-evalebike
4. sudo docker compose build
4. sudo docker compose up -d --force-recreate app