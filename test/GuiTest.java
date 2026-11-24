import javax.swing.*;

import stuff.Card;
import stuff.UnoFrame;

import java.util.ArrayList;

/**
 * Test file for the UnoFrame file
 *
 * @author Noah Bruce 101352106
 * @version November 14 2026
 */

public class GuiTest {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UnoFrame frame = new UnoFrame();

            frame.setController(e -> {
                String command = e.getActionCommand();

                System.out.println("Clicked: " + command);
                frame.setStatusMessage("Clicked: " + command);
            });

            ArrayList<Card> hand = new ArrayList<>();

            hand.add(new Card(Card.Colour.RED, Card.Type.NUMBER, 5));
            hand.add(new Card(Card.Colour.BLUE, Card.Type.NUMBER, 2));
            hand.add(new Card(Card.Colour.GREEN, Card.Type.SKIP, 0));

            frame.updateCardDisplay(hand);
        });
    }
}