import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

/**
 * CREDIT FOR WORLDVIEW ORIGINAL SOURCE CODE GOES TO CORNELL CS2110 SPRING 2025 DISCUSSION 12.
 * This includes grid lines, constructor, and original positions and configuration
 * of the "walker" or person drawn in hangman. I modified most of the code and made it so
 * different parts of the body and gallows appear as the player loses lives.
 */
public class WorldView extends JComponent {

    /**
     * Number of pixels between grid lines (including one of the lines).
     */
    private static final int CELL_SIZE = 40;

    // model state - ideally, would refactor into separate GUI-independent
    // code as part of MVC pattern.
    /**
     * Horizontal walker position (number of cells to the right of the left boundary).
     * Non-negative.
     */
    int walkX;

    /**
     * Vertical walker position (number of cells below the top boundary).  Non-negative.
     */
    int walkY;

    /**
     * Create a new WorldView
     */
    public WorldView() {

        setFocusable(true); // allow keyboard events
        setPreferredSize(new Dimension(300, 300));

        // Use anonymous subclass of MouseAdapter to listen for mouse events.
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                requestFocus(); // get keyboard focus when clicked
            }
        });

        // Use anonymous subclass of KeyAdapter to listen for keyboard events.
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                repaint();
            }
        });

    }

    /**
     * WorldView defines its own custom paintComponent() method, which you can modify.
     */

    @Override
    public void paintComponent(Graphics g) {

        super.paintComponent(g);

        int w = getWidth();
        int h = getHeight();
        g.setColor(Color.getHSBColor(0.5f, 0.3f, 0.9f));
        g.clearRect(0, 0, w, h);
        for (int x = 0; x < w; x += CELL_SIZE) {
            g.drawLine(x, 0, x, h);
        }
        for (int y = 0; y < h; y += CELL_SIZE) {
            g.drawLine(0, y, w, y);
        }


        Graphics2D g2 = (Graphics2D) g;
        g2.setStroke(new BasicStroke(6.0f));


        // Compute location of center of walker in pixels
        int cx = walkX * CELL_SIZE + CELL_SIZE / 2;
        int cy = walkY * CELL_SIZE + CELL_SIZE / 2;

        // Draw walker stick figure
        final int s = CELL_SIZE;  // Alias to keep math concise
        //head body arms legs
        g2.setColor(Color.BLUE);
        if (GameData.lives == 10) {
            super.paintComponent(g);
        }
        if (GameData.lives <= 9) {
            g2.fill3DRect((cx - s / 4) - 50, (cy + s / 2) + 100, 150, 100, false);
            repaint();
        }
        if (GameData.lives <= 8) {
            //line up above the head
            g2.drawLine((cx - s / 4) - 50, (cy + s / 2) + 100, (cx - s / 4) - 50, (cy + s / 2) - 188);
            repaint();
        }
        if (GameData.lives <= 7) {
            //line over the top of the head middle
            g2.drawLine((cx - s / 4) - 50, (cy + s / 2) - 188, (cx - s / 6), (cy + s / 2) - 188);

            repaint();
        }
        if (GameData.lives <= 6) {
            //line down to the head
            g2.drawLine((cx - s / 6), (cy + s / 2) - 188, (cx - s / 6), (cy - s / 6) - 150);
            repaint();
        }
        if (GameData.lives <= 5) {
            g2.drawArc((cx - s / 6) - 8, (cy - s / 6) - 150, s, s, 0, 360); // head
            repaint();
        }
        if (GameData.lives <= 4) {
            g2.drawLine(cx + 8, cy - 115, cx + 8, 250);                      // body
            repaint();
        }
        if (GameData.lives <= 3) {
            g2.drawLine((cx - s / 4) - 40, (cy + s / 8) - 30, cx + 8, (cy + s / 8) - 30); //left arm
            repaint();
        }
        if (GameData.lives <= 2) {
            g2.drawLine((cx - s / 4) - 40, (cy + s / 8) - 30, (cx + s / 4) + 40, (cy + s / 8) - 30); //arms
            repaint();
        }
        if (GameData.lives <= 1) {
            g2.drawLine(cx + 8, (cy + s / 4) + 60, (cx - s / 4) - 50, (cy + s / 2) + 100);      // left leg
            repaint();
        }
        if (GameData.lives <= 0) {
            g2.drawLine(cx + 8, (cy + s / 4) + 60, (cx + s / 4) + 50, (cy + s / 2) + 100);// right leg
            repaint();
        }


    }

}
