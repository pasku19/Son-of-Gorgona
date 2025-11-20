package PaooGame.Levels;

import PaooGame.entitati.*;
import PaooGame.entitati.Spartan;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Objects;

public class Beach implements Level {

    private BufferedImage background;
    private ArrayList<Asset> assets;
    private EnemyManager enemyManager;
    private int groundY;
    private Player player;
    BufferedImage scoica1;
    BufferedImage scoica2;
    BufferedImage scoica3;
    BufferedImage stea;
    BufferedImage scoica4;
    BufferedImage scoica5;
    BufferedImage scoica6;


    public Beach() {
        this.assets = new ArrayList<>();
        this.enemyManager = new EnemyManager();
        loadLevel();
        this.groundY = 700;

        enemyManager.addSpartan(1200, groundY, 192, 192, 1, 300);
        System.out.println("Spartan adaugat in Beach!");

    }

    @Override
    public void loadLevel() {
        try {

            System.out.println("Încărcare background...");
            background = ImageIO.read(getClass().getClassLoader().getResource("backgrounds/beach7 (1).jpg"));

            if (background == null) {
                System.err.println("Eroare: background este null!");
            } else {
                System.out.println("Background încărcat. Dimensiuni: " + background.getWidth() + "x" + background.getHeight());
            }

            BufferedImage scoica1 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/Assets/Nivel3/Brown-white_shell1_shadow2.png")));
            assets.add(new Asset(scoica1, 900, groundY - scoica1.getHeight()+985));
            BufferedImage scoica2 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/Assets/Nivel3/Brown-white_shell2_shadow1.png")));
            assets.add(new Asset(scoica2, 1200, groundY - scoica2.getHeight()+1020));
            BufferedImage scoica3 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/Assets/Nivel3/Yellow-white-gray_shell1_shadow2.png")));
            assets.add(new Asset(scoica3, 1600, groundY - scoica3.getHeight()+1080));
            BufferedImage scoica4 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/Assets/Nivel3/Brown-white_shell1_shadow2.png")));
            assets.add(new Asset(scoica4, 780, groundY - scoica3.getHeight()+996));
            BufferedImage scoica5 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/Assets/Nivel3/Yellow-white-gray_shell1_shadow2.png")));
            assets.add(new Asset(scoica5, 990, groundY - scoica3.getHeight()+1100));
            BufferedImage scoica6 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/Assets/Nivel3/Yellow-white-gray_shell1_shadow2.png")));
            assets.add(new Asset(scoica6, 1325, groundY - scoica3.getHeight()+1020));
            BufferedImage stea = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/Assets/Nivel3/Starfish1_shadow2.png")));
            assets.add(new Asset(stea, 480, groundY - stea.getHeight()+920));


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

            if (enemy instanceof Spartan) {
                Spartan spartan = (Spartan) enemy;

                if (spartan.canAttack()) {

                    spartan.attack();
                }

                if (spartan.isAttacking() && spartan.getCurrentFrame() >= 2 && spartan.getCurrentFrame() <= 4) {
                    Rectangle attackBounds = spartan.getAttackBounds();
                    if (spartan.isAttackConnecting(playerBounds)) {
                        player.takeDamage(spartan.getDamage() * 0.8f);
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
            if (enemy instanceof Spartan) {
                ((Spartan)enemy).setPlayer(player);
            }
        }
        System.out.println("Player setat pentru Beach: " +
                (player != null ? player.getX() + "," + player.getY() : "null"));
    }

}
