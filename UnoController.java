import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class UnoController implements ActionListener {
    Table table;

    // To give access to the GUI (including the colour dropdown)
    private UnoFrame view;

    public UnoController(Table table){this.table = table;}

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
                if (table.called_uno) {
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
                table.playCard(Integer.parseInt(a[1]), hand.get(Integer.parseInt(a[1])).getColour());

        }
    }
}
