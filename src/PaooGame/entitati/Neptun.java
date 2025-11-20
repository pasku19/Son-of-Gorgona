package PaooGame.entitati;

import PaooGame.main.GamePanel;
import java.awt.*;
import java.awt.image.BufferedImage;

public class Neptun extends Enemy {
    private int width, height;

    public Player Adonis;

    private BufferedImage[] idleSprites;
    private BufferedImage[] walkingSprites;
    private BufferedImage[] attackSprites;
    private BufferedImage[] deathSprites;
    private BufferedImage[] hitSprites;
    private BufferedImage[] abilitySprites;

    enum State {
        IDLE, WALKING, ATTACKING, DYING, HIT, CHASING, ABILITY
    }

    public State currentState = State.IDLE;
    private final int INVINCIBILITY_DURATION = 30;

    private int maxHealth = 500;

    private int animationTick = 0;
    private int animationSpeed = 8;
    private int currentFrame = 0;

    private final int IDLE_FRAMES = 1;
    private final int WALKING_FRAMES = 4;
    private final int ATTACK_FRAMES = 5;
    private final int DEATH_FRAMES = 3;
    private final int HIT_FRAMES = 4;
    private final int ABILITY_FRAMES = 7;

    private boolean isAttacking = false;
    private int attackCooldown = 0;
    private final int MAX_ATTACK_COOLDOWN = 60;
    private int attackRange = 30;
    public boolean attackHit = false;
    private boolean attackConnected = false;
    private int attackFrameDamage = 3;
    private static final float ATTACK_HITBOX_WIDTH_FACTOR = 0.8f;
    private static final float ATTACK_HITBOX_HEIGHT_FACTOR = 0.6f;

    private int detectionRange = 200;
    private Player currentTarget = null;
    private boolean hasTarget = false;
    private int idleTimer = 0;
    private int maxIdleTime = 120;
    private int chaseSpeed;

    private int hitboxOffsetX = 40;
    private int hitboxWidth = 58;

    public Neptun(GamePanel gp, int x, int y, int width, int height, int speed, int moveRange) {
        super(null, x, y, width, height, speed, moveRange);
        this.width = width;
        this.height = height;
        this.health = 200;
        this.maxHealth = 200;
        this.damage = 0.5f;
        this.chaseSpeed = speed + 1;
        super.maxLife = this.maxHealth;
        super.life = this.health;
    }

    public void setSprites(BufferedImage[] idleSprites, BufferedImage[] walkingSprites,
                           BufferedImage[] attackSprites, BufferedImage[] deathSprites,
                           BufferedImage[] hitSprites, BufferedImage[] abilitySprites) {
        this.idleSprites = idleSprites;
        this.walkingSprites = walkingSprites;
        this.attackSprites = attackSprites;
        this.deathSprites = deathSprites;
        this.hitSprites = hitSprites;
        this.abilitySprites = abilitySprites;
    }

    @Override
    public void update() {
        if (health <= 0 && !isDead) {
            die();
            return;
        }

        if (stoned) {
            super.update();
            velocityX = 0;
            x += velocityX;
            return;
        }

        if (currentState == State.DYING && currentFrame >= DEATH_FRAMES - 1) {
            isDead = true;
            System.out.println(this.getClass().getSimpleName() + " death animation complete, isDead set to true");
            return;
        }
        if (isDead) return;

        updateAnimation();

        System.out.println("STATE: " + currentState + " | HasTarget: " + hasTarget + " | Frame: " + currentFrame);

        if (invincible) {
            invincibleCounter++;
            if (invincibleCounter > INVINCIBILITY_DURATION) {
                invincible = false;
                invincibleCounter = 0;
            }
        }

        if (attackCooldown > 0) {
            attackCooldown--;
        }
        if (isAttacking && currentTarget != null) {
            Rectangle playerBounds = currentTarget.getHitbox();
            if (isAttackConnecting(playerBounds)) {
                currentTarget.takeDamage(0.5f);
            }
        }

        if (isAttacking && currentFrame >= ATTACK_FRAMES - 1) {
            isAttacking = false;
            attackConnected = false;
            if (hasTarget) {
                currentState = State.CHASING;
            }
        }

        updateWithPlayer(Adonis);

        if (!hasTarget && !isAttacking) {
            patrolBehavior();
        }
    }

    public void updateWithPlayer(Player player) {
        if (player == null || isDead) return;
        if (stoned) return;

        double distanceToPlayer = calculateDistanceToPlayer(player);

        if (distanceToPlayer <= detectionRange) {
            if (!hasTarget) {
                currentTarget = player;
                hasTarget = true;
                currentState = State.CHASING;
            }
        } else if (distanceToPlayer > detectionRange + 50 && hasTarget) {
            currentTarget = null;
            hasTarget = false;
            currentState = State.IDLE;
        }

        if (hasTarget && currentTarget != null) {
            handleChasing();
        }
    }

    private double calculateDistanceToPlayer(Player player) {
        int enemyCenterX = this.getHitboxCenterX();
        int playerCenterX = player.getHitboxCenterX();
        return Math.abs(enemyCenterX - playerCenterX);
    }

    private void handleChasing() {
        int playerCenterX = currentTarget.getHitboxCenterX();
        int enemyCenterX = this.getHitboxCenterX();
        int deltaX = playerCenterX - enemyCenterX;

        direction = (deltaX > 0) ? "right" : "left";

        if (Math.abs(deltaX) > attackRange) {
            if (deltaX > 0) {
                x += chaseSpeed;
            } else if (deltaX < 0) {
                x -= chaseSpeed;
            }
            velocityX = (deltaX > 0) ? chaseSpeed : -chaseSpeed;
        } else {
            velocityX = 0;
            if (canAttack()) {
                attack();
            }
        }
    }


    private void patrolBehavior() {
        idleTimer++;

        if (stoned) return;


        if (currentState == State.IDLE && idleTimer >= maxIdleTime) {
            if (Math.random() < 0.3) {
                idleTimer = 0;
            } else {
                currentState = State.WALKING;
                idleTimer = 0;
            }
        }

        if (currentState == State.WALKING) {
            velocityX = 0;

            if (movingRight) {
                velocityX = speed;
                direction = "right";
                if (x > startX + moveRange) {
                    movingRight = false;
                    if (Math.random() < 0.4) {
                        currentState = State.IDLE;
                        idleTimer = 0;
                    }
                }
            } else {
                velocityX = -speed;
                direction = "left";
                if (x < startX) {
                    movingRight = true;
                    if (Math.random() < 0.4) {
                        currentState = State.IDLE;
                        idleTimer = 0;
                    }
                }
            }

            x += velocityX;

            if (Math.random() < 0.005) {
                currentState = State.IDLE;
                idleTimer = 0;
            }
        }

        if (Math.abs(velocityX) > 0) {
            currentState = State.WALKING;
        } else if (currentState == State.WALKING) {
            currentState = State.IDLE;
        }
    }



    private void updateAnimation() {
        animationTick++;
        if (animationTick >= animationSpeed) {
            animationTick = 0;
            currentFrame++;

            switch (currentState) {
                case IDLE:
                    if (currentFrame >= IDLE_FRAMES) currentFrame = 0;
                    break;
                case WALKING:
                    if (currentFrame >= WALKING_FRAMES) currentFrame = 0;
                    break;
                case CHASING:
                    if (currentFrame >= WALKING_FRAMES) currentFrame = 0;
                    break;
                case ATTACKING:
                    if (currentFrame >= ATTACK_FRAMES) {
                        currentFrame = 0;
                        isAttacking = false;
                        currentState = hasTarget ? State.CHASING : State.IDLE;
                    }
                    break;
                case DYING:
                    if (currentFrame >= DEATH_FRAMES) {
                        currentFrame = DEATH_FRAMES - 1;
                        isDead = true;
                    }
                    break;
                case ABILITY:
                    if (currentFrame >= ABILITY_FRAMES) {
                        currentFrame = 0;
                        currentState = State.IDLE;
                    }
                    break;

                case HIT:
                    if (currentFrame >= HIT_FRAMES) {
                        currentFrame = 0;
                        currentState = State.IDLE;
                    }
                    break;
            }
        }
    }

    @Override
    public void draw(Graphics2D g2, int offsetX) {
        int screenX = getHitboxCenterX() - hitboxWidth / 2 - offsetX;
        g2.setColor(Color.RED);
        if (direction.equals("left")) {
            g2.drawLine(x + width - offsetX, y + height/2, x + width + 50 - offsetX, y + height/2);
        } else {
            g2.drawLine(x - offsetX, y + height/2, x - 50 - offsetX, y + height/2);
        }

        if (currentTarget != null) {
            g2.setColor(Color.YELLOW);
            g2.drawLine(x + width / 2 - offsetX, y + height / 2,
                    currentTarget.getX() + currentTarget.getWidth() / 2 - offsetX,
                    currentTarget.getY() + currentTarget.getHeight() / 2);
        }

        if (isAttacking) {
            g2.setColor(new Color(255, 0, 0, 100));
            Rectangle attackArea = new Rectangle(
                    direction.equals("right") ? screenX + width : screenX - this.attackRange,
                    y,
                    this.attackRange,
                    height
            );
            g2.fill(attackArea);
        }
        g2.setColor(new Color(0, 255, 0, 70));
        Rectangle attackRange = new Rectangle(
                direction.equals("right") ? x + width / 2 : x - this.attackRange + width / 2,
                y,
                this.attackRange,
                height
        );
        g2.fillRect(attackRange.x - offsetX, attackRange.y, attackRange.width, attackRange.height);

        if (isAttacking) {
            Rectangle attackBounds = getAttackBounds();
            g2.setColor(new Color(255, 255, 0, 70));
            g2.fillRect(attackBounds.x - offsetX, attackBounds.y, attackBounds.width, attackBounds.height);
        }

        BufferedImage currentSprite = getCurrentSprite();
        if (currentSprite != null) {
            if (direction.equals("right")) {
                g2.drawImage(currentSprite, screenX, y, width, height, null);
            } else {
                g2.drawImage(currentSprite, screenX + width, y, -width, height, null);
            }
        }
    }

    @Override
    public void drawAbsolute(Graphics2D g2) {
        g2.setColor(Color.MAGENTA);
        Rectangle minotaurHitbox = new Rectangle(x + hitboxOffsetX, y, hitboxWidth, height);
        g2.drawRect(minotaurHitbox.x, minotaurHitbox.y, minotaurHitbox.width, minotaurHitbox.height);

        if (currentTarget != null) {
            g2.setColor(Color.CYAN);
            Rectangle playerHitbox = currentTarget.getHitbox();
            g2.drawRect(playerHitbox.x, playerHitbox.y, playerHitbox.width, playerHitbox.height);

            int minotaurCenterX = x + hitboxOffsetX + hitboxWidth / 2;
            int minotaurCenterY = y + height / 2;
            int playerCenterX = playerHitbox.x + playerHitbox.width / 2;
            int playerCenterY = playerHitbox.y + playerHitbox.height / 2;
            g2.setColor(Color.YELLOW);
            g2.drawLine(minotaurCenterX, minotaurCenterY, playerCenterX, playerCenterY);
        }

        if (isAttacking) {
            int hitboxRight = x + hitboxOffsetX + hitboxWidth;
            int hitboxLeft = x + hitboxOffsetX;
            Rectangle attackArea;
            if (direction.equals("right")) {
                attackArea = new Rectangle(
                        hitboxRight,
                        y,
                        this.attackRange,
                        height
                );
            } else {
                attackArea = new Rectangle(
                        hitboxLeft - this.attackRange,
                        y,
                        this.attackRange,
                        height
                );
            }
            g2.setColor(new Color(255, 0, 0, 100));
            g2.fill(attackArea);
        }

        g2.setColor(new Color(0, 255, 0, 70));
        int attackRangeX;
        if (direction.equals("right")) {
            attackRangeX = x + hitboxOffsetX + hitboxWidth;
        } else {
            attackRangeX = x + hitboxOffsetX - this.attackRange;
        }
        Rectangle attackRangeVisual = new Rectangle(
                attackRangeX,
                y,
                this.attackRange,
                height
        );
        g2.fillRect(attackRangeVisual.x, attackRangeVisual.y, attackRangeVisual.width, attackRangeVisual.height);

        if (isAttacking) {
            Rectangle attackBounds = getAttackBounds();
            g2.setColor(new Color(255, 255, 0, 70));
            g2.fillRect(attackBounds.x, attackBounds.y, attackBounds.width, attackBounds.height);
        }

        BufferedImage currentSprite = getCurrentSprite();
        if (currentSprite != null) {
            int spriteCenterX = x + hitboxOffsetX + hitboxWidth / 2;
            int drawX = spriteCenterX - width / 2;
            if (direction.equals("right")) {
                g2.drawImage(currentSprite, drawX, y, width, height, null);
            } else {
                g2.drawImage(currentSprite, drawX + width, y, -width, height, null);
            }
        }

        drawDebug(g2);
    }

    private BufferedImage getCurrentSprite() {
        switch (currentState) {
            case IDLE:
                if (idleSprites != null && currentFrame < idleSprites.length) {
                    return idleSprites[currentFrame];
                }
                break;
            case WALKING:
                if (walkingSprites != null && currentFrame < walkingSprites.length) {
                    return walkingSprites[currentFrame];
                }
                break;
            case CHASING:
                if (walkingSprites != null && currentFrame < walkingSprites.length) {
                    return walkingSprites[currentFrame];
                }
            case ATTACKING:
                if (attackSprites != null && currentFrame < attackSprites.length) {
                    return attackSprites[currentFrame];
                }
                break;
            case DYING:
                if (deathSprites != null && currentFrame < deathSprites.length) {
                    return deathSprites[currentFrame];
                }
                break;
            case HIT:
                if (hitSprites != null && currentFrame < hitSprites.length) {
                    return hitSprites[currentFrame];
                }
                break;
        }
        return null;
    }

    @Override
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public void attack() {
        if (!isDead && !isAttacking && attackCooldown <= 0 && currentTarget != null)
        {
            int playerCenterX = currentTarget.getX() + currentTarget.getWidth() / 2;
            int minotaurCenterX = x + width / 2;
            direction = (playerCenterX > minotaurCenterX) ? "right" : "left";

            currentState = State.ATTACKING;
            currentFrame = 0;
            isAttacking = true;
            attackCooldown = MAX_ATTACK_COOLDOWN;
        }
    }
    public boolean canAttack() {
        if (currentTarget == null || isDead || isAttacking || attackCooldown > 0) {
            return false;
        }

        double distance = calculateDistanceToPlayer(currentTarget);
        int playerCenterX = currentTarget.getX() + currentTarget.getWidth() / 2;
        int minotaurCenterX = x + width / 2;

        boolean facingPlayer = (direction.equals("right") && playerCenterX > minotaurCenterX) ||
                (direction.equals("left") && playerCenterX < minotaurCenterX);

        return distance <= attackRange && facingPlayer;
    }

    public boolean isAttackConnecting(Rectangle playerBounds) {
        if (!isAttacking || attackConnected || currentFrame != attackFrameDamage) {
            return false;
        }

        Rectangle attackBounds = getAttackBounds();
        if (attackBounds.intersects(playerBounds)) {
            attackConnected = true;
            return true;
        }
        return false;
    }

    @Override
    public void takeDamage(float incomingDamage) {
        if (!isDead && !invincible) {  // Add invincibility check
            int previousHealth = health;
            health -= incomingDamage;
            life = health;  // Keep base class life in sync

            System.out.println(String.format(
                    "%s took %.1f damage! Health: %d -> %d (%.1f hits remaining)",
                    this.getClass().getSimpleName(),
                    incomingDamage,
                    previousHealth,
                    health,
                    Math.max(0, health / (float)incomingDamage)
            ));

            if (health <= 0) {
                health = 0;
                die();
            } else {
                currentState = State.HIT;
                currentFrame = 0;
                invincible = true;      // Set invincibility
                invincibleCounter = 0;  // Reset invincibility counter
            }
        }
    }

    @Override
    public void die() {
        if (!isDead) {
            super.die();
            currentState = State.DYING;
            currentFrame = 0;
        }
    }

    public boolean isAttacking() {
        return isAttacking;
    }

    public Rectangle getAttackBounds() {
        if (!isAttacking) {
            return new Rectangle();
        }

        float attackProgress = (float) currentFrame / ATTACK_FRAMES;
        float easedProgress = easeOutQuad(attackProgress);
        int currentRange = (int) (attackRange * easedProgress);
        int hitboxHeight = (int) (height * ATTACK_HITBOX_HEIGHT_FACTOR);

        int attackY = y + (height - hitboxHeight) / 2;

        if (direction.equals("right")) {
            int attackX = x + hitboxOffsetX + hitboxWidth;
            return new Rectangle(
                    attackX,
                    attackY,
                    currentRange,
                    hitboxHeight
            );
        } else {
            int attackX = x + hitboxOffsetX - currentRange;
            return new Rectangle(
                    attackX,
                    attackY,
                    currentRange,
                    hitboxHeight
            );
        }
    }

    private float easeOutQuad(float x) {
        return 1 - (1 - x) * (1 - x);
    }

    public int getCurrentFrame() {
        return currentFrame;
    }


    public void drawDebug(Graphics2D g2) {
        g2.setColor(new Color(255, 0, 0, 50));
        int centerX = x + width / 2;
        int centerY = y + height / 2;

        g2.drawOval(centerX - detectionRange, centerY - detectionRange,
                detectionRange * 2, detectionRange * 2);

        g2.setColor(new Color(0, 0, 255, 50));
        g2.drawRect(
                direction.equals("right") ? centerX : centerX - attackRange,
                y,
                attackRange,
                height
        );

        g2.setColor(Color.GREEN);
        g2.drawRect(x, y, width, height);

        g2.setColor(Color.WHITE);
        g2.drawString("State: " + currentState, x, y - 10);
        g2.drawString("Target: " + (hasTarget ? "SET" : "NULL"), x, y - 25);
        if (hasTarget && currentTarget != null) {
            g2.drawString("Distance: " + String.format("%.1f", calculateDistanceToPlayer(currentTarget)), x, y - 40);
        }
    }

    public void setPlayer(Player player) {
        this.Adonis = player;
    }
    private int getHitboxCenterX() {
        return x + hitboxOffsetX + hitboxWidth / 2;
    }
}