package PaooGame.Levels;

import PaooGame.entitati.*;
import PaooGame.entitati.Minotaur;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Objects;

public class Arena1 implements Level {

    private BufferedImage background;
    private ArrayList<Asset> assets;
    private EnemyManager enemyManager;
    private int groundY;
    private Player player;



    public Arena1() {
        this.assets = new ArrayList<>();
        this.enemyManager = new EnemyManager();
        loadLevel();
        this.groundY = 800;

        enemyManager.addMinotaur(800, groundY-192, 320, 320, 1, 400);
        System.out.println("Minotaur adaugat");

    }

    @Override
    public void loadLevel() {
        try {

            System.out.println("Încărcare background...");
            background = ImageIO.read(getClass().getClassLoader().getResource("backgrounds/arena1.jpg"));

            if (background == null) {
                System.err.println("Eroare: background este null!");
            } else {
                System.out.println("Background încărcat. Dimensiuni: " + background.getWidth() + "x" + background.getHeight());
            }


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
        enemyManager.drawStationary(g2, playerOffsetX);
    }

    private void drawAssets(Graphics2D g2, int offsetX) {
        for (Asset asset : assets) {

            asset.drawStationary(g2, offsetX);
        }
    }

    private void drawBackground(Graphics2D g2, int playerOffsetX) {
        if (background == null) {
            System.err.println("Background este null!");
            return;
        }

        g2.drawImage(background, 0, 0, g2.getClipBounds().width, g2.getClipBounds().height, null);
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
            if (enemy instanceof Minotaur) {
                ((Minotaur)enemy).updateWithPlayer(player);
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
        checkEnemyCollisions(player);
    }
    private void checkEnemyCollisions(Player player) {
        Rectangle playerBounds = player.getBounds();
        for (Enemy enemy : enemyManager.getEnemies()) {

            if (enemy instanceof Minotaur) {
                Minotaur minotaur = (Minotaur) enemy;

                if (minotaur.canAttack()) {

                    minotaur.attack();
                }

                if (minotaur.isAttacking() && minotaur.getCurrentFrame() >= 2 && minotaur.getCurrentFrame() <= 4) {
                    Rectangle attackBounds = minotaur.getAttackBounds();
                    if (minotaur.isAttackConnecting(playerBounds)) {
                        player.takeDamage(minotaur.getDamage() * 0.8f);
                    }
                }


                if (playerBounds.intersects(enemy.getBounds())) {
                }
            } else if (playerBounds.intersects(enemy.getBounds())) {
                player.takeDamage(enemy.getDamage());
            }
        }
    }
    private void debugCollisions(Player player) {
        Rectangle playerBounds = player.getBounds();
        System.out.println("Player bounds: " + playerBounds);

        for (Enemy enemy : enemyManager.getEnemies()) {
            Rectangle enemyBounds = enemy.getBounds();
            System.out.println(enemy.getClass().getSimpleName() + " bounds: " + enemyBounds);

            boolean intersects = playerBounds.intersects(enemyBounds);
            System.out.println("Coliziune cu " + enemy.getClass().getSimpleName() + ": " + intersects);

            if (enemy instanceof Minotaur) {
                Minotaur m = (Minotaur) enemy;
                System.out.println("Minotaur direction: " + m.getDirection() +
                        ", isAttacking: " + m.isAttacking());
            }
        }
    }


    public EnemyManager getEnemyManager() {
        return this.enemyManager;
    }
    public void setPlayer(Player player) {
        this.player = player;
        for (Enemy enemy : enemyManager.getEnemies()) {
            if (enemy instanceof Minotaur) {
                ((Minotaur)enemy).setPlayer(player);
            }
        }
        System.out.println("Player setat pentru Arena1: " +
                (player != null ? player.getX() + "," + player.getY() : "null"));
    }

}
