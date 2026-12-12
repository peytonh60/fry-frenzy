# Fry Frenzy!

In this video game, a seagull flies up and down to collect french fries and avoid obstacles. 

## Description

The aim of the game is to collect the most french fries. The game starts at a home menu where users can view the rules and local high scores. The screen scrolls to the side, and the gull flies upward when the user presses `SPACE`. Colliding with obstacles, people, or crows causes the player to lose a heart. The level resets when the player loses all hearts. One heart appears per round. If the user is already full of health (has three hearts) then the player will gain five french fries. Score carries over and hearts reset between levels. 

At the end of the three levels, a victory screen will appear. The user will be prompted to enter their initials to the score page. After the first play, the user should find their score under the score tab on the main page. The score page displays the top five fry counts. Only the highest score shows per set of initials. 

## Setup

This program was created using VSCode. I recommend using a text editor to install.

```bash
git clone https://github.com/peytonh60/fry-frenzy
cd fry-frenzy
```

## Usage

Open in a text editor like IntelliJ or VS Code and select the run button.

```bash
open src/main/java/Main.java
```

The main menu will open with the title "Fry Frenzy".

## Testing

The JUnit tests live in the flat [`junit-tests/`](junit-tests) directory and run
without the GUI. From inside that directory:

```bash
cd junit-tests
javac -cp junit-platform-console-standalone-1.14.3.jar *.java
java -jar junit-platform-console-standalone-1.14.3.jar execute -cp . --scan-class-path
```

The tests cover the headless game logic (player physics, health, score counter,
crow swoop) and the scoreboard. The scoreboard tests back up and restore
[`junit-tests/scores.dat`](junit-tests/scores.dat), so the data is left unchanged.

## Help

Two keys are built in to troubleshoot:

Press `n` or `N` to skip to the next level
Press `e` or `E` to reach the win screen early

## Author

Peyton Holloway, https://github.com/peytonh60/