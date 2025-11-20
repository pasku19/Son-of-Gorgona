package PaooGame.Levels;

import PaooGame.entitati.*;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Objects;

public class Forest implements Level {

    private BufferedImage background;
    private ArrayList<Asset> assets;
    private int groundY;
    private BufferedImage sign;
    private EnemyManager enemyManager;
    private int currentPlayerOffsetX = 0;
    private Player player;

    public Forest() {
        this.assets = new ArrayList<>();
        loadLevel();
        this.groundY = 670;
        this.enemyManager = new EnemyManager();

        enemyManager.addWerewolf(1200, groundY, 192, 192, 1, 300);
        enemyManager.addWerewolf(3600, groundY, 192, 192, 1, 300);
        enemyManager.addWerewolf(5100, groundY, 192, 192, 1, 300);
        enemyManager.addWerewolf(7000, groundY, 192, 192, 1, 300);
        System.out.println("Werewolf adaugat in Forest!");System.out.println("Werewolf adaugat in Forest!");
    }

    @Override
    public void loadLevel() {
        try {
            System.out.println("Încărcare background...");
            background = ImageIO.read(getClass().getClassLoader().getResource("backgrounds/forest2.jpg"));

            if (background == null) {
                System.err.println("Eroare: background este null!");
            } else {
                System.out.println("Background încărcat. Dimensiuni: " + background.getWidth() + "x" + background.getHeight());
            }

            sign = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/Assets/Nivel2/sign.png")));
            assets.add(new Asset(sign, 5500, groundY-sign.getHeight() +735));

        } catch (Exception e) {
            e.printStackTrace();
            background = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = background.createGraphics();
            g2d.setColor(Color.BLUE);
            g2d.fillRect(0, 0, 800, 600);
            g2d.dispose();
        }
    }

    @Override
    public void draw(Graphics2D g2, int playerOffsetX) {
        drawBackground(g2, playerOffsetX);
        drawAssets(g2, playerOffsetX);
        enemyManager.draw(g2, playerOffsetX);
    }

    private void drawAssets(Graphics2D g2, int cameraOffset) {
        double parallaxFactor = 0.5;
        for (Asset asset : assets) {
            asset.draw(g2, cameraOffset, parallaxFactor);
        }
    }

    private void drawBackground(Graphics2D g2, int playerOffsetX) {
        if (background == null) {
            System.err.println("Background este null!");
            return;
        }

        int backgroundWidth = background.getWidth();
        if (backgroundWidth <= 0) {
            System.err.println("Dimensiunea background-ului este invalidă!");
            return;
        }

        System.out.println("playerOffsetX: " + playerOffsetX + ", backgroundWidth: " + backgroundWidth);
        int bgOffset = Math.floorMod((int)(playerOffsetX * 0.5), backgroundWidth);
        int firstBgX = -bgOffset;

        while (firstBgX > 0) {
            firstBgX -= backgroundWidth;
        }

        for (int x = firstBgX; x < g2.getClipBounds().width; x += backgroundWidth) {
            g2.drawImage(background, x, 0, backgroundWidth, g2.getClipBounds().height, null);
        }
    }

    @Override
    public void update() {
        enemyManager.update();
        enemyManager.checkGroundCollisions(groundY);
    }

    public void updateWithPlayer(Player player) {
        this.player = player;
        update();

        for (Enemy enemy : enemyManager.getEnemies()) {
            if (enemy instanceof Werewolf) {
                ((Werewolf)enemy).updateWithPlayer(player);
            }
        }
    }

    @Override
    public int getGroundY() {
        return groundY;
    }

    @Override
    public void checkPlayerPosition(Player player) {
        if (player.getY() > groundY + 64) {
            player.setY(groundY);
            player.resetVerticalMovement();
        }

        if (player.getX() < 0) {
            player.setX(0);
        }

        Rectangle playerBounds = new Rectangle(
                player.getX(),
                player.getY(),
                player.getWidth(),
                player.getHeight()
        );

        for (Asset asset : assets) {
            Rectangle assetBounds = asset.getBounds();

            if (playerBounds.intersects(assetBounds)) {
                System.out.println("Collision detected with asset!");
                player.takeDamage();
                break;
            }
        }
        checkEnemyCollisions(player);
    }

    private void checkEnemyCollisions(Player player) {
        Rectangle playerBounds = player.getBounds();
        for (Enemy enemy : enemyManager.getEnemies()) {

            if (enemy instanceof Werewolf) {
                Werewolf werewolf = (Werewolf) enemy;

                if (werewolf.canAttack()) {

                    werewolf.attack();
                }

                if (werewolf.isAttacking() && werewolf.getCurrentFrame() >= 2 && werewolf.getCurrentFrame() <= 4) {
                    Rectangle attackBounds = werewolf.getAttackBounds();
                    if (werewolf.isAttackConnecting(playerBounds)) {
                        player.takeDamage(werewolf.getDamage() * 0.8f);
                    }
                }


                if (playerBounds.intersects(enemy.getBounds())) {
                }
            } else if (playerBounds.intersects(enemy.getBounds())) {
                player.takeDamage(enemy.getDamage());
            }
        }
    }

    public EnemyManager getEnemyManager() {
        return this.enemyManager;
    }

    public void setPlayer(Player player) {
        this.player = player;
        for (Enemy enemy : enemyManager.getEnemies()) {
            if (enemy instanceof Werewolf) {
                ((Werewolf)enemy).setPlayer(player);
            }
        }
        System.out.println("Player setat pentru Forest: " +
                (player != null ? player.getX() + "," + player.getY() : "null"));

    }
}
