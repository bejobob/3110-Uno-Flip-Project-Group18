import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.lang.classfile.instruction.SwitchCase;

public class UnoController implements ActionListener {
    Table table;
    public UnoController(Table table){
        this.table = table;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String[] command = e.getActionCommand().split(" ");

        switch (command[0]){
            case "PLAY":

                break;
            case "DRAW":
                // other stuff
                break;
            case "UNO":
                //
                break;
        }

    }
}
