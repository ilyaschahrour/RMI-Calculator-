# RMI Calculator

Distributed calculator with Java RMI (add, sub, multiply, div) and a Swing client.

## Structure
src/calculator/
- CalculatriceIntf.java  (Step 1 - remote interface)
- CalculatriceImp.java   (Step 2 - remote object)
- Serveur.java           (Step 3 - server + Registry on 1099)
- Client.java            (Step 4 - Naming.lookup + Stub)
- CalculatorFrame.java   (Swing GUI used by the client)

## Compile (from the RmiCalculator folder, JDK 8+)
    javac -d out src/calculator/*.java

## Run (two separate terminals)
1. Server (first):  java -cp out calculator.Serveur
   Wait for: "RMI server is ready."
2. Client:          java -cp out calculator.Client

Windows: same commands in cmd/PowerShell. Two computers: replace "localhost"
in Serveur.URL by the server's IP address (the client reads it from there).
