Number Guessing Game
====================

Project: A Java Swing desktop application that lets the user guess a randomly generated number with difficulty levels, attempts limit, scoring and statistics.

Structure:
- src/main/java/com/guessinggame/Main.java
- src/main/java/com/guessinggame/GameLogic.java
- src/main/java/com/guessinggame/GameUI.java
- pom.xml

How to run in IntelliJ IDEA:
1. Open IntelliJ and choose "Open" and select the project folder `NumberGuessingGame`.
2. IntelliJ will detect a Maven project (or mark the folder as a project). If prompted, import as Maven project.
3. Build and run the `Main` class found in `com.guessinggame`.

Or via command line (Maven):

```bash
mvn compile
mvn exec:java -Dexec.mainClass="com.guessinggame.Main"
```
