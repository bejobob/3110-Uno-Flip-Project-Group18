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