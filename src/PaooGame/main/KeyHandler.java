package PaooGame.main;

import PaooGame.entitati.Player;
import PaooGame.entitati.Player;
import PaooGame.Levels.LevelManager;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener {

    GamePanel gp;
    public Player Adonis;
    public LevelManager levelManager;

    public boolean upPressed, downPressed, leftPressed, rightPressed;
    public boolean attackPressed, stoneAbilityPressed;

    public KeyHandler(GamePanel gp)
    {

        this.gp=gp;
//        levelManager = new LevelManager(null);
//        Adonis = new Player(gp, this);
//        levelManager.setPlayer(Adonis);
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
//-----------------------Navigare intre Nivele debugg/develop-----------------------
        if (code == KeyEvent.VK_F1) {
            gp.levelManager.goToLevel(0);
            System.out.println("Setat nivelul: Casa (0)");
        }
        if (code == KeyEvent.VK_F2) {
            gp.levelManager.goToLevel(1);
            System.out.println("Setat nivelul: Sat (1)");
        }
        if (code == KeyEvent.VK_F3) {
            gp.levelManager.goToLevel(2);
            System.out.println("Setat nivelul: Arena (2)");
        }
        if (code == KeyEvent.VK_F3) {
            gp.levelManager.goToLevel(3);
            System.out.println("Setat nivelul: Forest(3)");
        }
        if (code == KeyEvent.VK_F5) {
            gp.levelManager.goToLevel(4);
            System.out.println("Setat nivelul: Beach(3)");
        }
        if (code == KeyEvent.VK_F6) {
            gp.levelManager.goToLevel(5);
            System.out.println("Setat nivelul: Ocean(4)");
        }

//------------------------Controale Meniu principal ----------------------------------
        if (gp.gameState == gp.Start) {
            if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) {
                gp.ui.commandNr--;
                if (gp.ui.commandNr < 0) {
                    gp.ui.commandNr = 3;
                }
            }
            if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) {
                gp.ui.commandNr++;
                if (gp.ui.commandNr > 3) {
                    gp.ui.commandNr = 0;
                }
            }
            if (code == KeyEvent.VK_ENTER) {
                if (gp.ui.commandNr == 0) {
                    gp.playSound(0);
                    gp.gameState = gp.Play;

                }
                if (gp.ui.commandNr == 1) {
                    SaveLoad.PlayerData loadedData = SaveLoad.loadLastPlayerData();
                    if (loadedData != null) {
                        gp.Adonis.setHp(loadedData.currentHealth);
                        gp.Adonis.setScore(loadedData.score);
                        gp.levelManager.goToLevel(loadedData.currentLevel);

                        System.out.println("Ultimele informații încărcate: " +
                                "HP: " + loadedData.currentHealth +
                                ", Score: " + loadedData.score +
                                ", Level: " + loadedData.currentLevel);
                    } else {
                        System.out.println("Nu există date salvate.");
                    }
                    gp.playSound(0);
                    gp.gameState = gp.Play;
                }
                if (gp.ui.commandNr == 2) {
                    gp.playSound(0);
                    gp.gameState = gp.LeaderBoard;
                }
                if (gp.ui.commandNr == 3) {
                    gp.playSound(0);
                    System.exit(0);
                }
            }
        }

//------------------------Controale Gameplay -----------------------------------------
        if (gp.gameState == gp.Play) {
            if (code == KeyEvent.VK_W) {
                upPressed = true;
            }
            if (code == KeyEvent.VK_A) {
                leftPressed = true;
            }
            if (code == KeyEvent.VK_D) {
                rightPressed = true;
            }
            if (code == KeyEvent.VK_S) {
                downPressed = true;
            }
            if (code == KeyEvent.VK_ESCAPE) {
                System.out.println("ESC pressed. Current state: " + gp.gameState);

                if (gp.gameState == gp.Play) {
                    gp.gameState = gp.Pause;
                    gp.ui.FadeIN = true;
                    gp.ui.pauseFade = 0;
                    System.out.println("Now Paused.");
                } else if (gp.gameState == gp.Pause) {
                    gp.gameState = gp.Play;
                    System.out.println("Now Playing.");
                }
            }

        }
        if (code == KeyEvent.VK_J) {
            attackPressed = true;

        }
        if (code == KeyEvent.VK_K) {
            stoneAbilityPressed = true;
        }

//------------------------Controale Pauza -----------------------------

        if (gp.gameState == gp.Pause) {
            if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) {
                gp.ui.commandNr--;
                if (gp.ui.commandNr < 0) {
                    gp.ui.commandNr = 2;
                }
            }
            if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) {
                gp.ui.commandNr++;
                if (gp.ui.commandNr > 2) {
                    gp.ui.commandNr = 0;
                }
            }
            if (code == KeyEvent.VK_ENTER) {
                if (gp.ui.commandNr == 0) {
                    gp.playSound(0);
                    gp.gameState = gp.Play;

                }
                if (gp.ui.commandNr == 1) {
                    gp.playSound(0);
                    gp.gameState = gp.Start;

                }
                if (gp.ui.commandNr == 2) {
                    SaveLoad.savePlayer(gp.Adonis, gp.levelManager.getCurrentLevelIndex());
                    gp.playSound(0);
                    System.exit(0);
                }
            }
        }
//----------------------------Controale LeaderBoard---------------------------
        if (gp.gameState == gp.LeaderBoard) {
            if (code == KeyEvent.VK_ESCAPE) {
                gp.gameState = gp.Start;
            }
        }
//----------------------------Controale DeathScreen----------------------------
        if (gp.gameState == gp.Death) {
            if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) {
                gp.ui.commandNr--;
                if (gp.ui.commandNr < 0) {
                gp.ui.commandNr = 1;
                }
            }
            if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) {
                gp.ui.commandNr++;
                if (gp.ui.commandNr > 1) {
                    gp.ui.commandNr = 0;
                }
            }
            if (code == KeyEvent.VK_ENTER) {
                if (gp.ui.commandNr == 0) {
                    gp.playSound(0);
                    gp.gameState = gp.Play;

                }
                if (gp.ui.commandNr == 1) {
                    gp.playSound(0);
                    gp.gameState = gp.Start;

                }
            }
        }
    }





    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_W) {
            upPressed = false;
        }
        if (code == KeyEvent.VK_A) {
            leftPressed = false;
        }
        if (code == KeyEvent.VK_D) {
            rightPressed = false;
        }
        if (code == KeyEvent.VK_S) {
            downPressed = false;
        }
        if (code == KeyEvent.VK_J) {
            attackPressed = false;
        }
        if (code == KeyEvent.VK_K) {
            stoneAbilityPressed = false;
        }
    }
}
