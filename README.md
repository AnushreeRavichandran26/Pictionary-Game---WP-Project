# 🎨 Pictionary Game — Java Swing & JDBC Project

## 📌 Overview
The **Pictionary Game** is an interactive **multiplayer desktop application** built using **Java Swing** for the graphical user interface and **JDBC** for backend database integration. It provides a real-time drawing and guessing experience where one player sketches a word while others attempt to guess it within a limited time.

---

## 🧩 Key Features
- 🎮 **Multiplayer Gameplay:** Real-time drawing and guessing between players.  
- 🖊️ **Drawing Canvas:** Mouse-driven drawing area with color picker and clear option.  
- ⏱️ **Timer & Scoreboard:** Countdown timer controls each round; scores update dynamically.  
- 💬 **Chat System:** Players can send messages during gameplay.  
- 🧑‍💻 **User Management:** Player registration, login, and score tracking via MySQL database.  
- 🏆 **Leaderboard:** Displays top players based on total scores.  

---

## 🛠️ Technologies Used
- **Java Swing** – GUI design and event handling  
- **JDBC** – Database connectivity  
- **MySQL** – Persistent data storage  
- **Object-Oriented Programming (OOP)** principles  

---

## ⚙️ System Architecture
1. **Frontend (Swing GUI):** Frames, panels, buttons, text fields, and canvas for drawing.  
2. **Backend (JDBC + MySQL):** Manages authentication, scores, and leaderboards.  
3. **Core Logic:** Handles round transitions, timer management, and game synchronization.

---
1. Clone the repository:
   git clone https://github.com/AnushreeRavichandran26/Pictionary-Game---WP-Project.git

2. Open the project in your IDE (IntelliJ / Eclipse / NetBeans).

3. Set up MySQL:
   - Create a database (e.g., pictionary_db)
   - Update JDBC URL, username, and password in the code

4. Run the **Server** (host) file to start the game session. **(PictioneryGame.java)**

5. Run the **Client** file (on the same or another system) and enter the host’s IP to join.

6. Start playing — one player draws while others guess within the timer!
