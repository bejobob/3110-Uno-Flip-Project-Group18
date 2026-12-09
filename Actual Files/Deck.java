import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

/**
 * Represents a deck of Uno cards. Manages both Draw and Discard piles.
 * @author Benjamin Kealey 101339153,
 * Jayden Lin 101342813
 * @version November 16 2026
 */
public class Deck implements Serializable{
    private List<Card> cardsInDeck;
    private List<Card> discardedCards;

    /**
     * Constructor for the Deck() class
     */
    public Deck() {
        cardsInDeck = new ArrayList<>();
        discardedCards = new ArrayList<>();

        for (Face.Colour colour : new Face.Colour[]{Face.Colour.RED, Face.Colour.YELLOW, Face.Colour.GREEN, Face.Colour.BLUE, Face.Colour.WILD}) {

            // if colour is WILD then generate wild cards instead
            if(colour == Face.Colour.WILD) {
                for (int i = 0; i < 4; i++){
                    cardsInDeck.add(new Card(new Face(colour, Face.Type.WILD, -1), new Face(colour, Face.Type.WILD, -1))); // adds four wild cards to the deck
                    cardsInDeck.add(new Card(new Face(colour, Face.Type.WILD_DRAW_TWO, -1), new Face(colour, Face.Type.DRAW_COLOUR, -1))); // adds four wild_draw_four cards to the deck
                }
            }
            else {
                cardsInDeck.add(new Card(new Face(colour, Face.Type.NUMBER, 0), new Face(Face.getOtherColour(colour), Face.Type.NUMBER, 0))); // adds one 0 of each colour to the deck
                for (int i = 1; i <= 9; i++){
                    cardsInDeck.add(new Card(new Face(colour, Face.Type.NUMBER, i), new Face(Face.getOtherColour(colour), Face.Type.NUMBER, i)));
                    cardsInDeck.add(new Card(new Face(colour, Face.Type.NUMBER, i), new Face(Face.getOtherColour(colour), Face.Type.NUMBER, i))); // adds two of each number from 1 to 9 of each colour to the deck
                }
                for (int i = 0; i < 2; i++){
                    cardsInDeck.add(new Card(new Face(colour, Face.Type.SKIP, -1), new Face(Face.getOtherColour(colour), Face.Type.SKIP_ALL, -1)));
                    cardsInDeck.add(new Card(new Face(colour, Face.Type.DRAW_ONE, -1), new Face(Face.getOtherColour(colour), Face.Type.DRAW_FIVE, -1)));
                    cardsInDeck.add(new Card(new Face(colour, Face.Type.REVERSE, -1), new Face(Face.getOtherColour(colour), Face.Type.REVERSE, -1))); // adds two action cards of each type and colour to the deck
                    cardsInDeck.add(new Card(new Face(colour, Face.Type.FLIP, -1), new Face(Face.getOtherColour(colour), Face.Type.FLIP, -1))); // adds two action cards of each type and colour to the deck
                }
            }
        }
        shuffle();
    }

    /**
     * Draws the top card of this deck
     * @return a Card, the top card of this deck
     */
    public Card drawCard(){
        if (cardsInDeck.isEmpty()){
            if(reshuffleDeck(discardedCards)) {
                System.out.println("Shuffling cards...");
            } else {
                System.out.println("Can't reshuffle! No cards in Draw or Discard.");
                return null;
            }
        }

        return cardsInDeck.removeLast(); // removes and returns the last card in the deck
    }

    /**
     * Adds a card to the discard pile
     * @param card the card to be added to the discard pile
     */
    public void discardCard(Card card) {
        if (card != null) {
            discardedCards.add(card);
        }
    }

    /**
     * Takes the discard pile and reshuffles it into this deck
     * @param discardedCards the list of cards: the discard pile
     * @return A randomly ordered deck of cards
     */
    public boolean reshuffleDeck(List<Card> discardedCards) {
        if (discardedCards.size() <= 1) {
            return false;
        }

        Card topCard = discardedCards.removeLast(); // keep top card for reshuffle

        // Reset wild cards to their original colour
        for (Card card : discardedCards) {
            if (card.getNormalFace().getType() == Face.Type.WILD ||
                    card.getNormalFace().getType() == Face.Type.WILD_DRAW_TWO) {
                card.setColour(Face.Colour.WILD);
            }
        }

        cardsInDeck.addAll(discardedCards);

        discardedCards.clear();
        discardedCards.add(topCard);

        shuffle();
        return true;
    }

    /**
     * Gets the number of cards in the deck
     * @return an int, the number of cards in the deck
     */
    public int getSize() {
        return cardsInDeck.size();
    }

    /**
     * Reorders the cards in the deck. This is different from reshuffleDeck() in that it does not take the discard
     * pile and reorder it into the deck. This takes the cards already in the deck and reorders them.
     *
     */
    public void shuffle() {
        Collections.shuffle(cardsInDeck);
    }

    public void flipDeck(){
        for (Card card : cardsInDeck) {
            card.flipCard();
        }
        Collections.reverse(cardsInDeck);
        for (Card card : discardedCards) {
            card.flipCard();
        }
        Collections.reverse(discardedCards);
    }

    /**
     * Gets the discard pile
     * @return a List of cards: the discard pile
     */
    public List<Card> getDiscard() {
        return discardedCards;
    }

    public List<Card> getCardsInDeck(Card card){
        return cardsInDeck;
    }


    /**
     * A function useful for testing. It forces a specific card to the top of the deck, guarenteeing that it will
     * be drawn next.
     * @param type The type of card you want to draw
     */
    public void forceTopCard(Face.Type type) {
        for (int i = 0; i < cardsInDeck.size(); i++) {
            if (cardsInDeck.get(i).getType() == type) {
                Card card = cardsInDeck.remove(i);
                cardsInDeck.add(card);
                return;
            }
        }
    }

    public List<Card> getCardsInDeck(){
        return this.cardsInDeck;
    }
}