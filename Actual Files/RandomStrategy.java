import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;
/**
 * Selects a random playable card, or draws when no card is playable.
 * @author Noah Bruce 101352106
 * @version November 30, 2026
 */
public class RandomStrategy extends Strategy {
    public RandomStrategy(Table table) { super(table); }

    @Override
    public int pickCardToPlay(ArrayList<Card> hand) {
        ArrayList<Integer> playable = new ArrayList<>();
        for (int i = 0; i < hand.size(); i++) {
            if (hand.get(i).isPlayableOn(table.getTopCard())) playable.add(i);
        }
        return playable.isEmpty() ? -1 : playable.get(ThreadLocalRandom.current().nextInt(playable.size()));
    }
}
