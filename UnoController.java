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
        switch (source.toString()){
            case "thing":
                //stuff
                break;
            case "other thing":
                // other stuff
                break;
        }
    }
}
