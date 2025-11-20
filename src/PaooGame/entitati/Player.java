package PaooGame.entitati;

import PaooGame.Levels.*;
import PaooGame.main.GamePanel;
import PaooGame.main.KeyHandler;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

public class Player extends Entity {

    //-------------------Score ul jucatorului---------------------------
    public int score = 600;
    private long decrementTime= 0;
    private final int DECREMENT_INTERVAL = 1000;
    private final int DECREMENT_AMOUNT = 1;
    public boolean[][] visitedTiles;
    public int lastTileX=-1;
    public int lastTileY=-1;

    private boolean attacking = false;
    private int attackDuration = 30;
    private int attackCounter = 0;
    private int attackCooldown = 60;
    private int attackCooldownCounter = 0;
    private int attackDamage = 20;
    private int attackRange = 50;
    private Rectangle attackArea;

    private boolean usingStoneAbility = false;
    private int stoneAbilityDuration = 240;
    private int stoneAbilityCounter = 0;
    private int stoneAbilityCooldown = 600;
    private int stoneAbilityCooldownCounter = 0;
    private int stoneAbilityRange = 300;
    private double stoneAbilityAngle = Math.PI / 3;
    private boolean stoneAbilityActive = false;

    public int hitboxOffsetX = 78;
    public int hitboxWidth = 48;

//-------------------HP si ChargeBar---------------------------------

    public float maxHealth=3.0f;
    public float currentHealth;
    public int damage=1;

    public BufferedImage fullHearth;
    public BufferedImage halfHearth;
    public BufferedImage emptyHearth;
    //--------------------Sprite si Movement-----------------------------
    BufferedImage sprite;
    public final int height = 128;
    GamePanel gp;
    KeyHandler keyH;

    BufferedImage[] idleFrames;
    BufferedImage[] runFrames;
    BufferedImage[] jumpFrames;
    BufferedImage[] attackFrames;
    BufferedImage[] abilityFrames;

    int frameCounter = 0;
    int frameIndex = 0;

    public int screenX, screenY;

    public Player(GamePanel gp, KeyHandler keyH) {
        super(gp);

        visitedTiles = new boolean[gp.maxWorldCol][gp.maxWorldRow];
        this.gp = gp;
        this.keyH = keyH;

        setDefaultValues();
        getPlayerImage();

        loadHeartImages();
    }

    public void setDefaultValues() {
        x = 0;
        y = gp.levelManager.getCurrentLevel().getGroundY()+885;
        speed = 5;
        direction = "right";
        onGround = true;
        velocityY=0;
        currentHealth = maxHealth;
    }

    public void getPlayerImage() {
        idleFrames = new BufferedImage[]{
                loadImage("/textures/adonis/adonis_idle1.png"),
                loadImage("/textures/adonis/adonis_idle2.png"),
                loadImage("/textures/adonis/adonis_idle3.png"),
                loadImage("/textures/adonis/adonis_idle4.png"),
                loadImage("/textures/adonis/adonis_idle5.png"),
                loadImage("/textures/adonis/adonis_idle6.png")
        };
        runFrames = new BufferedImage[]{
                loadImage("/textures/adonis/adonis_walk1.png"),
                loadImage("/textures/adonis/adonis_walk2.png"),
                loadImage("/textures/adonis/adonis_walk3.png"),
                loadImage("/textures/adonis/adonis_walk4.png"),
                loadImage("/textures/adonis/adonis_walk5.png"),
                loadImage("/textures/adonis/adonis_walk6.png")
        };
        jumpFrames = new BufferedImage[]{
                loadImage("/textures/adonis/adonis_jump1.png"),
                loadImage("/textures/adonis/adonis_jump2.png"),
                loadImage("/textures/adonis/adonis_jump3.png"),
                loadImage("/textures/adonis/adonis_jump4.png"),
                loadImage("/textures/adonis/adonis_jump5.png")
        };
        attackFrames = new BufferedImage[]{
                loadImage("/textures/adonis/adonis_attack1.png"),
                loadImage("/textures/adonis/adonis_attack2.png"),
                loadImage("/textures/adonis/adonis_attack3.png"),
                loadImage("/textures/adonis/adonis_attack4.png"),
                loadImage("/textures/adonis/adonis_attack5.png")
        };
        abilityFrames = new BufferedImage[]{
                loadImage("/textures/adonis/adonis_ability1.png"),
                loadImage("/textures/adonis/adonis_ability2.png"),
                loadImage("/textures/adonis/adonis_ability3.png")
        };

        attackArea = new Rectangle(0, 0, attackRange, 96);
    }

    public boolean attack() {
        if (!attacking && attackCooldownCounter <= 0) {
            attacking = true;
            attackCounter = 0;
            System.out.println("Attack started!");
            return true;
        } else {
            if (attackCooldownCounter > 0) {
                System.out.println("Attack on cooldown: " + attackCooldownCounter + " frames remaining");
            }
            return false;
        }
    }

    public void useStoneAbility() {
        if (!usingStoneAbility && !stoneAbilityActive && stoneAbilityCooldownCounter <= 0) {
            usingStoneAbility = true;
            stoneAbilityCounter = 0;
            stoneAbilityActive = true;
            applyStoneEffect();

            // Set the cooldown when the ability is used
            stoneAbilityCooldownCounter = stoneAbilityCooldown;

            System.out.println("Stone ability activated!");
        } else {
            if (stoneAbilityCooldownCounter > 0) {
                System.out.println("Stone ability on cooldown: " + stoneAbilityCooldownCounter + " frames remaining");
            }
        }
    }

    private void applyStoneEffect() {
        Level currentLevel = gp.levelManager.getCurrentLevel();
        if (currentLevel == null) return;

        EnemyManager enemyManager = null;

        // Get the appropriate enemy manager based on level type
        if (currentLevel instanceof Arena1) {
            enemyManager = ((Arena1) currentLevel).getEnemyManager();
        } else if (currentLevel instanceof Beach) {
            enemyManager = ((Beach) currentLevel).getEnemyManager();
        } else if (currentLevel instanceof Ocean) {
            enemyManager = ((Ocean) currentLevel).getEnemyManager();
        } else if (currentLevel instanceof Forest) {
            enemyManager = ((Forest) currentLevel).getEnemyManager();
        }

        if (enemyManager == null) return;

        int playerCenterX = x + hitboxOffsetX + hitboxWidth / 2;
        int playerCenterY = y + height / 2;
        double baseAngle = direction.equals("right") ? 0 : Math.PI;

        for (Enemy enemy : enemyManager.getEnemies()) {
            if (enemy != null && enemy.isAlive() && !enemy.isStoned()) {
                int enemyCenterX = enemy.x + enemy.solidArea.width / 2;
                int enemyCenterY = enemy.y + enemy.solidArea.height / 2;

                double distance = Math.sqrt(
                        Math.pow(enemyCenterX - playerCenterX, 2) +
                                Math.pow(enemyCenterY - playerCenterY, 2)
                );

                if (distance <= stoneAbilityRange && distance > 0) {
                    double angleToEnemy = Math.atan2(
                            enemyCenterY - playerCenterY,
                            enemyCenterX - playerCenterX
                    );

                    double angleDiff = Math.abs(angleToEnemy - baseAngle);
                    if (angleDiff > Math.PI) {
                        angleDiff = 2 * Math.PI - angleDiff;
                    }

                    if (angleDiff <= stoneAbilityAngle / 2) {
                        // Convert 5 seconds to frames (assuming 60 FPS)
                        int stoneDurationFrames = 10 * 60;
                        enemy.setStoned(true);
                        enemy.setStoneDuration(stoneDurationFrames);
                        System.out.println(enemy.getClass().getSimpleName() + " has been petrified!");
                    }
                }
            }
        }
    }

    public void update() {
        boolean isOceanLevel = gp.levelManager.getCurrentLevelIndex() == 5;

        if (attackCooldownCounter > 0) {
            attackCooldownCounter--;
            if (attackCooldownCounter % 10 == 0) {
                System.out.println("Attack cooldown: " + attackCooldownCounter);
            }
        }

        if (keyH.attackPressed) {
            attack();
        }


        if (attacking) {
            attackCounter++;

            if (direction.equals("right")) {
                attackArea.x = x + 192;
                attackArea.y = y + 192/2 - attackArea.height/2;
            } else if (direction.equals("left")) {
                attackArea.x = x - attackRange;
                attackArea.y = y + 192/2 - attackArea.height/2;
            }

            checkAttackCollision();

            if (attackCounter >= attackDuration) {
                attacking = false;
                attackCounter = 0;
                attackCooldownCounter = attackCooldown; // Start cooldown when attack ends
                System.out.println("Attack ended, starting cooldown"); // Debug print
            }
        }

        if (attackCooldownCounter > 0) {
            attackCooldownCounter--;
        }

        if (stoneAbilityCooldownCounter > 0) {
            stoneAbilityCooldownCounter--;
        }

        if (attacking) {
            attackCounter++;

            if (direction.equals("right")) {
                attackArea.x = x + 192;
                attackArea.y = y + 192/2 - attackArea.height/2;
            } else if (direction.equals("left")) {
                attackArea.x = x - attackRange;
                attackArea.y = y + 192/2 - attackArea.height/2;
            }

            checkAttackCollision();

            if (attackCounter >= attackDuration) {
                attacking = false;
                attackCooldownCounter = attackCooldown;
            }
        }

        if (stoneAbilityCooldownCounter > 0) {
            stoneAbilityCooldownCounter--;
        }

        if (usingStoneAbility) {
            stoneAbilityCounter++;
            if (stoneAbilityCounter >= 60) {  // Duration of the casting animation
                usingStoneAbility = false;
            }
        }

        if (stoneAbilityActive) {
            stoneAbilityCounter++;
            if (stoneAbilityCounter >= stoneAbilityDuration) {
                stoneAbilityActive = false;
                stoneAbilityCounter = 0;
            }
        }

        if (keyH.stoneAbilityPressed) {
            useStoneAbility();
        }

        if (isOceanLevel) {
            updateOceanMovement();
        } else {
            updateNormalMovement();
        }

        frameCounter++;
        if (frameCounter > 10) {
            frameCounter = 0;
            frameIndex = (frameIndex + 1) % idleFrames.length;
        }

        updateScoreOnExploration();
        updateScoreDecrementat();
    }

    private void removeStoneEffect() {
        for (Entity entity : gp.npc) {
            if (entity != null && entity.isAlive()) {
                entity.setStoned(false);
            }
        }
    }

    private void checkAttackCollision() {
        Rectangle worldAttackArea = new Rectangle(attackArea.x, attackArea.y, attackArea.width, attackArea.height);
        if (gp.levelManager.getCurrentLevel() instanceof Arena1) {
            Arena1 currentLevel = (Arena1) gp.levelManager.getCurrentLevel();
            EnemyManager enemyManager = currentLevel.getEnemyManager();

            for (Enemy enemy : enemyManager.getEnemies()) {
                if (enemy != null && enemy.isAlive()) {
                    Rectangle enemyHitbox = new Rectangle(
                            enemy.x + enemy.solidArea.x,
                            enemy.y + enemy.solidArea.y,
                            enemy.solidArea.width,
                            enemy.solidArea.height
                    );

                    if (worldAttackArea.intersects(enemyHitbox)) {
                        if (enemy instanceof Minotaur) {
                            ((Minotaur) enemy).takeDamage(attackDamage);
                            System.out.println("Player hit Minotaur! Minotaur HP: " + ((Minotaur) enemy).health);
                        } else {
                            enemy.takeDamage(attackDamage);
                        }

                        // Knockback

                        if (direction.equals("right")) {
                            enemy.x += 10;
                        } else if (direction.equals("left")) {
                            enemy.x -= 10;
                        }
                    }
                }
            }
        }
        if (gp.levelManager.getCurrentLevel() instanceof Beach) {
            Beach currentLevel = (Beach) gp.levelManager.getCurrentLevel();
            EnemyManager enemyManager = currentLevel.getEnemyManager();

            for (Enemy enemy : enemyManager.getEnemies()) {
                if (enemy != null && enemy.isAlive()) {
                    Rectangle enemyHitbox = new Rectangle(
                            enemy.x + enemy.solidArea.x,
                            enemy.y + enemy.solidArea.y,
                            enemy.solidArea.width,
                            enemy.solidArea.height
                    );

                    if (worldAttackArea.intersects(enemyHitbox)) {
                        if (enemy instanceof Spartan) {
                            ((Spartan) enemy).takeDamage(attackDamage);
                        } else {
                            enemy.takeDamage(attackDamage);
                        }

                        // Knockback
                        if (direction.equals("right")) {
                            enemy.x += 10;
                        } else if (direction.equals("left")) {
                            enemy.x -= 10;
                        }
                    }
                }
            }
        }
        if (gp.levelManager.getCurrentLevel() instanceof Ocean) {
            Ocean currentLevel = (Ocean) gp.levelManager.getCurrentLevel();
            EnemyManager enemyManager = currentLevel.getEnemyManager();

            for (Enemy enemy : enemyManager.getEnemies()) {
                if (enemy != null && enemy.isAlive()) {
                    Rectangle enemyHitbox = new Rectangle(
                            enemy.x + enemy.solidArea.x,
                            enemy.y + enemy.solidArea.y,
                            enemy.solidArea.width,
                            enemy.solidArea.height
                    );

                    if (worldAttackArea.intersects(enemyHitbox)) {
                        if (enemy instanceof Neptun) {
                            ((Neptun) enemy).takeDamage(attackDamage);
                        } else {
                            enemy.takeDamage(attackDamage);
                        }

                        // Knockback
                        if (direction.equals("right")) {
                            enemy.x += 10;
                        } else if (direction.equals("left")) {
                            enemy.x -= 10;
                        }
                    }
                }
            }
        }
        if (gp.levelManager.getCurrentLevel() instanceof Forest) {
            Forest currentLevel = (Forest) gp.levelManager.getCurrentLevel();
            EnemyManager enemyManager = currentLevel.getEnemyManager();

            for (Enemy enemy : enemyManager.getEnemies()) {
                if (enemy != null && enemy.isAlive()) {
                    Rectangle enemyHitbox = new Rectangle(
                            enemy.x + enemy.solidArea.x,
                            enemy.y + enemy.solidArea.y,
                            enemy.solidArea.width,
                            enemy.solidArea.height
                    );

                    if (worldAttackArea.intersects(enemyHitbox)) {
                        if (enemy instanceof Werewolf) {
                            ((Werewolf) enemy).takeDamage(attackDamage);
                        } else {
                            enemy.takeDamage(attackDamage);
                        }
                        if (direction.equals("right")) {
                            enemy.x += 10;
                        } else if (direction.equals("left")) {
                            enemy.x -= 10;
                        }
                    }
                }
            }
        }
        if (gp.levelManager.getCurrentLevel() instanceof Ocean) {
            Ocean currentLevel = (Ocean) gp.levelManager.getCurrentLevel();
            EnemyManager enemyManager = currentLevel.getEnemyManager();

            for (Enemy enemy : enemyManager.getEnemies()) {
                if (enemy != null && enemy.isAlive()) {
                    Rectangle enemyHitbox = new Rectangle(
                            enemy.x + enemy.solidArea.x,
                            enemy.y + enemy.solidArea.y,
                            enemy.solidArea.width,
                            enemy.solidArea.height
                    );

                    if (worldAttackArea.intersects(enemyHitbox)) {
                        if (enemy instanceof Siren) {
                            ((Siren) enemy).takeDamage(attackDamage);
                        } else {
                            enemy.takeDamage(attackDamage);
                        }
                        if (direction.equals("right")) {
                            enemy.x += 10;
                        } else if (direction.equals("left")) {
                            enemy.x -= 10;
                        }
                    }
                }
            }
        }
    }

    private void updateNormalMovement() {
        if (keyH.rightPressed) {
            direction = "right";
            x += speed;
        }
        if (keyH.leftPressed) {
            direction = "left";
            x -= speed;
        }
        if (keyH.upPressed && onGround) {
            direction = "up";
            velocityY = jumpStrength;
            onGround = false;
        }

        if (!onGround) {
            velocityY += gravity;
            y += velocityY;
        }

        if (y >= gp.levelManager.getCurrentLevel().getGroundY()) {
            y = gp.levelManager.getCurrentLevel().getGroundY();
            velocityY = 0;
            onGround = true;
        }
    }

    private void updateOceanMovement() {

        float waterSpeed = speed *0.5f;

        if (keyH.rightPressed) {
            direction = "right";
            x += waterSpeed;
//            gp.playSound(1);
        }
        if (keyH.leftPressed) {
            direction = "left";
            x -= waterSpeed;
//            gp.playSound(1);
        }

        if (keyH.upPressed) {
            velocityY = jumpStrength * 0.3f;
            onGround = false;
//            gp.playSound(1);
        }

        velocityY += gravity * 0.3f;
        y += velocityY;

        if (y >= gp.levelManager.getCurrentLevel().getGroundY()) {
            y = gp.levelManager.getCurrentLevel().getGroundY();
            velocityY = 0;
            onGround = true;
        }
    }

    public void draw(Graphics2D g) {
        BufferedImage frameToDraw;

        if (usingStoneAbility) {
            int abilityIndex = Math.min(stoneAbilityCounter / 12, abilityFrames.length - 1);
            frameToDraw = abilityFrames[abilityIndex];
        } else if (attacking && attackFrames.length > 0) {
            int attackIndex = Math.min(attackCounter / (attackDuration / attackFrames.length), attackFrames.length - 1);
            frameToDraw = attackFrames[attackIndex];
        } else if (keyH.upPressed) {
            frameToDraw = jumpFrames[frameIndex % jumpFrames.length];
        } else if (keyH.rightPressed || keyH.leftPressed) {
            frameToDraw = runFrames[frameIndex % runFrames.length];
        } else {
            frameToDraw = idleFrames[frameIndex % idleFrames.length];
        }

        int width = 192;
        int height = 192;
        int screenX = gp.screenWidth / 2 - width / 2;
        int screenY = y;

        int hitboxCenterX = x + hitboxOffsetX + hitboxWidth / 2;
        int drawX = hitboxCenterX - width / 2;
        int drawY = y;


        if (direction.equals("left")) {
            g.drawImage(frameToDraw, screenX + width, screenY, -width, height, null);
        } else {
            g.drawImage(frameToDraw, screenX, screenY, width, height, null);
        }

        g.setColor(Color.CYAN);
        int hitboxScreenX = screenX + hitboxOffsetX;
        g.drawRect(hitboxScreenX, screenY, hitboxWidth, height);

        g.setColor(Color.RED);
        int attackDrawX = (direction.equals("right")) ? screenX + width : screenX - attackRange;
        g.drawRect(attackDrawX, screenY + height / 2 - attackArea.height / 2, attackArea.width, attackArea.height);


        if (usingStoneAbility) {
            drawStoneAbilityCone(g, screenX, screenY);
        }
        drawHealth(g);
    }

    public void drawStationary(Graphics2D g) {
        BufferedImage frameToDraw;
        if (usingStoneAbility) {
            int abilityIndex = Math.min(stoneAbilityCounter / 12, abilityFrames.length - 1);
            frameToDraw = abilityFrames[abilityIndex];
        } else if (attacking && attackFrames.length > 0) { // Check if attackFrames is not empty
            int attackIndex = Math.min(attackCounter / (attackDuration / attackFrames.length), attackFrames.length - 1);
            frameToDraw = attackFrames[attackIndex];
        } else if (keyH.upPressed) {
            frameToDraw = jumpFrames[frameIndex % jumpFrames.length];
        } else if (keyH.rightPressed || keyH.leftPressed) {
            frameToDraw = runFrames[frameIndex % runFrames.length];
        } else {
            frameToDraw = idleFrames[frameIndex % idleFrames.length];
        }

        int width = 192;
        int height = 192;

        int hitboxCenterX = x + hitboxOffsetX + hitboxWidth / 2;
        int drawX = hitboxCenterX - width / 2;
        int drawY = y;

        if (direction.equals("left")) {
            g.drawImage(frameToDraw, drawX + width, drawY, -width, height, null);
        } else {
            g.drawImage(frameToDraw, drawX, drawY, width, height, null);
        }

        g.setColor(Color.CYAN);
        g.drawRect(x + hitboxOffsetX, y, hitboxWidth, height);


        if (usingStoneAbility) {
            drawStoneAbilityCone(g, drawX, drawY);

        }
        drawHealth(g);
    }

    private void drawStoneAbilityCone(Graphics2D g, int playerDrawX, int playerDrawY) {
        g.setColor(new Color(57, 255, 20, 70));  // Green transparent color

        // Calculate center point based on passed coordinates
        int playerCenterX = playerDrawX + 96;  // Half of 192 (sprite width)
        int playerCenterY = playerDrawY + 96;  // Half of 192 (sprite height)

        double baseAngle;
        if (direction.equals("right")) {
            baseAngle = 0;
        } else {
            baseAngle = Math.PI;
        }

        double startAngle = baseAngle - stoneAbilityAngle / 2;
        double endAngle = baseAngle + stoneAbilityAngle / 2;

        int[] xPoints = new int[32];
        int[] yPoints = new int[32];

        // Set the origin point of the cone
        xPoints[0] = playerCenterX;
        yPoints[0] = playerCenterY;

        // Calculate the points around the arc
        for (int i = 1; i < 31; i++) {
            double angle = startAngle + (endAngle - startAngle) * (i - 1) / 29.0;
            xPoints[i] = (int) (playerCenterX + Math.cos(angle) * stoneAbilityRange);
            yPoints[i] = (int) (playerCenterY + Math.sin(angle) * stoneAbilityRange);
        }

        // Close the polygon
        xPoints[31] = playerCenterX;
        yPoints[31] = playerCenterY;

        // Draw the cone
        g.fillPolygon(xPoints, yPoints, 32);
        g.setColor(new Color(57, 255, 20, 150));
        g.drawPolygon(xPoints, yPoints, 32);
    }

    private void updateScoreOnExploration() {
        int currentTileX = x / gp.tileSize;
        int currentTileY = y / gp.tileSize;

        if (currentTileX >= 0 && currentTileY >= 0 &&
                currentTileX < gp.maxWorldCol && currentTileY < gp.maxWorldRow) {

            if (currentTileX != lastTileX || currentTileY != lastTileY) {

                if (!visitedTiles[currentTileX][currentTileY]) {
                    visitedTiles[currentTileX][currentTileY] = true;
                    score += 10;
                }
                lastTileX = currentTileX;
                lastTileY = currentTileY;
            }
        }
    }

    private void updateScoreDecrementat() {
        long currentTime = System.currentTimeMillis();

        if(currentTime-decrementTime >DECREMENT_INTERVAL) {
            if(score>0) {
                score=Math.max(0, score-DECREMENT_AMOUNT);
            }
            decrementTime = currentTime;
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, getWidth(), getHeight());
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return 128;
    }

    public int getHeight() {
        return 128;
    }

    public int getRightBound() {
        return x + getWidth();
    }

    public int getBottomBound() {
        return y + getHeight();
    }

    public boolean isOnGround() {
        return onGround;
    }

    public float getVelocityY() {
        return velocityY;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public void resetVerticalMovement() {
        this.velocityY = 0;
    }

    //--------------------------Hp + Chargebar-------------------------------------------------
    public void loadHeartImages() {
        try {
            fullHearth=ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/Assets/Hp/heart_full_16x16.png")));
            halfHearth=ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/Assets/Hp/heart_half_16x16.png")));
            emptyHearth=ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/Assets/Hp/heart_empty_16x16.png")));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void drawHealth(Graphics2D g) {
        int heartSize = 32;
        int startX = 10;
        int startY = 10;
        int spacing = 5;

        for (int i = 0; i < maxHealth; i++) {
            int xPos = startX + i * (heartSize + spacing);

            if (currentHealth >= i + 1) {
                g.drawImage(fullHearth, xPos, startY, heartSize, heartSize, null);
            } else if (currentHealth >= i + 0.5f) {
                g.drawImage(halfHearth, xPos, startY, heartSize, heartSize, null);
            } else {
                g.drawImage(emptyHearth, xPos, startY, heartSize, heartSize, null);
            }
        }
    }

    public void takeDamage(float damage) {
        currentHealth -= damage;

        if (currentHealth <= 0) {
            currentHealth = 0;
            die();
        }
    }

    public void die() {
        if(currentHealth <= 0) {
            currentHealth = 0;
            gp.gameState=4;
        }
    }

    public int getScore() {
        return score;
    }

    public float getHp()
    {
        return currentHealth;
    }

    public void setHp(float hp) {
        currentHealth = hp;
    }

    public void setScore(int score) {
        this.score = score;
    }
    public int getHitboxCenterX() {
        return x + hitboxOffsetX + hitboxWidth / 2;
    }
    public Rectangle getHitbox() {
        return new Rectangle(x + hitboxOffsetX, y, hitboxWidth, height);
    }
}
