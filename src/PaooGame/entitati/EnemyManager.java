package PaooGame.entitati;

import PaooGame.main.GamePanel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;



public class EnemyManager {


    private List<Enemy> enemies;

    private BufferedImage[] minotaurIdleSprites;
    private BufferedImage[] minotaurWalkSprites;
    private BufferedImage[] minotaurAttackSprites;
    private BufferedImage[] minotaurDeathSprites;
    private BufferedImage[] minotaurHitSprites;

    private BufferedImage[] spartanIdleSprites;
    private BufferedImage[] spartanWalkSprites;
    private BufferedImage[] spartanAttackSprites;
    private BufferedImage[] spartanDeathSprites;
    private BufferedImage[] spartanDashSprites;
    private BufferedImage[] spartanHitSprites;

    private BufferedImage[] neptunIdleSprites;
    private BufferedImage[] neptunWalkSprites;
    private BufferedImage[] neptunAttackSprites;
    private BufferedImage[] neptunDeathSprites;
    private BufferedImage[] neptunAbilitySprites;
    private BufferedImage[] neptunHitSprites;

    private BufferedImage[] sirenIdleSprites;
    private BufferedImage[] sirenWalkSprites;
    private BufferedImage[] sirenAttackSprites;
    private BufferedImage[] sirenDeathSprites;
    private BufferedImage[] sirenHitSprites;

    private BufferedImage[] werewolfIdleSprites;
    private BufferedImage[] werewolfWalkSprites;
    private BufferedImage[] werewolfAttackSprites;
    private BufferedImage[] werewolfDeathSprites;
    private BufferedImage[] werewolfHitSprites;

    private final int minotaurIDLE_FRAMES = 10;
    private final int minotaurWALK_FRAMES = 12;
    private final int minotaurATTACK_FRAMES = 5;
    private final int minotaurDEATH_FRAMES = 5;
    private final int minotaurHIT_FRAMES = 3;

    private final int spartanIDLE_FRAMES = 4;
    private final int spartanWALK_FRAMES = 6;
    private final int spartanATTACK_FRAMES = 6;
    private final int spartanDASH_FRAMES = 1;
    private final int spartanDEATH_FRAMES = 4;
    private final int spartanHIT_FRAMES = 3;

    private final int neptunIDLE_FRAMES = 1;
    private final int neptunWALK_FRAMES = 4;
    private final int neptunATTACK_FRAMES = 5;
    private final int neptunDEATH_FRAMES = 3;
    private final int neptunHIT_FRAMES = 4;
    private final int neptunABILITY_FRAMES = 7;

    private final int werewolfIDLE_FRAMES = 2;
    private final int werewolfWALK_FRAMES = 11;
    private final int werewolfATTACK_FRAMES = 4;
    private final int werewolfDEATH_FRAMES = 2;
    private final int werewolfHIT_FRAMES = 2;

    private final int sirenIDLE_FRAMES = 4;
    private final int sirenWALK_FRAMES = 6;
    private final int sirenATTACK_FRAMES = 6;
    private final int sirenDEATH_FRAMES = 6;
    private final int sirenHIT_FRAMES = 2;

    public EnemyManager() {
        enemies = new ArrayList<>();
        loadMinotaurSprites();
        loadSpartanSprites();
        loadNeptunSprites();
        loadSirenSprites();
        loadWerewolfSprites();
    }

    private void loadMinotaurSprites() {
        try {

            minotaurIdleSprites = new BufferedImage[minotaurIDLE_FRAMES];
            for (int i = 0; i < minotaurIDLE_FRAMES; i++) {
                minotaurIdleSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/minotaur/idle/idle_" + i + ".png"));
            }


            minotaurWalkSprites = new BufferedImage[minotaurWALK_FRAMES];
            for (int i = 0; i < minotaurWALK_FRAMES; i++) {
                minotaurWalkSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/minotaur/walk/walk_frame_" + i + ".png"));
            }

            minotaurAttackSprites = new BufferedImage[minotaurATTACK_FRAMES];
            for (int i = 0; i < minotaurATTACK_FRAMES; i++) {
                minotaurAttackSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/minotaur/attack/attack_frame_" + i + ".png"));
            }

            minotaurDeathSprites = new BufferedImage[minotaurDEATH_FRAMES];
            for (int i = 0; i < minotaurDEATH_FRAMES; i++) {
                minotaurDeathSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/minotaur/death/dead_frame_" + i + ".png"));
            }

            minotaurHitSprites = new BufferedImage[minotaurHIT_FRAMES];
            for (int i = 0; i < minotaurHIT_FRAMES; i++) {
                minotaurHitSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/minotaur/hit/hurt_frame_" + i + ".png"));
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Eroare la încărcarea sprite-urilor pentru Minotaur!");
        }
    }

    void loadSpartanSprites() {
        try {

            spartanIdleSprites = new BufferedImage[spartanIDLE_FRAMES];
            for (int i = 0; i < spartanIDLE_FRAMES; i++) {
                spartanIdleSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/spartan/idle/idle" + i + ".png"));
            }

            spartanWalkSprites = new BufferedImage[spartanWALK_FRAMES];
            for (int i = 0; i < spartanWALK_FRAMES; i++) {
                spartanWalkSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/spartan/walk/spartan_walk" + i + ".png"));
            }


            spartanAttackSprites = new BufferedImage[spartanATTACK_FRAMES];
            for (int i = 0; i < spartanATTACK_FRAMES; i++) {

                spartanAttackSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/spartan/atac/spartan_atac" + i + ".png"));
            }

            spartanDeathSprites = new BufferedImage[spartanDEATH_FRAMES];
            for (int i = 0; i < spartanDEATH_FRAMES; i++) {
                spartanDeathSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/spartan/death/death" + i + ".png"));
            }

            spartanDashSprites = new BufferedImage[spartanDASH_FRAMES];
            spartanDashSprites = new BufferedImage[]{ImageIO.read(getClass().getResourceAsStream("/textures/spartan/dash/dash0.png"))};

            spartanHitSprites = new BufferedImage[spartanHIT_FRAMES];
            for (int i = 0; i < spartanHIT_FRAMES; i++) {
                spartanHitSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/spartan/hurt/hurt" + i + ".png"));
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Eroare la încărcarea sprite-urilor pentru Spartan!");
        }
    }

    private void loadNeptunSprites() {
        try {

            neptunIdleSprites = new BufferedImage[neptunIDLE_FRAMES];
            for (int i = 0; i < neptunIDLE_FRAMES; i++) {
                neptunIdleSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/neptun/idle/neptun_idle" + i + ".png"));
            }


            neptunWalkSprites = new BufferedImage[neptunWALK_FRAMES];
            for (int i = 0; i < neptunWALK_FRAMES; i++) {
                neptunWalkSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/neptun/walk/neptun_walk" + i + ".png"));
            }

            neptunAttackSprites = new BufferedImage[neptunATTACK_FRAMES];
            for (int i = 0; i < neptunATTACK_FRAMES; i++) {
                neptunAttackSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/neptun/atac/neptun_atac" + i + ".png"));
            }

            neptunDeathSprites = new BufferedImage[neptunDEATH_FRAMES];
            for (int i = 0; i < neptunDEATH_FRAMES; i++) {
                neptunDeathSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/neptun/death/death" + i + ".png"));
            }

            neptunHitSprites = new BufferedImage[neptunHIT_FRAMES];
            for (int i = 0; i < neptunHIT_FRAMES; i++) {
                neptunHitSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/neptun/hit/neptun_hit" + i + ".png"));
            }

            neptunAbilitySprites = new BufferedImage[neptunABILITY_FRAMES];
            for (int i = 0; i < neptunABILITY_FRAMES; i++) {
                neptunAbilitySprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/neptun/abilitate/neptun_ability" + i + ".png"));
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Eroare la încărcarea sprite-urilor pentru Neptun!");
        }
    }

    private void loadWerewolfSprites() {
        try {

            werewolfIdleSprites = new BufferedImage[werewolfIDLE_FRAMES];
            for (int i = 0; i < werewolfIDLE_FRAMES; i++) {
                werewolfIdleSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/werewolf/idle/red_idle" + i + ".png"));
            }

            werewolfWalkSprites = new BufferedImage[werewolfWALK_FRAMES];
            for (int i = 0; i < werewolfWALK_FRAMES; i++) {
                werewolfWalkSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/werewolf/walk/red_walk" + i + ".png"));
            }

            werewolfAttackSprites = new BufferedImage[werewolfATTACK_FRAMES];
            for (int i = 0; i < werewolfATTACK_FRAMES; i++) {
                werewolfAttackSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/werewolf/atac/red_atac" + i + ".png"));
            }

            werewolfDeathSprites = new BufferedImage[werewolfDEATH_FRAMES];
            for (int i = 0; i < werewolfDEATH_FRAMES; i++) {
                werewolfDeathSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/werewolf/death/red_dead" + i + ".png"));
            }

            werewolfHitSprites = new BufferedImage[werewolfHIT_FRAMES];
            for (int i = 0; i < werewolfHIT_FRAMES; i++) {
                werewolfHitSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/werewolf/hurt/red_hurt" + i + ".png"));
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Eroare la încărcarea sprite-urilor pentru Werewolf!");
        }
    }

    private void loadSirenSprites() {
        try {

            sirenIdleSprites = new BufferedImage[sirenIDLE_FRAMES];
            for (int i = 0; i < sirenIDLE_FRAMES; i++) {
                sirenIdleSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/siren/idle/siren_idle" + i + ".png"));
            }


            sirenWalkSprites = new BufferedImage[sirenWALK_FRAMES];
            for (int i = 0; i < sirenWALK_FRAMES; i++) {
                sirenWalkSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/siren/walk/siren_walk" + i + ".png"));
            }

            sirenAttackSprites = new BufferedImage[sirenATTACK_FRAMES];
            for (int i = 0; i < sirenATTACK_FRAMES; i++) {
                sirenAttackSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/siren/atac/siren_atac" + i + ".png"));
            }

            sirenDeathSprites = new BufferedImage[sirenDEATH_FRAMES];
            for (int i = 0; i < sirenDEATH_FRAMES; i++) {
                sirenDeathSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/siren/death/siren_death" + i + ".png"));
            }

            sirenHitSprites = new BufferedImage[werewolfHIT_FRAMES];
            for (int i = 0; i < sirenHIT_FRAMES; i++) {
                sirenHitSprites[i] = ImageIO.read(getClass().getResourceAsStream("/textures/siren/hurt/siren_hurt" + i + ".png"));
            }

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Eroare la încărcarea sprite-urilor pentru Siren!");
        }
    }

    public void addMinotaur(int x, int y, int width, int height, int speed, int moveRange) {
        Minotaur minotaur = new Minotaur(null, x, y, width, height, speed, moveRange);
        minotaur.setSprites(minotaurIdleSprites, minotaurWalkSprites, minotaurAttackSprites,
                minotaurDeathSprites, minotaurHitSprites);
        enemies.add(minotaur);
        System.out.println("Minotaur adaugat la lista de inamici. Dimensiune lista: " + enemies.size());
    }

    public void addSpartan(int x, int y, int width, int height, int speed, int moveRange) {
        Spartan spartan = new Spartan(null, x, y, width, height, speed, moveRange);
        spartan.setSprites(spartanIdleSprites, spartanWalkSprites, spartanAttackSprites, spartanDashSprites,
                spartanDeathSprites, spartanHitSprites);
        enemies.add(spartan);
        System.out.println("Spartan adaugat la lista de inamici. Dimensiune lista: " + enemies.size());
    }

    public void addNeptun(int x, int y, int width, int height, int speed, int moveRange) {
        Neptun neptun = new Neptun(null, x, y, width, height, speed, moveRange);
        neptun.setSprites(neptunIdleSprites, neptunWalkSprites, neptunAttackSprites, neptunAbilitySprites,
                neptunDeathSprites, neptunHitSprites);
        enemies.add(neptun);
        System.out.println("Neptun adaugat la lista de inamici. Dimensiune lista: " + enemies.size());
    }

    public void addWerewolf(int x, int y, int width, int height, int speed, int moveRange) {
        Werewolf werewolf = new Werewolf(null, x, y, width, height, speed, moveRange);
        werewolf.setSprites(werewolfIdleSprites, werewolfWalkSprites, werewolfAttackSprites,
                werewolfDeathSprites, werewolfHitSprites);
        enemies.add(werewolf);
        System.out.println("Werewolf adaugat la lista de inamici. Dimensiune lista: " + enemies.size());
    }

    public void addSiren(int x, int y, int width, int height, int speed, int moveRange) {
        Siren siren = new Siren(null, x, y, width, height, speed, moveRange);
        siren.setSprites(sirenIdleSprites, sirenWalkSprites, sirenAttackSprites,
                sirenDeathSprites, sirenHitSprites);
        enemies.add(siren);
        System.out.println("Siren adaugat la lista de inamici. Dimensiune lista: " + enemies.size());
    }

    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }

    public void update()
    {
//            System.out.println("Updating " + enemies.size() + " enemies");
            for (Enemy enemy : enemies) {
//                System.out.println("Enemy type: " + enemy.getClass().getName());
                enemy.update();
            }
    }



    public void draw(Graphics2D g2, int offsetX) {
        for (Enemy enemy : enemies) {
            enemy.draw(g2, offsetX);
        }

    }
    public void drawStationary(Graphics2D g2, int offsetX) {
        for (Enemy enemy : enemies) {
            enemy.drawAbsolute(g2);
        }
    }


    public List<Enemy> getEnemies() {
        return enemies;
    }

    public void checkGroundCollisions(int groundLevel) {
        for (Enemy enemy : enemies) {
            enemy.checkGroundCollision(groundLevel);
        }
    }
}