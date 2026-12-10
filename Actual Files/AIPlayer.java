/**
 * 
 * AIPlayer
 * A type of player. The only difference is that the card to be played is selected by a Strategy.
 * @author Benjamin Kealey 101339153
 * @version December 10, 2026
 */
public class AIPlayer extends Player{
    private final Strategy strat;

    public AIPlayer(String name, int turnOrder, Strategy strat){
        super(name, turnOrder);
        this.strat = strat;
    }

    public Strategy getStrategy() {
        return strat;
    }
}