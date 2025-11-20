package PaooGame.Levels;

import PaooGame.entitati.Asset;
import PaooGame.entitati.Player;
import PaooGame.main.GamePanel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;


public class LevelManager {

    private Level levels[];
    private int currentLevelIndex;
    private Player Adonis;


    public LevelManager(Player Adonis)
    {
        this.Adonis =Adonis;
        this.levels = new Level[10];
        initLevels();
        this.currentLevelIndex = 0;
    }
    public void setPlayer(Player Adonis) {
        this.Adonis = Adonis;
        if (Adonis != null && getCurrentLevel() != null) {
            Adonis.setY(getCurrentLevel().getGroundY());
            Adonis.setOnGround(true);
            Adonis.resetVerticalMovement();
        }
    }
    public void initLevels()
    {
        levels[0]=new Casa();
        levels[1]=new Sat();
        levels[2]=new Arena1();
        levels[3]=new Forest();
        levels[4]=new Beach();
        levels[5]=new Ocean();
    }

    public Level getCurrentLevel()
    {
        return levels[currentLevelIndex];
    }
    public int getCurrentLevelIndex()
    {
        return currentLevelIndex;
    }

    public void checkLevelTransition(Player Adonis)
    {
        int playerX = Adonis.getX();
        currentLevelIndex = getCurrentLevelIndex();
        int playerY = Adonis.getY();


        switch(currentLevelIndex){
            case 0:
                if(playerX >= 1900)
                {
                    goToLevel(1);
                }
            break;
            case 1:
                if(playerX >= 7700)
                {
                    goToLevel(2);
                }
                if(playerX <= 50)
                {
                    goToLevel(0);
                }
            break;
            case 2:
                if(playerX >= 2164)
                {
                    goToLevel(3);
                    Adonis.setX(400);
                }
                if(playerX <= 20)
                {
                    goToLevel(1);
                    Adonis.setX(3000);
                }
            break;
            case 3:
                if(playerX >= 10664)
                {
                    goToLevel(4);
                    Adonis.setX(400);
                }
                if(playerX <= 20)
                {
                    goToLevel(2);
                }
            break;
            case 4:
                if(playerX >= 3064)
            {
                goToLevel(5);
                Adonis.setX(400);
            }
                if(playerX <= 20)
                {
                    goToLevel(3);
                }
            break;
        }
    }

    public void goToLevel(int levelIndex) {
        if (levelIndex < 0 || levelIndex >= levels.length) {
            throw new IllegalArgumentException("Nivel invalid: " + levelIndex);
        }
        this.currentLevelIndex = levelIndex;
        Adonis.setY(levels[levelIndex].getGroundY());
        Adonis.setOnGround(true);
        Adonis.setX(100);
        Adonis.resetVerticalMovement();
        Adonis.setHp(3f);
        if(currentLevelIndex==3 || currentLevelIndex== 0)
        {
            Adonis.setX(900);
        }
        if (getCurrentLevel() instanceof Arena1) {
            ((Arena1)getCurrentLevel()).setPlayer(Adonis);
        }
        if (getCurrentLevel() instanceof Beach) {
            ((Beach)getCurrentLevel()).setPlayer(Adonis);
        }
        if (getCurrentLevel() instanceof Ocean) {
            ((Ocean)getCurrentLevel()).setPlayer(Adonis);
        }
        if (getCurrentLevel() instanceof Forest) {
            ((Forest)getCurrentLevel()).setPlayer(Adonis);
        }
    }
}

