# KeyArena – Multiplayer Typing Competition

## Project Overview
KeyArena is a Java-based multiplayer typing competition application. Multiple players can connect to a central server and participate in a real-time typing race. The application displays typing speed, accuracy, live rankings, and final results.

## Technologies Used
- Java 21
- Java Swing and AWT
- Java Socket Programming (TCP)
- Multithreading
- Object-Oriented Programming
- Collections Framework
- Exception Handling
- File and JAR packaging tools

## Features
1. Graphical login interface.
2. Multiplayer client-server communication.
3. Random typing paragraphs.
4. Five-second countdown before the race.
5. Real-time typing speed (WPM) and accuracy calculation.
6. Live player ranking.
7. Configurable race time.
8. Final scoreboard with winner information.
9. Duplicate player-name validation.
10. Connection and invalid-input error handling.
11. Custom application logo and icon.

## Project Structure
- `src/common` – Shared protocol and player score classes.
- `src/client` – Swing GUI and client-side networking.
- `src/server` – Server and client-handler classes.
- `src/tools` – Application icon generator.
- `resources` – Logo and application icon.
- `dist` – Runnable JAR files.
- `installer` – Windows installer.

## How to Run from Source

Compile:
```powershell
javac -d out src\common\*.java src\server\*.java src\client\*.java src\tools\*.java
```

Start server:
```powershell
java -cp out server.TypingServer
```

Start client:
```powershell
java -cp out client.TypingClient
```

Enter `localhost` when the server and client are running on the same computer.

## Server Commands
- `start` – Start a typing race.
- `list` – Display connected players.
- `time 90` – Set race duration to 90 seconds.
- `quit` – Stop the server.

## Network Configuration
- Protocol: TCP
- Port: 5000
- For LAN multiplayer, clients enter the server computer's IPv4 address.
- Windows Firewall must allow incoming TCP connections on port 5000.

## Testing
The application was compiled, launched, and tested successfully. Multiplayer functionality was demonstrated using two separate client instances connected to the same server through localhost.

## Installation
Run the generated `KeyArena-1.0.0.exe` installer and follow the installation instructions. Launch the server and client using their respective Start Menu shortcuts.

## Developer
B.Tech Computer Science and Engineering Project