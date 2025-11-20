package PaooGame.main;

import PaooGame.Levels.*;
import PaooGame.Sound;
import PaooGame.UI;
import PaooGame.entitati.AnimatedAsset;
import PaooGame.entitati.Asset;
import PaooGame.entitati.Entity;
import PaooGame.entitati.EnemyManager;
import PaooGame.entitati.Player;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

public class GamePanel extends JPanel implements Runnable {


    final int originalTileSize = 16;
    final int scale = 8;
    public int tileSize = originalTileSize * scale;

    public int maxWorldCol = 100;
    public int maxWorldRow = 20;

    BufferedImage bufferImage;
    Graphics2D bufferG2d;

    public int screenWidth, screenHeight;
    public int maxScreenCol;
    public int maxScreenRow;


    int FPS = 60;

    public UI ui = new UI(this);

    KeyHandler keyH = new KeyHandler(this);
    Thread gameThread;
    //Player + NPC
    public Player Adonis;
    public int playerOffsetX;
    public Entity[] npc = new Entity[10];


    public LevelManager levelManager;

    Sound sound = new Sound();


    public GamePanel(int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;

        levelManager = new LevelManager(null);
        Adonis = new Player(this, keyH);
        levelManager.setPlayer(Adonis);
        Adonis.setDefaultValues();


        PlayerDataTable.createTable();

        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);


        bufferImage = new BufferedImage(screenWidth, screenHeight, BufferedImage.TYPE_INT_ARGB);
        if (bufferImage == null) {
            throw new RuntimeException("Failed to create buffer image");
        }
        bufferG2d = bufferImage.createGraphics();

        System.out.println("GamePanel initialized successfully");
    }


    // Interfata+Pauza
    public int gameState;
    public final int Start = 0;
    public final int Play = 1;
    public final int Pause = 2;
    public final int LeaderBoard=3;
    public final int Death=4;

    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval = (double) 1000000000 / FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        long timer = 0;
        long drawCount = 0;

        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            timer += currentTime - lastTime;
            lastTime = currentTime;

            if (delta >= 1) {
                update();
                repaint();
                delta--;
                drawCount++;
            }

            if (timer >= 1000000000) {
                drawCount = 0;
                timer = 0;
            }
        }
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        if (gameState == Start || gameState == Pause || gameState==LeaderBoard || gameState == Death) {
            ui.draw(g2);
        }

        if (gameState == Play) {
            int currentLevelIndex = levelManager.getCurrentLevelIndex();
            if (g == null) {
                System.err.println("Graphics g este null!");
                return;
            }
            int hitboxCenterX = Adonis.getX() + Adonis.hitboxOffsetX + Adonis.hitboxWidth / 2;
            int cameraOffsetX = hitboxCenterX - screenWidth / 2;
            Level currentLevel = levelManager.getCurrentLevel();
            if (currentLevel != null) {
                currentLevel.draw(g2, cameraOffsetX);
            } else {
                System.err.println("Level este null!");
            }
            if (currentLevelIndex == 4 || currentLevelIndex == 0 || currentLevelIndex == 2) {
                Adonis.drawStationary(g2);
            } else {
                Adonis.draw(g2);
            }
        }
    }

    public void update() {
        if (gameState == Play) {
            Adonis.update();

            levelManager.checkLevelTransition(Adonis);
            Level currentLevel = levelManager.getCurrentLevel();
            currentLevel.checkPlayerPosition(Adonis);
            if (currentLevel instanceof Arena1) {
                Arena1 arena = (Arena1) currentLevel;
                arena.updateWithPlayer(Adonis);
            }
            if (currentLevel instanceof Beach) {
                Beach beach = (Beach) currentLevel;
                beach.updateWithPlayer(Adonis);
            }
            if (currentLevel instanceof Ocean) {
                Ocean ocean = (Ocean) currentLevel;
                ocean.updateWithPlayer(Adonis);
            }
            if (currentLevel instanceof Forest) {
                Forest forest = (Forest) currentLevel;
                forest.updateWithPlayer(Adonis);
            }
        }
    }

        public void playMusic ( int i){
            sound.SetFile(i);
            sound.Play();
            sound.Loop();
        }

        public void StopMusic () {
            sound.stop();
        }

        public void playSound ( int i){
            sound.SetFile(i);
            sound.Play();
        }
    }
