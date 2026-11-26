KeyArena - Multiplayer Typing Competition (Java Swing + Sockets)

HOW TO RUN 
1. Compile:  javac -d out src\common\*.java src\server\*.java src\client\*.java src\tools\*.java
2. Server:   java -cp out server.TypingServer
             Commands: start | list | quit
3. Client:   java -cp out client.TypingClient
             Enter a name and the server IP (localhost on the same PC).

HOW IT WORKS
- The server sends one paragraph, runs a 5-second countdown, and sends the live ranking.
- Each client calculates its own WPM and accuracy and sends them to the server.
- The server ranks players and sends the final scoreboard.
- Port used: 5000 (allow it in Windows Firewall for two-computer play).