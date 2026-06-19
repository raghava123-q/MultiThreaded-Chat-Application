*COMPANY*: CODTECH IT SOLUTIONS

*NAME*:KOTHAPALLI RAGHAVENDRA

*INTERN ID*:CTIS9780

*DOMAIN*:JAVA PROGRAMMING

*DURATION*:8 WEEKS

*MENTOR*:NEELAM SANTOSH

# Multithreaded Chat Web Application

A production-quality, real-time web-based chat application built using a **Java Spring Boot backend** with WebSockets, and a premium, responsive **HTML5/CSS3/JavaScript single-page frontend** featuring glassmorphic designs.

This application transitions traditional terminal socket-based chatrooms into a modern web experience. It supports user registration (Sign Up), authentication (Login), password recovery (Forgot Password with simulated 6-digit OTP verification), active online users monitoring, and bidirectional real-time messaging (both public rooms and private target unicasting).

---

## 🌟 Key Features

### 1. Robust Authentication & Session Control
- **User Registration (Sign Up)**: Registers new usernames with input length filters (3-15 characters), character restrictions (alphanumeric and underscores), and case-insensitive duplication guards.
- **Login Verification**: Verifies passwords against registered accounts stored in-memory using concurrent thread-safe collections.
- **Forgot Password & OTP Flow**: Requests a password reset and generates a random 6-digit OTP code which is printed directly into the server logs/console (acting as a mock SMS/Email service).
- **Password Reset**: Accepts the OTP code, verifies its expiration timeframe (5 minutes), and securely updates user credentials.

### 2. Live Chat Engine
- **Full-Duplex WebSockets**: Employs real-time message broadcasting using Java WebSockets.
- **Dynamic Online User List**: Displays a live sidebar indicating active users. The sidebar refreshes dynamically via regular client poll cycles.
- **Private Messaging**: Directly message specific users using the syntax: `/msg <username> <message>`. Alternatively, click on any username in the sidebar to auto-populate the private messaging template.
- **System Events**: Broadcasts real-time events when users join or disconnect from the room.

### 3. Visual Glassmorphism Frontend
- Premium custom dark mode styled with rich CSS gradients and interactive elements.
- Fluid transitions between registration, password reset, and chat screens.

---

## 🏗️ Architecture Design

```
                     +---------------------------------------+
                     |         Web Browser Client            |
                     |   (HTML5 / CSS3 / Vanilla JS SPA)     |
                     +-------------------+-------------------+
                                         |
                       HTTP / REST API   |   WebSockets (TCP)
                       (Auth Actions)    |   (Live Chat Log)
                                         v
                     +-------------------+-------------------+
                     |           Java Web Server             |
                     |       (Spring Boot & Tomcat)          |
                     +-------------------+-------------------+
                                         |
                     +-------------------+-------------------+
                     |        WebSocket Message Broker       |
                     |    (ChatWebSocketHandler Engine)      |
                     +-------------------+-------------------+
                                         |
                     +-------------------+-------------------+
                     |         In-Memory User DB             |
                     |       (ConcurrentHashMap)             |
                     +---------------------------------------+
```

### Concurrency and Thread Safety
To support scale and multi-client connections:
- **Thread Pool Management**: Spring Boot's internal Tomcat container handles incoming HTTP and WebSocket requests concurrently across an asynchronous thread pool.
- **Thread-safe Maps**: User databases and active WebSocket sessions are maintained inside `ConcurrentHashMap` instances. This prevents race conditions and `ConcurrentModificationException` during registration, login, broadcasting, and disconnection events.
- **Decoupled Architecture**: Strictly follows Clean Architecture and SOLID design principles, dividing models (`User`), controllers (`AuthController`), WebSocket configuration (`WebSocketConfig` & `ChatWebSocketHandler`), and UI presentation layers.

---

## 📂 Project Structure

```
multithreaded-chat-app/
├── pom.xml                                   # Maven dependencies
├── run.ps1                                   # Local launcher script
├── README.md                                 # Technical documentation
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── example/
        │           └── chatapp/
        │               ├── controller/
        │               │   └── AuthController.java        # REST APIs (Signup, Login, OTP)
        │               ├── model/
        │               │   └── User.java                  # Model details
        │               ├── websocket/
        │               │   ├── ChatWebSocketHandler.java  # Socket router
        │               │   └── WebSocketConfig.java       # Socket configuration
        │               └── ChatWebApplication.java        # Spring Boot Entry
        └── resources/
            ├── application.properties                # Port configurations
            └── static/                                # Frontend Assets
                ├── css/
                │   └── style.css                     # Premium styling
                ├── js/
                │   └── app.js                        # Websocket engine script
                └── index.html                        # Base HTML index
```

---

## 🚀 Running the Project

### Option 1: Automatic Shell Setup (Recommended)
If your computer does not have Maven installed globally, run the portable launcher script in your PowerShell console. It handles downloading Maven locally and starting the application:
```powershell
.\run.ps1
```

### Option 2: Running via Global Maven
If Maven is installed on your machine:
```powershell
mvn spring-boot:run
```

### Option 3: IDE Run
1. Open the project folder in **IntelliJ IDEA**, **Eclipse**, or **VS Code**.
2. Run the main method inside `ChatWebApplication.java`.

---

## 💻 Testing the Authentication Flow
1. Open **`http://localhost:8080`** in your browser.
2. Select **Create an Account**, register a username, and log in.
3. Open a second private window (incognito mode) to log in with another account.
4. Try requesting a password reset:
   - Click **Forgot Password** and submit your username.
   - Look at your IDE/terminal server stdout logs. You will see an `[OTP DISPATCH MOCK]` box showing the 6-digit code.
   - Enter the code in the reset form with your new password to successfully log in.
5. In the chatroom, click on another user's name in the online sidebar to instantly send them a private message.

## Output
<img width="1918" height="962" alt="Image" src="https://github.com/user-attachments/assets/1864f586-430f-407f-ab83-286926223fbb" />
<img width="1918" height="977" alt="Image" src="https://github.com/user-attachments/assets/0744d69b-8db1-4c69-8558-2bc37521d945" />
<img width="1918" height="966" alt="Image" src="https://github.com/user-attachments/assets/4da864be-70c5-4561-bf62-382144afae8d" />
<img width="1918" height="970" alt="Image" src="https://github.com/user-attachments/assets/558dcfc9-8351-43e4-8e2f-3d72664af218" />

