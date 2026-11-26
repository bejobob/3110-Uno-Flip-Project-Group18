import java.util.List;
import java.util.ArrayList;

public class AIPlayer extends Player{
    private String name;
    private int turnOrder;
    private List<Card> hand;
    private int points;
    private Strategy strat;

    public AIPlayer(String name, int turnOrder, Strategy strat){
        super(name, turnOrder);
        this.strat = strat;
    }

    public Card playCard(){
        return hand.remove(strat.pickCardToPlay((ArrayList<Card>)hand));
    }



}
