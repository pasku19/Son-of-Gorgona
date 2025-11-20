package PaooGame.Levels;

import PaooGame.entitati.Asset;
import PaooGame.entitati.Player;
import PaooGame.entitati.Satean1;
import PaooGame.main.GamePanel;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Objects;

public class Sat implements Level {

    private BufferedImage background;
    private ArrayList<Asset> assets;
    private int groundY;
    private BufferedImage house0;
    private BufferedImage house1;
    private BufferedImage house2;
    private BufferedImage house3;
    private BufferedImage house4;

    private Satean1 satean;

    private GamePanel gp;

    public Sat() {

        this.gp = gp;
        this.assets = new ArrayList<>();
        loadLevel();
        this.groundY = 815;
        this.satean = new Satean1(gp, 600, groundY - 80);
    }

    @Override
    public void loadLevel() {
        try {
            System.out.println("Incarcare background...");
            background = ImageIO.read(getClass().getClassLoader().getResource("backgrounds/origbig.png"));

            if (background == null) {
                System.err.println("Eroare: background este null!");
            } else {
                System.out.println("Background încarcat. Dimensiuni: " + background.getWidth() + "x" + background.getHeight());
            }
            house0 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/backgrounds/house.png")));
            assets.add(new Asset(house0, 50, groundY-house0.getHeight() +800));

            house1 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/backgrounds/Niv1/house1_128x128.png")));
            assets.add(new Asset(house1, 1500, groundY-house1.getHeight() +835));

            house2 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/backgrounds/Niv1/house2_128x128.png")));
            assets.add(new Asset(house2, 3200, groundY-house2.getHeight() +835));

            house3 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/backgrounds/Niv1/house2_128x128.png")));
            assets.add(new Asset(house1, 4300, groundY-house1.getHeight() +835));

            house4 = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/backgrounds/Niv1/house1_128x128.png")));
            assets.add(new Asset(house2, 5700, groundY-house2.getHeight() +835));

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
    public void draw(Graphics2D g2, int cameraOffsetX) {
        double parallaxFactor = 0.5;

        drawBackground(g2, cameraOffsetX, parallaxFactor);

        drawAssets(g2, cameraOffsetX);

        satean.draw(g2, cameraOffsetX, parallaxFactor);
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

        // The background moves at a parallax factor relative to the camera offset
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
        satean.update();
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