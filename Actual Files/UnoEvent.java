import java.util.EventObject;
import java.util.List;

public class UnoEvent extends EventObject {
    private List<Player> players;
    private Player currentPlayer;

    private Card topCard;

    private boolean flipped = false;
    private boolean gameOver = false;
    private boolean roundOver;

    /**
     * Constructs a prototypical Event.
     *
     * @param source the object on which the Event initially occurred
     * @throws IllegalArgumentException if source is null
     */
    public UnoEvent(Object source, Player currentPlayer, List<Player> players, Card topCard,
                    boolean flipped, boolean roundOver, boolean gameOver) {

        super(source);

        this.players = players;
        this.currentPlayer = currentPlayer;

        this.topCard = topCard;

        this.flipped = flipped;
        this.roundOver = roundOver;
        this.gameOver = gameOver;

    }

    public List<Player> getPlayers() {
        return players;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public Card getTopCard() {
        return topCard;
    }

    public boolean isFlipped() {
        return flipped;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isRoundOver() {
        return roundOver;
    }
}
