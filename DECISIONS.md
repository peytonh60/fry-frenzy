# Decision Log

Peyton Holloway

My extra feature records high scores with user initials over several plays. This is the right size because it does real work behind the scenes in saving progress across games. `Start` plays levels 1-3 consecutively. Score carries over and is recorded on the main page at victory or game over.

Tests:
1) Fry count is the sum of scores over the 3 levels
2) Both win and loss scores are added to the score page
3) The score page is still there when the program restarts 


| # | Step | Oracle |
| --- | --- | --- |
| 1 | Moving screen + gull | eyes|
| 2 | Space key movement | eyes (focus trap) |
| 3 | Obstacles block + health decreases on collision | test/run |
| 4 | Gull collects fries and hearts | eyes + run  |
| 5 | People run with fries + health decreases on collision | eyes + run|
| 6 | Game over at zero hearts | run |
| 7 | Victory screen with score at end of each level + hearts reset | run |
| 8 | Levels 2 and 3 | test/run |
| 9 | Character animation | eyes |
| 10 | Title screen with score page | eyes |
| 11 | Twist, scores (fry counts) add over the 3 levels and reset for a new game | test/run |
| 12 | Twist, score page is still present when game restarts | test/run |

| Requirement | Where to see it |
| --- | --- |
| Two kinds of opponents | (1) People walk on the ground with fries. (2) Crows will dive from the top of the screen to steal fries. |
| Three kinds of things in the world | (1) Obstacles like towers or buildings to fly over (2) fries to collect for points (3) hearts to collect extra health |
| Three stages | Levels 1 to 3. Press `N` to skip to the next level. |
| Animation | The gull has a 7-frame flap. The crows flap and people get mad when a bird steals their fries. |
| Twist | Score saves over multiple rounds with an option to type in initials (arcade style). Press `E` to reach the end screen early. |

### Entry 1: Player and Screen
Prompt(s):   Create a sidescrolling game in Main using game panel. The game should scroll right for 30 seconds. The seagull should stay at x=200. Every 300 pxls in the x direction create an image sprite with an obstacle at y=400. The obstacles should move with the screen.

Result:     ACCEPTED. Added a setX method in PixelSprite. Created a game loop in Main.java so
            obstacles shift with the scrolling screen. 

Verified by: I ran java Main.java and watched the window. The screen scrolls the right direction.
            The gull stays at the same x value and obstacles appear with the moving level.

Went wrong: Nothing went wrong. Next I am going to put the obstacles/people in arrays for 
            each level and change a few values for appearance before prompting zoo for space bar events.

### Entry 2: Space Key Movement
Prompt(s):   The y-value for the gull sprite should decrease with time. The gull should flap its wings (using the seagull_frames pngs) and increase its y value by 75 pxls when the space bar is pressed.

Result:     ACCEPTED. Created a new class for the seagull sprite. The KeyAdapter methods are
            located in Main. The seagull now flaps its wings when the space bar is pressed.

Verified by: I ran java Main.java and pressed the space bar. The gull moves as prompted.

Went wrong: Zoo Code did exactly as I asked. Now I need to fix the code so the gull cannot move 
            off screen. I also need to inverse the y directions.

### Online Images 
All sprites were created with [PiSKEL](https://www.piskelapp.com/)
The people are based on PiSKEL template by Fly