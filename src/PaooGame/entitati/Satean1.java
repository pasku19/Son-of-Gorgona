package PaooGame.entitati;

import PaooGame.main.GamePanel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Objects;
import java.util.Random;

public class Satean1 extends Entity {

    private BufferedImage[] sprites;
    private BufferedImage currentSprite;
    private int width;
    private int height;

    private int currentSpriteIndex;
    private int animationTick;
    private int animationSpeed;

    private float moveSpeed;
    private int direction;
    private Random random;

    private int movementTimer;
    private int idleTimer;
    private boolean isMoving;

    public Satean1(GamePanel gp, int x, int y) {
        super(gp);
        this.x = x;
        this.y = y;
        loadSprites();
        this.width = sprites[0].getWidth();
        this.height = sprites[0].getHeight();

        this.currentSpriteIndex = 0;
        this.animationTick = 0;
        this.animationSpeed = 15;

        this.moveSpeed = 1.5f;
        this.direction = 1;
        this.random = new Random();

        this.movementTimer = 0;
        this.idleTimer = 0;
        this.isMoving = false;

        decideNextAction();
    }

    private void loadSprites() {
        try {
            sprites = new BufferedImage[4];

            sprites[0] = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/textures/npc/satean1.png")));
            sprites[1] = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/sprites/satean/satean2.png")));
            sprites[2] = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/sprites/satean/satean3.png")));
            sprites[3] = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/sprites/satean/satean4.png")));

            currentSprite = sprites[0];
        } catch (Exception e) {
            e.printStackTrace();
            // Creează un sprite gol în caz de eroare
            sprites = new BufferedImage[1];
            sprites[0] = new BufferedImage(32, 64, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = sprites[0].createGraphics();
            g.setColor(Color.RED);
            g.fillRect(0, 0, 32, 64);
            g.dispose();
            currentSprite = sprites[0];
        }
    }

    private void updateAnimation() {
        animationTick++;
        if (animationTick >= animationSpeed) {
            animationTick = 0;
            currentSpriteIndex = (currentSpriteIndex + 1) % sprites.length;
            currentSprite = sprites[currentSpriteIndex];
        }
    }

    private void decideNextAction() {
        if (isMoving) {
            movementTimer = random.nextInt(100) + 50;
            direction = random.nextBoolean() ? 1 : -1;
        } else {
            idleTimer = random.nextInt(60) + 30;
        }
    }

    public void update() {
        if (isMoving) {
            // Mișcare
            x += moveSpeed * direction;

            updateAnimation();

            movementTimer--;
            if (movementTimer <= 0) {
                isMoving = false;
                decideNextAction();
            }
        } else {
            // Idle
            idleTimer--;
            if (idleTimer <= 0) {
                isMoving = true;
                decideNextAction();
            }
        }

        if (x < 0) {
            x = 0;
            direction = 1;
            x = 2000;
            direction = -1;
        }
    }

    public void draw(Graphics2D g2, int offsetX, double parallaxFactor) {
        int screenX = (int)(x - offsetX * parallaxFactor);

        if (screenX + width > 0 && screenX < g2.getClipBounds().width) {
            if (direction < 0) {
                g2.drawImage(currentSprite, screenX + width, (int)y, -width, height, null);
            } else {
                g2.drawImage(currentSprite, screenX, (int)y, width, height, null);
            }
        }
    }

    // Getteri și setteri
    public float getX() {
        return x;
    }

    public void setX() {
        this.x = x;
    }

    public float getY() {
        return y;
    }

    public void setY() {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}