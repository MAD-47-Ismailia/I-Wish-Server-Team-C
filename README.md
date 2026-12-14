# i-Wish Server (Team C)

## Prerequisites

Before running the project, ensure you have the following installed:

- **Java Development Kit (JDK) 17** or higher
- **Apache Maven 3.8+**
- **PostgreSQL** (or access to the configured PostgreSQL database)
- **Git**

---

## Screenshots

<!-- Add your application screenshots below -->
| Main Dashboard | Items Dashboard |
| :---: | :---: |
| ![Main Dashboard](screenshots/main-dashboard.png) | ![Items Dashboard](screenshots/items-dashboard.png) |

---

## About the Project

**i-Wish** is a desktop application where users can add friends, create their own wish lists, browse their friends' wish lists, and make their friends happy by contributing to buying items from their wish lists.

This repository is the **server-side** application for **i-Wish**, built with **Java**, **JavaFX**, **PostgreSQL**, an embedded **HTTP Server** (port `8000`), and a **WebSocket Server** (port `8001`) for real-time chat and notifications.

### Server GUI Features

The server includes a **JavaFX Desktop GUI** (`iWish Server Dashboard`) with:

- **Start / Stop Server Button**: Easily start and stop both the HTTP and WebSocket servers.
- **Port Status Labels**: Displays the active ports the server is running on (HTTP port `8000` and WebSocket port `8001`).
- **Server Logs Panel**: Displays live server logs and recent activity.
- **Sidebar Navigation**: Switch between the **Main Dashboard** and the **Items Dashboard**.
- **Items Dashboard**: View all items (products) currently in the system and add new items to the catalog.

---

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/MAD-47-Ismailia/I-Wish-Server-Team-C
cd I-Wish-Server-Team-C
```

### 2. Database Setup

1. Ensure PostgreSQL is running (or create a new PostgreSQL database).
2. Run the DDL queries in [`database.sql`](database.sql) to create the required database tables (and optionally [`seed.sql`](seed.sql) for sample data).
3. To use your own database, open [`DatabaseConnection.java`](src/main/java/com/teamc/iwish/server/DBConnection/DatabaseConnection.java) and update the connection constants (`URL`, `USER`, and `PASSWORD`) with your PostgreSQL credentials:

```java
private static final String URL = "jdbc:postgresql://<HOST>:<PORT>/<DATABASE_NAME>";
private static final String USER = "<YOUR_DB_USERNAME>";
private static final String PASSWORD = "<YOUR_DB_PASSWORD>";
```

### 3. Build and Run

Use Maven with the JavaFX plugin to build and launch the server GUI:

```bash
mvn clean javafx:run
```

Once the dashboard opens, click **Start Server** to launch the HTTP server (`8000`) and WebSocket server (`8001`).

---

## API Endpoints

Base URL: `http://localhost:8000`

| Method | Endpoint | Parameters / Request Body | Response |
| :--- | :--- | :--- | :--- |
| `GET` | `/USER` | None | `200 OK`: `{"status": "Server is running"}` |
| `POST` | `/auth/signup` | Body: `{"fullname", "username", "email", "password"}` | `201 Created`: `{"message": "User registered successfully"}` |
| `POST` | `/auth/login` | Body: `{"identifier", "password"}` | `200 OK`: `{"message": "Login successful", "user": {...}}` |
| `POST` | `/auth/email` | Body: `{"email"}` | `200 OK`: `{"available": boolean, "message": "..."}` |
| `POST` | `/auth/username` | Body: `{"username"}` | `200 OK`: `{"available": boolean, "message": "..."}` |
| `GET` | `/users` | None | `200 OK`: JSON array of all users |
| `GET` | `/products` | None | `200 OK`: JSON array of all products |
| `GET` | `/wishlist` | Query (optional): `?userId=<id>` or `?username=<name>` | `200 OK`: JSON array of wishlist items |
| `GET` | `/user/products` | Query (optional): `?userId=<id>` or `?username=<name>` | `200 OK`: JSON array of wishlist items |
| `POST` | `/wishlist` | Body: `{"userId", "productId"}` | `201 Created`: Updated wishlist array (or `409 Conflict` if already exists) |
| `DELETE` | `/wishlist` | Query: `?userId=<id>&productId=<id>` | `200 OK`: `{"success": true, "message": "Wish removed"}` |
| `POST` | `/contributions` | Body: `{"userId", "wishOwnerId", "productId", "amount"}` | `201 Created`: Contribution result JSON |
| `GET` | `/notifications` | Query: `?userId=<id>` | `200 OK`: JSON array of user notifications |
| `POST` | `/friends/requests` | Body: `{"userId", "friendUsername"}` | `201 Created`: `{"status": "pending"}` |
| `GET` | `/friends/requests` | Query: `?userId=<id>` | `200 OK`: JSON array of pending incoming friend requests |
| `PUT` | `/friends/requests` | Body: `{"friendshipId", "userId", "decision"}` | `200 OK`: `{"status": "<decision>"}` |
| `GET` | `/friends` | Query: `?userId=<id>` | `200 OK`: JSON array of accepted friends |
| `GET` | `/friends/search` | Query: `?userId=<id>&q=<searchTerm>` | `200 OK`: JSON array of matching users with friendship status |
| `GET` | `/friends/wishes` | Query: `?userId=<id>` | `200 OK`: JSON array of friends' wish list items |
| `POST` | `/chats/secret/join` | Body: `{"wishOwnerId", "productId", "userId"}` | `200 OK`: `{"message": "...", "conversation": {...}}` |
| `POST` | `/chats/private/create` | Body: `{"user1Id", "user2Id", "createdBy"}` | `200 OK`: `{"message": "...", "conversation": {...}}` |
| `POST` | `/chats/conversations` | Body: `{"userId"}` | `200 OK`: `{"message": "...", "conversations": [...]}` |
| `POST` | `/chats/messages` | Body: `{"conversationId", "userId", "limit", "offset"}` | `200 OK`: `{"message": "...", "messages": [...]}` |
| `POST` | `/chats/messages/send` | Body: `{"conversationId", "userId", "content"}` | `201 Created`: `{"message": "...", "data": {...}}` |

---

## ER Diagram

<!-- Add your ER Diagram image or Mermaid diagram below -->
![ER Diagram](screenshots/er-diagram.png)

---

## Contributors

<!-- Replace <OWNER>/<REPO> with your GitHub repository path -->
<a href="https://github.com/MAD-47-Ismailia/I-Wish-Server-Team-C/graphs/contributors">
  img src="https://contrib.rocks/image?repo=MAD-47-Ismailia/I-Wish-Server-Team-C" alt="Contributors" />
</a>
