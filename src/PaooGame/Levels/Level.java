package PaooGame.Levels;

import PaooGame.entitati.Entity;
import PaooGame.entitati.Player;
import java.awt.Graphics2D;

public interface Level {
    void loadLevel();
    void draw(Graphics2D g2, int playerOffsetX);
    void update();
    int getGroundY();
    void checkPlayerPosition(Player player);

}