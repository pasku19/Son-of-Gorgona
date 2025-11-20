package PaooGame;
import PaooGame.main.GamePanel;
import PaooGame.main.SaveLoad;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;
import java.util.List;
import java.awt.Color;
import java.awt.Font;
import java.awt.BasicStroke;

import static java.awt.SystemColor.text;


public class UI {

    BufferedImage titleBackground;
    public int pauseFade = 0;
    public boolean FadeIN = false;

    public void getTitleImage() {
        try {
            titleBackground = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/textures/title2.png")));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    GamePanel gp;
    Graphics2D g2;

    public UI(GamePanel gp) {
        this.gp = gp;
        getTitleImage();
    }


    //Font Titlu
    Font f1 = new Font("Harlow Solid Italic", Font.BOLD, 80);

    //Font optiuni
    Font f2 = new Font("Arial", Font.PLAIN, 40);

    public int commandNr = 0;//pentru navigarea prin optiunile de meniu

    public void draw(Graphics2D g2) {

        this.g2 = g2;

        if (gp.gameState == gp.Start) {
            drawTitleScreen();
        }

        if (gp.gameState == gp.Pause) {
            drawPauseMenu();
        }
        if (gp.gameState == gp.LeaderBoard) {
            drawLeaderBoard();
        }
        if (gp.gameState == gp.Death) {
            drawDeathScreen();
        }
    }

    public void drawPauseMenu() {

        if (FadeIN && pauseFade < 200) {
            pauseFade += 5;
            if (pauseFade > 200) pauseFade = 200;
        }

        g2.setColor(new Color(0, 0, 0, pauseFade));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);


        g2.setFont(new Font("Arial", Font.BOLD, 30));
        g2.setColor(Color.WHITE);
        g2.drawString("Score: " + gp.Adonis.score, 20, 40);


        int boxWidth = gp.tileSize * 8;
        int boxHeight = gp.tileSize * 6;
        int boxX = gp.screenWidth / 2 - boxWidth / 2;
        int boxY = gp.screenHeight / 2 - boxHeight / 2;

        g2.setColor(new Color(30, 30, 30, Math.min(pauseFade + 50, 255)));
        g2.fillRoundRect(boxX, boxY, boxWidth, boxHeight, 35, 35);


        g2.setColor(Color.white);
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(boxX, boxY, boxWidth, boxHeight, 35, 35);


        g2.setFont(new Font("Georgia", Font.BOLD, 60));
        g2.setColor(Color.WHITE);

        String pauseText = "Paused";
        int textX = getCentreText(pauseText);
        int textY = boxY + gp.tileSize;
        g2.drawString(pauseText, textX, textY);

        String[] options = {"Resume", "Return to main menu", "Save and Exit"};
        for (int i = 0; i < options.length; i++) {
            g2.setFont(f2);
            String option = options[i];
            textX = getCentreText(option);
            textY = textY + gp.tileSize;

            g2.setColor(Color.black);
            g2.drawString(commandNr == i ? "> " + option : option, textX + 5, textY + 5);

            if (commandNr == i) {
                g2.setColor(Color.white);
                g2.drawString("> " + option, textX, textY);
            } else {
                g2.setColor(Color.white);
                g2.drawString(option, textX, textY);
            }
        }
    }

    public void drawTitleScreen() {

        g2.drawImage(titleBackground, 0, 0, gp.screenWidth, gp.screenHeight, null);


        String Title = "Son of Gorgona";

        int x = getCentreText(Title);
        int y = gp.tileSize * 4;


        String[] options = {"New Game ", "Continue", "LeaderBoard", "Exit"};
        for (int i = 0; i < options.length; i++) {
            g2.setFont(f2);
            String option = options[i];
            x = getCentreText(option);
            y = y + gp.tileSize;

            g2.setColor(Color.black);
            g2.drawString(commandNr == i ? "> " + option : option, x + 5, y + 5);

            if (commandNr == i) {
                g2.setColor(Color.white);
                g2.drawString("> " + option, x, y);
            } else {
                g2.setColor(Color.white);
                g2.drawString(option, x, y);
            }
        }
    }

    public void drawLeaderBoard() {
        g2.setColor(new Color(0, 0, 0, 200));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        g2.setFont(new Font("Georgia", Font.BOLD, 60));
        g2.setColor(Color.WHITE);
        String title = "Leaderboard";
        int titleX = getCentreText(title);
        g2.drawString(title, titleX, gp.tileSize * 2);


        System.out.println("Desenez LeaderBoard...");


        List<SaveLoad.LeaderboardEntry> entries = SaveLoad.getLeaderboard(10);
        System.out.println("Număr de scoruri pentru afișare: " + entries.size());


        if (entries.isEmpty()) {
            g2.setFont(new Font("Arial", Font.BOLD, 30));
            g2.setColor(Color.WHITE);
            String noData = "No scores available yet!";
            int noDataX = getCentreText(noData);
            g2.drawString(noData, noDataX, gp.screenHeight / 2);


            System.out.println("Nu există scoruri în leaderBoard.");
        } else {

            int tableWidth = gp.tileSize * 12;
            int tableHeight = (entries.size() + 1) * gp.tileSize;
            if (tableHeight > 11 * gp.tileSize) {
                tableHeight = 11 * gp.tileSize;
            }

            int tableX = gp.screenWidth / 2 - tableWidth / 2;
            int tableY = gp.tileSize * 3;


            g2.setColor(new Color(30, 30, 30, 200));
            g2.fillRoundRect(tableX, tableY, tableWidth, tableHeight, 25, 25);


            g2.setColor(Color.white);
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(tableX, tableY, tableWidth, tableHeight, 25, 25);

            g2.setFont(new Font("Arial", Font.BOLD, 24));
            g2.setColor(new Color(255, 215, 0));

            int colRank = tableX + gp.tileSize;
            int colScore = tableX + gp.tileSize * 4;
            int colLevel = tableX + gp.tileSize * 8;

            g2.drawString("Rank", colRank, tableY + gp.tileSize - 10);
            g2.drawString("Score", colScore, tableY + gp.tileSize - 10);
            g2.drawString("Level", colLevel, tableY + gp.tileSize - 10);


            g2.setColor(Color.WHITE);
            g2.drawLine(tableX + 20, tableY + gp.tileSize + 5,
                    tableX + tableWidth - 20, tableY + gp.tileSize + 5);

            int maxEntriesToShow = Math.min(entries.size(), 10);

            for (int i = 0; i < maxEntriesToShow; i++) {
                SaveLoad.LeaderboardEntry entry = entries.get(i);
                int y = tableY + (i + 2) * gp.tileSize - 10;


                if (i % 2 == 0) {
                    g2.setColor(new Color(50, 50, 50, 150));
                    g2.fillRect(tableX + 20, y - gp.tileSize + 20, tableWidth - 40, gp.tileSize - 10);
                }

                if (i == 0) g2.setColor(new Color(255, 215, 0));
                else if (i == 1) g2.setColor(new Color(192, 192, 192));
                else if (i == 2) g2.setColor(new Color(205, 127, 50));
                else g2.setColor(Color.WHITE);

                g2.setFont(new Font("Arial", Font.BOLD, 22));
                g2.drawString("#" + (i + 1), colRank, y);
                g2.drawString(String.valueOf(entry.score), colScore, y);
                g2.drawString(String.valueOf(entry.level), colLevel, y);

                System.out.println("Desenez #" + (i+1) + ": Score=" + entry.score + ", Level=" + entry.level);
            }
        }
    }
    public void drawDeathScreen() {
        // Overlay semi-transparent peste tot ecranul
        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        // Dimensiunile și poziția cutiei principale
        int boxWidth = gp.tileSize * 10;
        int boxHeight = gp.tileSize * 8;
        int boxX = gp.screenWidth / 2 - boxWidth / 2;
        int boxY = gp.screenHeight / 2 - boxHeight / 2;

        g2.setColor(new Color(30, 30, 30, 240));
        g2.fillRoundRect(boxX, boxY, boxWidth, boxHeight, 35, 35);

        g2.setColor(new Color(150, 50, 50));
        g2.setStroke(new BasicStroke(4));
        g2.drawRoundRect(boxX, boxY, boxWidth, boxHeight, 35, 35);

        g2.setFont(new Font("Georgia", Font.BOLD, 64));
        g2.setColor(new Color(200, 50, 50));
        String gameOverText = "GAME OVER";
        int titleX = getCentreText(gameOverText);
        int titleY = boxY + gp.tileSize * 2;

        g2.setColor(new Color(0, 0, 0, 150));
        g2.drawString(gameOverText, titleX + 3, titleY + 3);

        g2.setColor(new Color(200, 50, 50));
        g2.drawString(gameOverText, titleX, titleY);

        if (gp.Adonis != null) {
            g2.setFont(new Font("Arial", Font.BOLD, 28));
            g2.setColor(Color.WHITE);
            String scoreText = "Final Score: " + gp.Adonis.score;
            int scoreX = getCentreText(scoreText);
            g2.drawString(scoreText, scoreX, titleY + gp.tileSize);
        }


        String[] options = {"Restart", "Return to Main Menu"};
        int startY = titleY + gp.tileSize * 2;

        for (int i = 0; i < options.length; i++) {
            g2.setFont(f2);
            String option = options[i];
            int optionX = getCentreText(option);
            int optionY = startY + (i + 1) * gp.tileSize;

            g2.setColor(Color.black);
            g2.drawString(commandNr == i ? "> " + option : option, optionX + 5, optionY + 5);


            if (commandNr == i) {
                g2.setColor(new Color(255, 200, 200));
                g2.drawString("> " + option, optionX, optionY);
            } else {
                g2.setColor(Color.WHITE);
                g2.drawString(option, optionX, optionY);
            }
        }
    }

    public int getCentreText(String text) {
        return gp.screenWidth / 2 - g2.getFontMetrics().stringWidth(text) / 2;

    }
}


