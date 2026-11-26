import java.util.List;
import java.util.ArrayList;

public abstract class Strategy {
    Table table;
    public Strategy(Table table){
        this.table = table;
    }

    public abstract int pickCardToPlay(ArrayList<Card> hand);
}
