import java.lang.reflect.Array;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;


/**
 * Main class for an UNO game. This class is responsible for managing the state of the game (players, cards, turns).
 * It also manages the deck and dealing
 * @author Benjamin Kealey 101339153, Jayden Lin 101342813, Justin Sy 101265596
 * @version October 31 2026
 */

public class Table{
    private List<UnoView> views = new ArrayList<>();

    private List<Player> players;
    private Deck deck;
    private int playerCount;
    private int direction; // used to move on to the next player. 1 is clockwise, -1 is counter-clockwise
    private Player currentPlayer;

    String lastTurn;

    final int INITIAL_CARDS = 7;
    final int WINNING_SCORE = 500;

    boolean called_uno;

    public Table(int playerCount){
        this.players = new ArrayList<>();
        this.playerCount = playerCount;
        called_uno = false;
        for (int i = 0; i < playerCount; i++) {
            players.add(new Player(Integer.toString(i), i));
        }
        init();
    }

    public void init(){
        deck = new Deck();
        direction = 1;

        for (Player player : players){
            player.clearHand();
            for (int i = 0; i < INITIAL_CARDS; i++){
                player.addCardToHand(deck.drawCard()); // you start with 7 cards in UNO
            }
        }

//        deck.forceTopCard(Card.Type.NUMBER);
        deck.discardCard(deck.drawCard()); // place the first card on the discard pile
        currentPlayer = players.getFirst(); // the first player is the starting player

        if (deck.getDiscard().getLast().getType() == Card.Type.DRAW_ONE || deck.getDiscard().getLast().getType() == Card.Type.REVERSE || deck.getDiscard().getLast().getType() == Card.Type.SKIP){
            handleCard(deck.getDiscard().getLast()); // the rules state that if the first card to be turned over is an action card, it still takes effect
        }

        // for if wild_draw_four comes first
        while(deck.getDiscard().getLast().getType() == Card.Type.WILD_DRAW_TWO) {
            deck.discardCard(deck.drawCard());
            if (deck.getDiscard().getLast().getType() != Card.Type.WILD_DRAW_TWO){
                deck.reshuffleDeck(deck.getDiscard());
            }
        }
        lastTurn = "";
    }

    private void advanceTurn() {
        currentPlayer = players.get(Math.floorMod(currentPlayer.getTurn() + direction, playerCount));

        called_uno = false;
    }

    public boolean callUno() {
        if (isRoundOver() || isGameOver()) {
            return false;
        }

        if (currentPlayer.getHand().size() != 2) {
            return false;
        }

        called_uno = true;

        notifyViews();

        return true;
    }

    public void drawForTurn() {
        if (isRoundOver() || isGameOver()) {
            return;
        }

        drawCards(currentPlayer, 1);
        advanceTurn();

        notifyViews();
    }

    public boolean playCard(int cardIndex, Card.Colour colour, Card.Colour wildColour) {
        if (isRoundOver() || isGameOver()) {
            return false;
        }

        if (cardIndex < 0 ||
                cardIndex >= currentPlayer.getHand().size()) {
            return false;
        }

        Card playedCard = currentPlayer.getHand().get(cardIndex);
        Card topCard = deck.getDiscard().get(deck.getDiscard().size() - 1);

        if (!playedCard.isPlayableOn(topCard)) {
            return false;
        }

        // Wild Cards shouldn't be wild coloured.
        if (playedCard.getType() == Card.Type.WILD || playedCard.getType() == Card.Type.WILD_DRAW_TWO) {

            switch(wildColour) {
                case RED:
                case BLUE:
                case GREEN:
                case YELLOW:
                    playedCard.setColour(wildColour);
                    break;
                default:
                    return false;
            }
        }

        // Remember the player because handleCard() can change currentPlayer.
        Player actingPlayer = currentPlayer;

        deck.discardCard(playedCard);
        actingPlayer.playCard(cardIndex);

        String turnMessage =
                "LAST TURN: " + actingPlayer.getName().toUpperCase() + " PLAYED " + playedCard + ".\n";

        if (actingPlayer.getHand().isEmpty()) {
            handleCard(playedCard);
            countPoints(actingPlayer);
        } else {

            if (actingPlayer.getHand().size() == 1 && !called_uno) {
                drawCards(actingPlayer, 2);
            }

            handleCard(playedCard);
        }

        // Penalty draws currently overwrite lastTurn, so set it afterward.
        lastTurn = turnMessage;
        called_uno = false;

        notifyViews();

        return true;
    }

    private void drawCards(Player player, int numCards) {
        for(int i = 0; i < numCards; i++) {
            Card drawnCard = deck.drawCard();
            player.addCardToHand(drawnCard);
        }

        lastTurn = "LAST TURN: " + player.getName().toUpperCase() + " DREW A CARD.\n";

    }

    public void startNextRound() {
        if (!isRoundOver() || isGameOver()) {
            return;
        }

        called_uno = false;
        init();

        notifyViews();
    }

    public void handleCard(Card card){
        switch (card.getType()){
            case SKIP:
                currentPlayer = players.get(Math.floorMod(currentPlayer.getTurn() + 2 * direction, playerCount));
                break;
            case REVERSE:
                direction *= -1;
                // If there are only 2 players, Reverse acts as a skip
                if (playerCount == 2) {
                    break;
                }

                currentPlayer = players.get(Math.floorMod(currentPlayer.getTurn() + direction, playerCount));
                break;
            case DRAW_ONE: {
                int nextPlayerIndex = Math.floorMod(currentPlayer.getTurn() + direction, playerCount);

                Player nextPlayer = players.get(nextPlayerIndex);

                // Draw one card
                drawCards(nextPlayer, 1);

                // Skip the next players turn and gives turn to player who is allowed
                int followingPlayerIndex = Math.floorMod(nextPlayerIndex + direction, playerCount);
                currentPlayer = players.get(followingPlayerIndex);
                break;
            }
            case WILD:
                currentPlayer = players.get(Math.floorMod(currentPlayer.getTurn() + direction, playerCount));
                break;
            case WILD_DRAW_TWO: {
                int nextPlayerIndex = Math.floorMod(currentPlayer.getTurn() + direction, playerCount);

                Player nextPlayer = players.get(nextPlayerIndex);

                drawCards(nextPlayer, 2);

                int followingPlayerIndex = Math.floorMod(nextPlayerIndex + direction, playerCount);

                currentPlayer = players.get(followingPlayerIndex);

                break;}
            case NUMBER:
                currentPlayer = players.get(Math.floorMod(currentPlayer.getTurn() + direction, playerCount));
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + card.getType());
        }
    }

    /*
    Start game:
        get player count
        deal cards
        set starting player
    
    Turn:
        get action from current player
        validate action
        perform action
        check if player won
        pass turn if game is not over, perform game end if game is over
    
    Game end:
        count points
        establish winner
        ask to play again?
    */

    public boolean isRoundOver(){
        for (Player player : players){
            if (player.getHand().isEmpty()){
                return true;
            }
        }
        return false;
    }

    public boolean isGameOver(){
        for (Player player : players){
            if (player.getPoints() >= WINNING_SCORE){
                return true;
            }
        }
        return false;
    }

    public void addUnoView(UnoView view) {
        views.add(view);
    }

    private void notifyViews() {
        for (UnoView view : views) {
            view.handleStatusUpdate(this, -1);
        }
    }

    public Card.Colour getActiveColour() {
        return deck.getDiscard().getLast().getColour();
    }

    public void countPoints(Player winner){
        int points = 0;
        for (Player player : players){
            if (player != winner){
                for (Card card : player.getHand()){
                    switch (card.getType()){
                        case NUMBER:
                            points += card.getNumber();
                            break;
                        case SKIP:
                            points += 20;
                            break;
                        case REVERSE:
                            points += 20;
                            break;
                        case DRAW_ONE:
                            points += 20;
                            break;
                        case WILD:
                            points += 50;
                            break;
                        case WILD_DRAW_TWO:
                            points += 50;
                            break;
                    }
                }
            }
        }
        winner.addPoint(points);
    }

    public Player getCurrentPlayer(){
        return currentPlayer;
    }

    public Card getTopCard() {
        return deck.getDiscard().getLast();
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

}