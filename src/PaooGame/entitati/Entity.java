package PaooGame.entitati;

import PaooGame.main.GamePanel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class Entity {
    public final GamePanel gp;
    public int x, y;
    public int speed;
    public float velocityY = 0;
    public boolean onGround = true;
    public final int gravity = 1;
    public final int jumpStrength = -18;
    int damage;

    public int maxLife;
    public int life;
    public boolean invincible = false;
    public int invincibleCounter = 0;
    public int invincibleTime = 30;

    private boolean stoned = false;
    private int stoneDuration = 0;
    private int originalSpeed;

    public Rectangle solidArea;
    public int solidAreaDefaultX, solidAreaDefaultY;

    public BufferedImage loadImage(String path) {
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) throw new IllegalArgumentException("Imagine lipsa: " + path);
            return ImageIO.read(is);
        } catch (IOException e) {
            throw new RuntimeException("Eroare la incarcare imagine: " + path, e);
        }
    }

    public String direction;

    public Entity(GamePanel gp) {
        this.gp = gp;

        this.direction = "right";

        this.maxLife = 100;
        this.life = maxLife;

        solidArea = new Rectangle(32, 32, 192, 192); // Pentru un personaj 192x192, zonă de coliziune mai mică
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
    }

    public void takeDamage() {
        if (!invincible) {
            life -= damage;

            if (life <= 0) {
                life = 0;
                die();
            }

            invincible = true;
        }
    }

    protected void die() {
    }

    public boolean isAlive() {
        return life > 0;
    }

    public void setStoned(boolean stoned) {
        if (stoned && !this.stoned) {
            this.stoned = true;
            this.originalSpeed = this.speed;
            this.speed = 0;
        }
        else if (!stoned && this.stoned) {
            this.stoned = false;
            this.speed = this.originalSpeed;
        }
    }

    public void setStoneDuration(int duration) {
        this.stoneDuration = duration;
    }

    public boolean isStoned() {
        return stoned;
    }
}
