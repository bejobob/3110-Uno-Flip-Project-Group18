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
        String[] a = e.getActionCommand().split(" ");
        switch(a[0]){
            case "DRAW":
                break;
            case "UNO":
                break;
            case "NEXT":
                break;
            case "PLAY":


        }

    }
}
