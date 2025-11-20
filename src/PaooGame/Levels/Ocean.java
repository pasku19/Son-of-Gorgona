package PaooGame.Levels;

import PaooGame.entitati.*;
import PaooGame.main.GamePanel;
import PaooGame.entitati.Neptun;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Objects;


public class Ocean implements Level {

    private BufferedImage background;
    private ArrayList<Asset> assets;
    private EnemyManager enemyManager;
    private int groundY;
    private Player player;

    BufferedImage coral1;
    BufferedImage statuie;

    // Variables pentru debugging
    private boolean spritesLoaded = false;
    private int updateCounter = 0;

    public Ocean() {
        this.assets = new ArrayList<>();
        this.enemyManager = new EnemyManager();
        loadLevel();
        this.groundY = 800;

        enemyManager.addNeptun(6200, groundY, 192, 192, 1, 300);
        enemyManager.addSiren(1400, groundY, 128, 128, 1, 300);
        enemyManager.addSiren(2100, groundY, 128, 128, 1, 300);
        enemyManager.addSiren(3700, groundY, 128, 128, 1, 300);
        enemyManager.addSiren(5000, groundY, 128, 128, 1, 300);
        System.out.println("Neptun si siren adaugat in Beach!");System.out.println("Neptun si siren adaugat in Beach!");
    }

    @Override
    public void loadLevel() {
        try {
            System.out.println("Încărcare background Ocean...");
            background = ImageIO.read(getClass().getClassLoader().getResource("backgrounds/Niv3/ocean-min.png"));

            if (background == null) {
                System.err.println("Eroare: background Ocean este null!");
                createDefaultBackground();
            } else {
                System.out.println("Background Ocean încărcat. Dimensiuni: " + background.getWidth() + "x" + background.getHeight());
            }
            loadAssets();

        } catch (Exception e) {
            e.printStackTrace();
            background = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = background.createGraphics();
            g2d.setColor(Color.BLUE);
            g2d.fillRect(0, 0, 800, 600);
            g2d.dispose();
        }
    }

    private void createDefaultBackground() {
        background = new BufferedImage(1920, 1080, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = background.createGraphics();
        GradientPaint gradient = new GradientPaint(0, 0, new Color(0, 100, 150),
                0, background.getHeight(), new Color(0, 50, 100));
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, background.getWidth(), background.getHeight());
        g2d.dispose();

        System.out.println("Background default pentru Ocean creat.");
    }

    private void loadAssets() {
        try {
            coral1 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/Assets/Violet-pink_coral2_shadow1.png")));
            assets.add(new Asset(coral1, 1700, groundY - coral1.getHeight() + 925));
            assets.add(new Asset(coral1, 3500, groundY - coral1.getHeight() + 925));
            assets.add(new Asset(coral1, 4500, groundY - coral1.getHeight() + 925));

            statuie = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/Assets/Statue1_shadow3.png")));
            assets.add(new Asset(statuie, 2300, groundY - statuie.getHeight() + 925));

            System.out.println("Asset-uri Ocean încărcate cu succes.");
        } catch (Exception assetException) {
            System.err.println("Nu s-au putut încărca asset-urile Ocean: " + assetException.getMessage());
        }
    }

    @Override
    public void draw(Graphics2D g2, int cameraOffsetX) {
        double parallaxFactor = 0.5;

        drawBackground(g2, cameraOffsetX, parallaxFactor);
        drawAssets(g2, cameraOffsetX);
        enemyManager.draw(g2, cameraOffsetX);

    }

    private void drawAssets(Graphics2D g2, int cameraOffset) {
        double parallaxFactor = 0.5;
        for (Asset asset : assets) {
            asset.draw(g2, cameraOffset, parallaxFactor);
        }
    }

    private void drawBackground(Graphics2D g2, int cameraOffsetX, double parallaxFactor) {
        if (background == null) {
            System.err.println("Background is null!");
            return;
        }

        int backgroundWidth = background.getWidth();
        if (backgroundWidth <= 0) {
            System.err.println("Background width is invalid!");
            return;
        }

        int bgOffset = Math.floorMod((int)(cameraOffsetX * parallaxFactor), backgroundWidth);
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
            if (enemy instanceof Neptun) {
                ((Neptun)enemy).updateWithPlayer(player);
            }
            if (enemy instanceof Siren) {
                ((Siren)enemy).updateWithPlayer(player);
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

            if (enemy instanceof Neptun) {
                Neptun neptun = (Neptun) enemy;

                if (neptun.canAttack()) {

                    neptun.attack();
                }

                if (neptun.isAttacking() && neptun.getCurrentFrame() >= 2 && neptun.getCurrentFrame() <= 4) {
                    Rectangle attackBounds = neptun.getAttackBounds();
                    if (neptun.isAttackConnecting(playerBounds)) {
                        player.takeDamage(neptun.getDamage() * 0.8f);
                        System.out.println(player.getHp());
                    }
                }


                if (playerBounds.intersects(enemy.getBounds())) {
                }
            } else if (playerBounds.intersects(enemy.getBounds())) {
                player.takeDamage(enemy.getDamage());
            }

            if (enemy instanceof Siren) {
                Siren siren = (Siren) enemy;

                if (siren.canAttack()) {

                    siren.attack();
                }

                if (siren.isAttacking() && siren.getCurrentFrame() >= 2 && siren.getCurrentFrame() <= 4) {
                    Rectangle attackBounds = siren.getAttackBounds();
                    if (siren.isAttackConnecting(playerBounds)) {
                        player.takeDamage(siren.getDamage() * 0.8f);
                        System.out.println(player.getHp());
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
            if (enemy instanceof Neptun) {
                ((Neptun)enemy).setPlayer(player);
            }
            if (enemy instanceof Siren) {
                ((Siren)enemy).setPlayer(player);
            }
        }
        System.out.println("Player setat pentru Ocean: " +
                (player != null ? player.getX() + "," + player.getY() : "null"));
    }
}