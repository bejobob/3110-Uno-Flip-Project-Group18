import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

/**
 * Represents a deck of Uno cards. Manages both Draw and Discard piles.
 * @author Benjamin Kealey 101339153, Jayden Lin 101342813
 * @version October 31 2026
 */
public class Deck{
    private List<Card> cardsInDeck;
    private List<Card> discardedCards;

    public Deck(){
        cardsInDeck = new ArrayList<>();
        discardedCards = new ArrayList<>();

        for (Card.Colour colour : Card.Colour.values()){

            // if colour is WILD then generate wild cards instead
            if(colour == Card.Colour.WILD) {
                for (int i = 0; i < 4; i++){
                    cardsInDeck.add(new Card(Card.Colour.WILD, Card.Type.WILD, -1)); // adds four wild cards to the deck
                    cardsInDeck.add(new Card(Card.Colour.WILD, Card.Type.WILD_DRAW_FOUR, -1)); // adds for wild_draw_four cards to the deck

                }
            }
            else {
                cardsInDeck.add(new Card(colour, Card.Type.NUMBER, 0)); // adds one 0 of each colour to the deck
                for (int i = 1; i <= 9; i++){
                    cardsInDeck.add(new Card(colour, Card.Type.NUMBER, i));
                    cardsInDeck.add(new Card(colour, Card.Type.NUMBER, i)); // adds two of each number from 1 to 9 of each colour to the deck
                }
                for (int i = 0; i < 2; i++){
                    cardsInDeck.add(new Card(colour, Card.Type.SKIP, -1));
                    cardsInDeck.add(new Card(colour, Card.Type.REVERSE, -1));
                    cardsInDeck.add(new Card(colour, Card.Type.DRAW_TWO, -1)); // adds two action cards of each type and colour to the deck
                }
            }
        }

        shuffle();
    }

    public Card drawCard(){
        if (cardsInDeck.isEmpty()){
            if(reshuffleDeck(discardedCards)) {
                System.out.println("Shuffling cards...");
            } else {
                System.out.println("Can't reshuffle! No cards in Draw or Discard.");
            }
        }

        return cardsInDeck.removeLast(); // removes and returns the last card in the deck
    }

    public void discardCard(Card card) {
        if (card != null) {
            discardedCards.add(card);
        }
    }

    public boolean reshuffleDeck(List<Card> discardedCards) {
        if (discardedCards.size() <= 1) {
            return false;
        }

        Card topCard = discardedCards.removeLast(); // keep top card for reshuffle

        cardsInDeck.addAll(discardedCards);

        discardedCards.clear();
        discardedCards.add(topCard);

        shuffle();
        return true;
    }

    public int getSize() {
        return cardsInDeck.size();
    }

    public void shuffle() {
        Collections.shuffle(cardsInDeck);
    }

    public List<Card> getDiscard() {
        return discardedCards;
    }

    public void forceTopCard(Card.Type type) {
        for (int i = 0; i < cardsInDeck.size(); i++) {
            if (cardsInDeck.get(i).getType() == type) {
                Card card = cardsInDeck.remove(i);
                cardsInDeck.add(card);
                return;
            }
        }
    }

    static void main() {
        Deck deck = new Deck();

        System.out.println("Initial deck size: " + deck.getSize());


        Card card = deck.drawCard();
        deck.discardCard(card);


        System.out.println("After a draw: " + deck.getSize());

        // Draw and discard the remaining 107 cards
        for (int i = 0; i < 107; i++) {
            card = deck.drawCard();
            deck.discardCard(card);
        }

        System.out.println("After 108 draws: " + deck.getSize());

        // trigger reshuffle
        card = deck.drawCard();

        System.out.println("Card drawn after reshuffling: " + card);
        System.out.println("Deck size after reshuffling: " + deck.getSize()); // should be 106, bc top card is in discard
    }


}