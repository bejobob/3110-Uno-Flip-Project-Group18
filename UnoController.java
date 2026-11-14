import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class UnoController implements ActionListener {
    Table table;
    public UnoController(Table table){
        this.table = table;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // we need to get the card that was clicked on,
        // then I think we want to make a "play" button appear
        // then call playCard() or whatever

    }
}
