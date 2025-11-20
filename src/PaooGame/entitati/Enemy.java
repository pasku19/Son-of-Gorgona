package PaooGame.entitati;

import PaooGame.main.GamePanel;
import java.awt.*;

public class Enemy extends Entity {
    private int width, height;
    private Color color;
    int moveRange;
    int startX;
    protected boolean movingRight = true;
    protected boolean isDead = false;
    protected float velocityX = 0;

    protected int health;
    protected float damage;
    protected String direction;

    protected boolean stoned = false;
    protected int stoneDuration = 0;

    public Enemy(GamePanel gp, int x, int y, int width, int height, int speed, int moveRange) {
        super(gp);
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.startX = x;
        this.speed = speed;
        this.moveRange = moveRange;
        this.color = Color.RED;
        this.direction = "right";
        this.health = 100;
        this.damage = 0.5f;
        this.life = this.health; // Sincronizeaza health cu life din Entity
        this.maxLife = this.health;
    }


    public void update() {
        updateStoneEffect();

        if (isDead) return;

        if (stoned) {
            if (stoneDuration > 0) {
                stoneDuration--;
                velocityX = 0;  // Force stop movement while stoned
                if (stoneDuration <= 0) {
                    stoned = false;
                    System.out.println(this.getClass().getSimpleName() + " is no longer petrified!");
                }
            }
            return;
        }

        // Only execute movement code if not stoned
        if (movingRight) {
            velocityX = speed;
            direction = "right";
            if (x > startX + moveRange) {
                movingRight = false;
            }
        } else {
            velocityX = -speed;
            direction = "left";
            if (x < startX) {
                movingRight = true;
            }
        }
        x += velocityX;

        if (!onGround) {
            velocityY += gravity;
            y += velocityY;
        }
        if (invincible) {
            invincibleCounter++;
            if (invincibleCounter > invincibleTime) {
                invincible = false;
                invincibleCounter = 0;
            }
        }
    }

   public void draw(Graphics2D g2, int offsetX) {
        if (isDead) return;

        int screenX = x - offsetX;

        if (invincible) {
            if (invincibleCounter % 10 < 5) {
                return; // Sare peste desenare pentru a crea un efect de clipire
            }
        }

        g2.setColor(color);
        g2.fillRect(screenX, y, width, height);

        g2.setColor(Color.WHITE);
        g2.drawRect(screenX, y, width, height);

        drawHealthBar(g2, screenX);
        drawStoneEffect(g2, offsetX);    }
    public void drawAbsolute(Graphics2D g2) {
        if (isDead) return;

        // Efect de clipire pentru invincibilitate
        if (invincible) {
            if (invincibleCounter % 10 < 5) {
                return; // Sare peste desenare pentru efectul de clipire
            }
        }

        g2.setColor(color);
        g2.fillRect(x, y, width, height);

        // Contur
        g2.setColor(Color.WHITE);
        g2.drawRect(x, y, width, height);

    }

    public boolean isStoned() {
        return stoned;
    }

    public void setStoned(boolean stoned) {
        this.stoned = stoned;
    }

    public void setStoneDuration(int duration) {
        this.stoneDuration = duration;
    }

    public void updateStoneEffect() {
        if (stoned && stoneDuration > 0) {
            stoneDuration--;
            if (stoneDuration <= 0) {
                stoned = false;
            }
        }
    }

    public void drawStoneEffect(Graphics2D g2, int offsetX) {
        if (stoned) {
            int screenX = x - offsetX;
            g2.setColor(new Color(128, 128, 128, 100));  // Grey transparent overlay
            g2.fillRect(screenX, y, width, height);

            // Optional: Add stone particle effects
            if (Math.random() < 0.1) {  // Occasional particles
                g2.setColor(new Color(169, 169, 169));
                int particleSize = 3;
                int particleX = screenX + (int)(Math.random() * width);
                int particleY = y + (int)(Math.random() * height);
                g2.fillRect(particleX, particleY, particleSize, particleSize);
            }
        }
    }

    public void drawHealthBar(Graphics2D g2, int screenX) {
        int barWidth = width;
        int barHeight = 10;
        int barX = screenX;
        int barY = y - 15;

        // Fundal bară
        g2.setColor(Color.BLACK);
        g2.fillRect(barX, barY, barWidth, barHeight);

        // Procent viață
        double healthPercent = (double) health / maxLife;
        int currentBarWidth = (int) (barWidth * healthPercent);

        // Culoare în funcție de sănătate
        if (healthPercent > 0.5) {
            g2.setColor(Color.GREEN);
        } else if (healthPercent > 0.25) {
            g2.setColor(Color.YELLOW);
        } else {
            g2.setColor(Color.RED);
        }

        g2.fillRect(barX, barY, currentBarWidth, barHeight);

        // Contur bară
        g2.setColor(Color.WHITE);
        g2.drawRect(barX, barY, barWidth, barHeight);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public void checkGroundCollision(int groundY) {
//        if (y + height >= groundY) {
//            y = groundY;
//            velocityY = 0;
//            onGround = true;
//        } else {
//            onGround = false;
//        }
    }

    public void takeDamage(float incomingDamage) {  // Add parameter
        if (!isDead && !invincible) {
            int previousHealth = health;
            health -= incomingDamage;  // Use incoming damage instead of self damage
            life = health;

            System.out.println(String.format(
                    "%s took %.1f damage! Health: %d -> %d",
                    this.getClass().getSimpleName(),
                    incomingDamage,
                    previousHealth,
                    health
            ));

            if (health <= 0) {
                die();
            }

            invincible = true;
        }
    }

    // Add overloaded method to maintain compatibility
    @Override
    public void takeDamage() {
        takeDamage(this.damage);  // Call the parameterized version with self damage
    }

    @Override
    protected void die() {
        isDead = true;
        life = 0;
        health = 0;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
        this.life = health;
    }

    public int getDamage() {
        return (int) damage;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public boolean isDead() {
        return isDead;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
