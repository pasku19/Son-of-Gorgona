package PaooGame.entitati;

import java.awt.*;
import java.awt.image.BufferedImage;

public class Asset {
    public int x, y;
    public BufferedImage image;
    private int scale = 2;

    private int currentParallax;

    public Asset(BufferedImage image, int x, int y) {
        this.image = image;
        this.x = x;
        this.y = y;
    }
    public void update() {
        //
    }

    public void draw(Graphics2D g2, int offsetX, double parallaxFactor) {
        int newWidth = image.getWidth() * scale;
        int newHeight = image.getHeight() * scale;
        currentParallax = (int)(x - offsetX * parallaxFactor);
        Rectangle clip = g2.getClipBounds();
        if (currentParallax + newWidth > 0 && currentParallax < clip.width) {
            g2.drawImage(image, currentParallax, y, newWidth, newHeight, null);
            g2.setColor(Color.RED);
            g2.drawRect(currentParallax, y, newWidth, newHeight);
        }
    }

    public void drawStationary(Graphics2D g2, int offsetX) {
        int newWidth = image.getWidth() * scale;
        int newHeight = image.getHeight() * scale;
        g2.drawImage(image, x , y, newWidth, newHeight, null);
    }

    public BufferedImage getImage() {
        return image;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return image.getWidth() * scale;
    }

    public int getHeight() {
        return image.getHeight() * scale;
    }

    public Rectangle getBounds() {
        return new Rectangle(currentParallax, y, getWidth(), getHeight());
    }
    public int getCurrentParallax() {
        return currentParallax;
    }
}