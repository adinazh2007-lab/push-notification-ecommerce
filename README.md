# Push Notification in an E-Commerce System

Creative exam project, "Information and Communication Technologies".
Student: Zhantassova Adina, ID 10624206, group ISU(US)-24-1. Topic #12.

## Structure

```
java-app/    Java 17 + Maven: Repository Pattern, PostgreSQL and MongoDB repositories
web-app/     Node.js + Express REST API (/items) + HTML/CSS/JS frontend, uses PostgreSQL
database/    postgres.sql (table + sample data), mongo.js (collection + sample data)
docs/        UML class and deployment diagrams, screenshot
docker-compose.yml   optional: starts PostgreSQL and MongoDB
```

## 1. Start the databases

Option A, Docker: `docker compose up -d` (PostgreSQL runs on port 5434 so it does not clash with a local PostgreSQL)

Option B, installed locally:
```
psql -U postgres -c "CREATE DATABASE ecommerce;"
psql -U postgres -d ecommerce -f database/postgres.sql
mongosh database/mongo.js
```
Default PostgreSQL login is postgres / postgres. Change it in
`java-app/src/main/resources/app.properties` and `web-app/.env.example` if yours is different.

## 2. Java application

```
cd java-app
mvn package
java -jar target/push-notification-app.jar postgres
java -jar target/push-notification-app.jar mongo
```
The argument picks the repository. The service and menu code stay the same for both databases.
(In IntelliJ IDEA: open the java-app folder as a Maven project, run `Main`, put `postgres` or `mongo` in Program arguments.)

## 3. Web application

```
cd web-app
npm install
npm start
```
Open http://localhost:3001

If the database password is not `postgres`:
Windows PowerShell: `$env:DATABASE_URL="postgres://postgres:YOURPASS@localhost:5432/ecommerce"; npm start`

## REST API

| Method | URL | Action |
|---|---|---|
| GET | /items | all notifications (filters: ?status=SENT, ?type=PROMOTION) |
| GET | /items/:id | one notification |
| POST | /items | create |
| PUT | /items/:id | full update |
| PATCH | /items/:id | partial update (for example only status) |
| DELETE | /items/:id | delete |

Example body:
```json
{ "userId": 101, "title": "Order shipped", "message": "Your order is on the way", "type": "ORDER_UPDATE", "status": "PENDING" }
```
