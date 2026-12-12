# Decision Log

Peyton Holloway

My extra feature records high scores with user initials over several plays. This is the right size because it does real work behind the scenes in saving progress across games. `Start` plays levels 1-3 consecutively. Score carries over and is recorded on the main page at victory.

Tests:
1) The score page is still there when the program restarts 
2) Scores are sorted in descending order and limited to five
3) Only the best score is kept per initials

| # | Step | Oracle |
| --- | --- | --- |
| 1 | Moving screen + gull | eyes|
| 2 | Space key movement | eyes |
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
| Two kinds of opponents | (1) People walk on the ground with fries. One person jumps each level. (2) Crows will dive from the top of the screen to steal fries. (3) Second level Sal the squirrel goes nuts throwing nuts. |
| Three kinds of things in the world | (1) Obstacles like towers or objects to fly over (2) fries to collect for points (3) hearts spawn in the level for extra health |
| Three stages | Levels 1 to 3. Press `N` to skip to the next level. |
| Animation | The gull has a 7-frame flap. The crows flap and people walk. |
| Twist | Score saves over multiple rounds with an option to type in initials (arcade style). Press `E` to reach the end screen early. |

### Entry 1: Player and Screen
Prompt(s):   Create a sidescrolling game in Main using game panel. The game should scroll right for 30 
             seconds. The seagull should stay at x=200. Every 300 pxls in the x direction create an image sprite with an obstacle at y=400. The obstacles should move with the screen.
Result:     ACCEPTED. Added a setX method in PixelSprite. Created a game loop in Main.java so
            obstacles shift with the scrolling screen. 

Verified by: I ran java Main.java and watched the window. The screen scrolls the right direction.
            The gull stays at the same x value and obstacles appear with the moving level.

Went wrong: Nothing went wrong. Next I am going to put the obstacles/people in arrays for 
            each level and change a few values for appearance before prompting zoo for space bar events.

### Entry 2: Space Key Movement
Prompt(s):   The y-value for the gull sprite should decrease with time. The gull should flap its wings 
             (using the seagull_frames pngs) and increase its y value by 75 pxls when the space bar is pressed.

Result:     ACCEPTED. Created a new class for the seagull sprite. The KeyAdapter methods are
            located in Main. The seagull now flaps its wings when the space bar is pressed.

Verified by: I ran java Main.java and pressed the space bar. The gull moves as prompted.

Went wrong: Zoo Code did exactly as I asked. Now I need to fix the code so the gull cannot move 
            off screen. I also need to inverse the y directions.

### Entry 3: People Walking
Prompt(s):  Create a people sprite. There are five different sprites jeff, jill, jen, jared, and
            joe. Each person has a folder with their own walking frames. Then, in Main, spawn people randomely on the ground. The people should appear to walk in animation but should also move with the scrolling screen. If the people overlap with an obstacle, the person should be in front. Spawn the people in random order and random x-spacing. The average x spacing should be 500 with a deviation of 250 pxl.

Result:     ACCEPTED. Created a new class for the people sprites. Logic to spawn walkers is present
            in main method. 

Verified by: I ran java Main.java. The people appear in random order.

Went wrong: The spacing and animation are great. I need to create an offset and resize the people
            sprites. I may want to condense the game logic by creating helper methods. 

### Entry 4: Collision Zone 

Prompt(s): Create a variable called health count and set it to three. When the gull collides with a 
           person or obstacle, health count decreases by one and the right most heart icon is replaced with an empty heart. If heath count goes to zero, the screen stops scrolling and a white box appears, centered in the middle of the screen, with text that says game over, and a button that says continue. Each sprite image has empty space around the edges, so I want the collision zone to be within the sprite by a certain margin.

Result:  ACCEPTED. Added a variable to track health and display health at top of screen with
         HeartSprite. Created default collision boundaries to the Sprite interface and implements collision events in PixelSprite, SeagullSprite, and PeopleSprite. GamePanel has a new method to check for collisions where, if triggered, the collider calls loseHealth() to decrease health count by 1. Zoo added a MouseListener in GamePanel for the "Game Over" screen.

Verified by: I ran and tested java Main.java. The gull loses a heart when it gets near a person or
             object. The heart icons change color when the player loses a heart. At three collisions, the "Game Over" button appears. The temporary "continue" button resets the game. 

Went wrong: Since Zoo used rectangles for the collision zones, rounder obstacles like the umbrellas 
            and objects with more empty space like the lighthouses, have collision zones that extend past the image. This causes the user to lose a heart when they have not yet collided with an object. I will need to adjust the zones for each image file.

### Entry 5 - Fry Distributions

Prompt(s): Right now the fries are appearing in clusters. There are moments in the game with ten fries in
           one group, and others where there are no fries at all. Add code so that the fries are more evenly distributed.

Result: REJECTED. Zoo Code changed the fry settings from fully random x-positions to stratified, 
        jitter-grid, sampling. I learned that jitter-grids are used to create organic-looking distributions. The code divides the world into equal slots and places one fry per slot with limited jitter. Rather than re-generating an x-value when it interferes with a collider, the new function slightly changes the value to prevent large gaps in placement. 

Verified by: I ran and tested java Main.java. The new function placed fries everywhere. After a few plays
             I found that the random placement would cause frustration in comparing high scores as some of the locations are impossible to reach simultaneously. 

Went wrong: The random locations of the obstacles and random locations of the fries make it difficult to
            compare scores across games. Since I plan to build a score board, I decided to scrap the random x locations and place items at the same spots for each level.

### Entry 6 - Levels 2 and 3

Prompt(s): At the end of the 30 seconds. Move to a white screen. Display "level 1 complete!" with total 
           score (fry count)  and a button to move to the next level. This is the first level. The second level will be similar with a lighter blue background and dark green ground. Instead of palm trees there benches and instead of lighthouses and umbrellas there will be trees. The fries will be in slightly different locations for each level. These will be saved in the sprite location class.

Result: ACCEPTED. Added a level-complete state in GamePanel.java and a method to freeze gameplay and 
        trigger an overlay message. Created a build level method in Main.java to set up levels 1-3. 

Verified by: I ran and tested java Main.java. The "continue" button takes the user to a new level with 
             different colors and sprite obstacles. 

Went wrong: Nothing went wrong. Next I need to have the levels increase in scroll speed. 

### Entry 7 - Crows 

Prompt(s): Next, every level will have crows. The frames for a flapping crow are located in resources. The 
           crows will swoop down (moving the same direction as the scrolling screen) the crow sprites will be rotated 20 degrees counterclockwise on the way down (max y val is 185) and rotated 20 degrees clockwise, from original, on the way up the screen. The crows are also a type of collider. Three should appear per level. Add the location constants to the sprite location class.

Result: ACCEPTED. Created the class CrowSprite. The buildLevel method in Main.java spawns three crows per level.

Verified by: I ran and tested java Main.java. Three crows appear per level. Colliding with a crow causes 
             the player to lose a heart. The crows are at a good size and angle. 

Went wrong: Nothing went wrong. I need to increase the speed of the crows and increase the collision 
            margin. 

### Entry 8 - Add Score Page

Prompt(s): Add a button on the start page that says "Scores." The scores page should have 
           room for five different score entries with columns for initials, fry count, and timestamp. The timestamp is the datetime of completion. The scores will be sorted by the top 5 fry counts. If there is more than one entry for initial, the one with the highest fry count will be saved, and the others of that initial will be deleted.

Result: ACCEPTED. Created Score.java and ScoreManager.java to handle scores over multiple rounds. Updated
        clearLevel in GamePanel.java to reset scores. 

Verified by: I ran the game and played through the 3 levels. Victory prompted for my
             initials. I closed and reopened the app, and my score was on the score page. I asked my friend to play. Both initials showed on the scoreboard. My friend played again and only her highest score was on the board. 

Went wrong: Nothing went wrong. I need to add a way to go back to the start screen
            after Victory or Game Over. 

### Online Images 

Sal the squirrel is from OpenGameArt by alizard
The people are based on PiSKEL template by Fly
All other sprites were created with [PiSKEL](https://www.piskelapp.com/)