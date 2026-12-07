import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.nio.file.Paths;

/**
 * The controller for the Uno game
 * @author Justin Sy 101265596
 * @author Noah Bruce 101352106
 * @author Benjamin Kealey 101339153
 * @version November 30, 2026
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
        String[] a = e.getActionCommand().split(" ");
        switch(a[0]){
            case "AI_TURN":
                table.playAITurn();
                break;
            case "DRAW":
                table.drawForTurn();
                break;
            case "UNO":
                if (table.callUno() ) {
                    System.out.println("UNO!");
                }
                else {
                    JOptionPane.showMessageDialog(view, "You can only call UNO when you have 2 cards remaining!",
                            "Invalid action",
                            JOptionPane.WARNING_MESSAGE);
                }
                break;
            case "NEXT":
                if (table.isGameOver()) {
                    JOptionPane.showMessageDialog(view, "Game Over!", "Game Over",
                            JOptionPane.INFORMATION_MESSAGE);
                }
                else if (table.isRoundOver()) {
                    table.startNextRound();
                    System.out.println("Starting next round...");
                }
                else {
                    JOptionPane.showMessageDialog(view, "Round still in progress...",
                            "Invalid Action",
                            JOptionPane.WARNING_MESSAGE);
                }
                break;
            case "PLAY":
                //table.playCard(Integer.parseInt(a[1]), hand.get(Integer.parseInt(a[1])).getColour());
                int index = Integer.parseInt(a[1]);
                Card selectedCard = table.getCurrentPlayer().getHand().get(index);
                Face.Colour chosenColour = selectedCard.getColour();

                // Check to see if played card is a WILD card
                if (selectedCard.getType() == Face.Type.WILD ||
                        selectedCard.getType() == Face.Type.WILD_DRAW_TWO ||
                        selectedCard.getType() == Face.Type.DRAW_COLOUR) {
                    chosenColour = view.chooseWildColour();

                    if (chosenColour == null) {
                        break;
                    }
                }
                System.out.println("Playing: " + selectedCard
                        + " | Chosen colour: " + chosenColour);
                table.playCard(index, selectedCard.getColour(), chosenColour);
                break;
            case "SAVE":
                break;
            case "LOAD":
                break;
            case "UNDO":
                break;
            case "REDO":
                break;
            case "NEW_GAME":
                break;
            
        }
    }

    /**
     * Passes the selected starting Wild card colour to the model
     *
     * @param colour the colour selected by the player
     * */
    public void setStartingWildColour(Face.Colour colour) {
        table.setStartingWildColour(colour);
    }
}
