package PaooGame.Levels;

import PaooGame.entitati.*;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Objects;

public class Casa implements Level {

    private BufferedImage background;
    private ArrayList<Asset> assets;
    private AnimatedAsset fireplace;
    private EnemyManager enemyManager;
    private int groundY;


    public Casa() {
        this.assets = new ArrayList<>();
        this.enemyManager = new EnemyManager();
        loadLevel();
        this.groundY = 700;

    }

    @Override
    public void loadLevel() {
        try {
            background = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/backgrounds/casa_int.png")));

            if (background == null) {
                return;
            }
            ArrayList<BufferedImage> frames = new ArrayList<>();

            for (int i = 2; i <= 6; i++) {
                String framePath = "/Assets/Nivel0/Fireplace" + i + ".png";

                try (InputStream is = getClass().getResourceAsStream(framePath)) {
                    if (is != null) {
                        BufferedImage frame = ImageIO.read(is);
                        if (frame != null) {
                            frames.add(frame);
                        }

                        String fullPath = "res" + framePath;
                        File file = new File(fullPath);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }


            if (!frames.isEmpty()) {
                int fireX = 500;
                int fireY = groundY - frames.get(0).getHeight() * 2 + 920;
                long frameDelay = 100;

                fireplace = new AnimatedAsset(frames, fireX, fireY, frameDelay, true);
                assets.add(fireplace);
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
    }

    private void drawAssets(Graphics2D g2, int offsetX) {
        double parallaxFactor = 0;
        for (Asset asset : assets) {
            int screenX = (int) (asset.getX() - offsetX * parallaxFactor);
            if (screenX + asset.getWidth() > 0 && screenX < g2.getClipBounds().width) {
                asset.draw(g2, offsetX, parallaxFactor);
            }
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
    }
}