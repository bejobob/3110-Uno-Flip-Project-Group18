import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class UnoFrame extends JFrame implements UnoView{
    private List<JButton> cards; // these will be all the cards in the player's hand
    private JButton drawCard; // press this to draw a card and pass the turn to the next player
    private JButton playCard; // this will play the selected card and pass the turn to the next player
    Table model;

    public  UnoFrame(){
        super("Uno Flip");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(800, 600);

    }


    public void handleStatusUpdate(Table table, int card){}


    public static void main(String[] args) {new UnoFrame();}
}
