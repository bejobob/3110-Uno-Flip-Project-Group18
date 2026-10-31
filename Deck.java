import java.util.ArrayList;
import java.util.List;

/**
 * Represents a deck of Uno cards.
 * @author Benjamin Kealey 101339153
 * @version October 31 2026
 */
public class Deck{
    private List<Card> cardsInDeck;

    public Deck(){
        cardsInDeck = new ArrayList<>();
        for (Card.Colour colour : Card.Colour.values()){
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
        for (int i = 0; i < 4; i++){
            cardsInDeck.add(new Card(Card.Colour.WILD, Card.Type.WILD, -1)); // adds four wild cards to the deck
            cardsInDeck.add(new Card(Card.Colour.WILD, Card.Type.WILD_DRAW_FOUR, -1)); // adds for wild_draw_four cards to the deck

        }
    }

    public Card drawCard(){
        if (cardsInDeck.isEmpty()){
            throw new IllegalStateException("The deck is empty. Cannot draw a card.");
        }
        return cardsInDeck.remove(cardsInDeck.size() - 1); // removes and returns the last card in the deck
    }
}