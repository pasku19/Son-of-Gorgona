package PaooGame.entitati;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class AnimatedAsset extends Asset {
    private ArrayList<BufferedImage> frames;
    private int currentFrame;
    private long lastFrameTime;
    private long frameDelay;
    private boolean looping;

    private static long gameTime = 0;

    public AnimatedAsset(ArrayList<BufferedImage> frames, int x, int y, long frameDelay, boolean looping) {
        super(frames.get(0), x, y);
        this.frames = frames;
        this.currentFrame = 0;
        this.lastFrameTime = System.currentTimeMillis();
        this.frameDelay = frameDelay;
        this.looping = looping;
    }

    public static void updateGameTime() {
        gameTime = System.currentTimeMillis();
    }

    @Override
    public void update() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastFrameTime >= frameDelay) {
            currentFrame++;
            if (currentFrame >= frames.size()) {
                if (looping) {
                    currentFrame = 0;
                } else {
                    currentFrame = frames.size() - 1;
                }
            }

            this.image = frames.get(currentFrame);
            lastFrameTime = currentTime;
        }
    }

    @Override
    public void draw(Graphics2D g2, int offsetX, double parallaxFactor) {
        long currentTime = System.currentTimeMillis();

        if (currentTime % 3 == 0) {
            currentFrame = (currentFrame + 1) % frames.size();
            this.image = frames.get(currentFrame);
        }

        int screenX = (int)(x - offsetX * parallaxFactor);
        int scale = 2;
        g2.drawImage(image, screenX, y, image.getWidth() * scale, image.getHeight() * scale, null);
    }
}
