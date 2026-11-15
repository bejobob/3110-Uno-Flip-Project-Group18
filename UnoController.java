import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class UnoController implements ActionListener {
    Table table;
    public UnoController(Table table){this.table = table;}

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        String[] a = e.getActionCommand().split(" ");
        ArrayList<Card> hand = new ArrayList<>(table.getCurrentPlayer().getHand());
        switch(a[0]){
            case "DRAW":
                System.out.println("draw");
                break;
            case "UNO":
                break;
            case "NEXT":
                break;
            case "PLAY":
                table.playCard(Integer.parseInt(a[1]), hand.get(Integer.parseInt(a[1])).getColour());
        }
    }
}
