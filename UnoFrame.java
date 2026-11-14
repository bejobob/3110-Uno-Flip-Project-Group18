import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class UnoFrame extends JFrame implements UnoView{
    private List<JButton> cardsList; // these will be all the cards in the player's hand
    private JButton drawCard; // press this to draw a card and pass the turn to the next player
    private JButton playCard; // this will play the selected card and pass the turn to the next player
    private final Dimension cardDimension = new Dimension(200, 280);
    Table model;

    public  UnoFrame(){
        super("Uno Flip");
        this.cardsList = new ArrayList<>();
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setExtendedState(MAXIMIZED_BOTH);

        JPanel cards = new JPanel();
        JPanel topPanel = new JPanel();

        cards.setLayout(new BoxLayout(cards, BoxLayout.X_AXIS));
        JButton play = new JButton("Next Player");
        this.add(play, BorderLayout.WEST);

        this.add(cards, BorderLayout.CENTER);
        this.add(new JLabel("Your Cards"), BorderLayout.NORTH);


        this.setVisible((true));
    }

    public void handleStatusUpdate(Table table, int card){}
    public void updateCardDisplay(ArrayList<Card> hand){
        cardsList.clear();
        for (Card card : hand){
            cardsList.add(formatButton(card));
        }
    }

    private JButton formatButton(Card card){
        JButton button = new JButton();
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBackground(card.getAWTColour());
        button.setPreferredSize(new Dimension(300, 420));
        button.setMaximumSize(new Dimension(100, 420));
        return button;
    }
    public void main(){

    }
}