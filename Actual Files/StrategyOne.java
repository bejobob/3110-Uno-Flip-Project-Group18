import java.util.ArrayList;

/**
 * 
 * StrategyOne
 * A strategy for AI Players that involves playing the best card available. It uses a ranking system based on the current
 * situation and the final score values of the cards
 * @author Benjamin Kealey 101339153
 * @version December 10, 2026
 */
public class StrategyOne extends Strategy{
    public StrategyOne(Table table){
        super(table);
    }

    public int pickCardToPlay(ArrayList<Card> hand){
        ArrayList<Card> playableCards = new ArrayList<>();
        int indexToPlay = 0;
        for (Card card: hand) {
            if (card.isPlayableOn(table.getTopCard())) {
                System.out.println("Adding card to playable cards: " + card);
                playableCards.add(card);
            }
        }
        if (playableCards.isEmpty()){
            System.out.println("Drawing card: no playable cards in hand.");
            return -1; // we need to draw a card: there are no playable cards in our hand
        }

        // if winning card exists -> how to check this??
        
            // if next player has 2-3 cards, play action card
        if (table.getNextPlayer().getHand().size() < 3){
            for (Card card : playableCards){
                if (card.getType().getOffensiveScore() > playableCards.get(indexToPlay).getType().getOffensiveScore()){
                    indexToPlay = playableCards.indexOf(card);
                }
            }
            indexToPlay = hand.indexOf(playableCards.get(indexToPlay));
            System.out.println("Playing card: " + hand.get(indexToPlay));
        
            return indexToPlay;
        }
        else { // if there's nothing important to do right now
            for (Card card : playableCards){
                if (card.getType().getValue() > playableCards.get(indexToPlay).getType().getValue()){
                    indexToPlay = playableCards.indexOf(card);
                }
            }
            indexToPlay = hand.indexOf(playableCards.get(indexToPlay));
            System.out.println("Playing card: " + hand.get(indexToPlay));
            return indexToPlay;
        }
    }

}