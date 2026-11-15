import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class UnoController implements ActionListener {
    Table table;
    public UnoController(Table table){
        this.table = table;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        String command = e.getActionCommand();

        switch (command){
            case "play":
                // a card was played
                /*
                * if (table.validateCard() -> how to get card
                * then table.playCard()
                * */
                break;
            case "uno":
                //do stuff
                break;
            case "draw":
                //do stuff
                break;
            case "yellow":
                break;
            case "green":
                break;
            case "red":
                break;
            case "blue":
                break;
        }
    }
}