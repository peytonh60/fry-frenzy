Colliding with Obstacles 

Prompt: Create a variable called health count and set it to three. When the gull collides with a person or obstacle, health count decreases by one and the right most heart icon is replaced with an empty heart. If heath count goes to zero, the screen stops scrolling and a white box appears, centered in the middle of the screen, with text that says game over, and a button that says continue. Each sprite image has empty space around the edges, so I want the collision zone to be within the sprite by a certain margin.

Result: The prompt was too long. Next prompt I was better about dividing tasks. Zoo eventually constructed a to-do list for each task. The qwen3 added a constant collision margin variable to each sprite and a getBounds method for each sprite.

Here is the getBounds method from SeagullSprite.java
```
@Override
public Rectangle getBounds() {
    if (lastBounds == null) {
        return null;
    }
    return new Rectangle(lastBounds.x + COLLISION_MARGIN, lastBounds.y + COLLISION_MARGIN,
            lastBounds.width - 2 * COLLISION_MARGIN, lastBounds.height - 2 * COLLISION_MARGIN);
}
```

The method returns the gull's collision rectangle, inset by COLLISION_MARGIN on every side so the transparent border around the sprite does not trigger hits. 

Zoo's collision margins were much lower than they are now. I tested the game and edited the margins so that the gull could reach the edge of the obstacle without losing a heart. 

The model also added HeartSprite.java to represent hearts and empty hearts. A new variable was added in GamePanel to track the health count and draw hearts. The checkCollisions method in GamePanel runs each timer tick to test bounds. On the first hit, it ignores that collider and triggers the loseHealth method. 

```
private void checkCollisions() {
    if (player == null) {
        return;
    }
    Rectangle pBounds = player.getBounds();
    if (pBounds == null) {
        return;
    }
    for (int i = 0; i < colliders.size(); i++) {
        Rectangle cBounds = colliders.get(i).getBounds();
        if (cBounds != null && pBounds.intersects(cBounds)) {
            colliders.remove(i);
            loseHealth();
            return;
        }
    }    
}

private void loseHealth() {
    int emptied = healthState.loseHealth();
    if (emptied >= 0 && emptied < hearts.size()) {
        hearts.get(emptied).setEmpty(true);
    }
}
```
Then, at zero hearts, GamePanel.paintComponent draws a white box for "Game Over" with a "Continue" button. The continue button starts the game back at the beginning of the level. 