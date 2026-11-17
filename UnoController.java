import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/**
 * The controller for the Uno game
 * @author Justin Sy 101265596
 * @author Benjamin Kealey 101339153
 * @version November 16, 2026
 */
public class UnoController implements ActionListener {
    Table table;

    // To give access to the GUI (including the colour dropdown)
    private UnoFrame view;

    /**
     * Constructor
     * @param table the table/model
     * @param view the view
     */
    public UnoController(Table table, UnoFrame view){
        this.table = table;
        this.view = view;
    }

    /**
     * Called whenever a button is pressed
     * @param e the event to be processed
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        String[] a = e.getActionCommand().split(" ");
        ArrayList<Card> hand = new ArrayList<>(table.getCurrentPlayer().getHand());
        switch(a[0]){
            case "DRAW":
                table.drawForTurn();
                break;
            case "UNO":
                if (table.callUno() ) {
                    System.out.println("UNO!");
                }
                else {
                    System.out.println("Cannot call UNO right now!");
                }
                break;
            case "NEXT":
                if (table.isGameOver()) {
                    System.out.println("Game Over!");
                }
                else if (table.isRoundOver()) {
                    table.startNextRound();
                    System.out.println("Starting next round...");
                }
                else {
                    System.out.println("Round still in progress...");
                }
                break;
            case "PLAY":
                //table.playCard(Integer.parseInt(a[1]), hand.get(Integer.parseInt(a[1])).getColour());

                int index = Integer.parseInt(a[1]);

                Card selectedCard = table.getCurrentPlayer().getHand().get(index);
                Card.Colour chosenColour = selectedCard.getColour();

                // Check to see if played card is a WILD card
                if (selectedCard.getType() == Card.Type.WILD ||
                    selectedCard.getType() == Card.Type.WILD_DRAW_TWO) {
                    chosenColour = view.chooseWildColour();

                    if (chosenColour == null) {
                        break;
                    }
                }
                System.out.println("Playing: " + selectedCard
                        + " | Chosen colour: " + chosenColour);
                table.playCard(index, selectedCard.getColour(), chosenColour);
                break;
        }
    }
}
