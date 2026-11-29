import java.util.ArrayList;

public class StrategyOne extends Strategy {
    Table table;
    public StrategyOne(Table table){
        super(table);
    }

    public int pickCardToPlay(ArrayList<Card> hand){
        ArrayList<Card> playableCards = new ArrayList<>();
        int indexToPlay = 0;
        for (Card card: hand) {
            if (card.isPlayableOn(table.getTopCard())) {
                playableCards.add(card);
            }
        }
            if (playableCards.isEmpty()) return -1; // we need to draw a card: there are no playable cards in our hand

            // if winning card exists -> how to check this??
            if (false){

            }
            // if next player has 2-3 cards, play action card
            else if (table.getNextPlayer().getHand().size() < 3){
                for (Card card : playableCards){
                    if (card.getType().getOffensiveScore() > playableCards.get(indexToPlay).getType().getOffensiveScore()){
                        indexToPlay = playableCards.indexOf(card);
                    }
                }
                return indexToPlay;
            }
            else { // if there's nothing important to do right now
                for (Card card : playableCards){
                    if (card.getType().getValue() > playableCards.get(indexToPlay).getType().getValue()){
                        indexToPlay = playableCards.indexOf(card);
                    }
                }
                return indexToPlay;
            }

        return -1;
    }
}
/*
if no legal cards: draw
if a winning move exists: play this card
if the next player has 2-3 cards or less: play this particular action card
otherwise: play these cards (number card, etc.)
if playing a wild card, choose the most common remaining number
*/