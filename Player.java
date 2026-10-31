import java.util.List;
import java.util.ArrayList;

/**
 * Represents a player in the Uno game.
 * @author Benjamin Kealey 101339153
 * @version October 31 2026
 */

public class Player {
    private String name;
    private int turnOrder;
    private List<Card> hand;

    public Player(String name, int turnOrder) {
        this.name = name;
        this.turnOrder = turnOrder;
        this.hand = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public int getTurn(){
        return turnOrder;
    }

    public void printHand() {
        System.out.println(name + "'s hand:");
        for (Card card : hand) {
            System.out.println(card);
        }
    }
}
