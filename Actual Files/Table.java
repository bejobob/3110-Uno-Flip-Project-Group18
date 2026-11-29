import java.lang.reflect.Array;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;


/**
 * Main class for an UNO game. This class is responsible for managing the state of the game (players, cards, turns).
 * It also manages the deck and dealing
 * @author Benjamin Kealey 101339153,
 * @author Jayden Lin 101342813,
 * @author Justin Sy 101265596
 * @version November 16, 2026
 */

public class Table{
    private List<UnoView> views = new ArrayList<>();

    private List<Player> players;
    private Deck deck;
    private int playerCount;
    private int direction; // used to move on to the next player. 1 is clockwise, -1 is counter-clockwise
    private Player currentPlayer;
    private boolean flipped = false;


    final int INITIAL_CARDS = 7;
    final int WINNING_SCORE = 500;

    boolean called_uno;

    /**
     * Constructor
     * @param playerCount the number of players to create around the table
     */
    public Table(int playerCount){
        this.players = new ArrayList<>();
        this.playerCount = playerCount;
        called_uno = false;
        for (int i = 0; i < playerCount; i++) {
            players.add(new Player(Integer.toString(i), i));
        }
        init();
    }

    /**
     * Setup for the table that didn't make sense to place in the constructor
     */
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

        if (deck.getDiscard().getLast().getType() == Face.Type.DRAW_ONE || deck.getDiscard().getLast().getType() == Face.Type.REVERSE || deck.getDiscard().getLast().getType() == Face.Type.SKIP || deck.getDiscard().getLast().getType() == Face.Type.FLIP) {
            handleCard(deck.getDiscard().getLast()); // the rules state that if the first card to be turned over is an action card, it still takes effect
        }

        // for if wild_draw_four comes first
        while(deck.getDiscard().getLast().getType() == Face.Type.WILD_DRAW_TWO) {
            deck.discardCard(deck.drawCard());
            if (deck.getDiscard().getLast().getType() != Face.Type.WILD_DRAW_TWO){
                deck.reshuffleDeck(deck.getDiscard());
            }
        }
    }

    /**
     * Moves the turn on to the next player's
     */
    private void advanceTurn() {
        currentPlayer = players.get(Math.floorMod(currentPlayer.getTurn() + direction, playerCount));

        called_uno = false;
    }

    /**
     * Used when a player calls UNO
     * @return a boolean, true if the method runs successfully, false otherwise
     */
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

    /**
     * Called when a player draws a card on their turn instead of playing one
     */
    public void drawForTurn() {
        if (isRoundOver() || isGameOver()) {
            return;
        }

        drawCards(currentPlayer, 1);
        advanceTurn();

        notifyViews();
    }

    /**
     * Plays a card from the current player's hand
     * @param cardIndex the index in the hand of the current player of the card to be played
     * @param colour the colour of the card being played -> can we remove this??
     * @param wildColour if the card being played is a wild card, this is the colour that the player wishes it to become
     * @return a boolean, true if the method runs successfully, false otherwise
     */
    public boolean playCard(int cardIndex, Face.Colour colour, Face.Colour wildColour) {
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
        if (playedCard.getType() == Face.Type.WILD || playedCard.getType() == Face.Type.WILD_DRAW_TWO || playedCard.getType() == Face.Type.DRAW_COLOUR) {

            switch(wildColour) {
                case RED:
                case BLUE:
                case GREEN:
                case YELLOW:
                case PINK:
                case TEAL:
                case ORANGE:
                case PURPLE:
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
        called_uno = false;

        notifyViews();

        return true;
    }

    /**
     * Draws a given number of cards into the given player's hand
     * @param player the player to whose hand we wish to add cards
     * @param numCards the number of cards we want to add
     */
    private Face.Colour drawCards(Player player, int numCards) {
        Card drawnCard = null;
        for(int i = 0; i < numCards; i++) {
            drawnCard = deck.drawCard();
            player.addCardToHand(drawnCard);
        }
        return drawnCard.getColour();
    }

    /**
     * Starts the next round of the game
     */
    public void startNextRound() {
        if (!isRoundOver() || isGameOver()) {
            return;
        }

        called_uno = false;
        init();

        notifyViews();
    }

    /**
     * Manages the effects of the given card being played. It was too messy to place this in play()
     * @param card the card whose effects we want to handle
     */
    public void handleCard(Card card) {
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
            case FLIP:
                flipped = !flipped;
                deck.flipDeck();
                currentPlayer = players.get(Math.floorMod(currentPlayer.getTurn() + direction, playerCount));
                for (Player player : players) {
                    for (Card c : player.getHand()) {
                        c.flipCard();
                    }
                }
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
                break;
            }
            case NUMBER:
                currentPlayer = players.get(Math.floorMod(currentPlayer.getTurn() + direction, playerCount));
                break;

            case DRAW_FIVE: {
                int nextPlayerIndex = Math.floorMod(currentPlayer.getTurn() + direction, playerCount);

                Player nextPlayer = players.get(nextPlayerIndex);

                drawCards(nextPlayer, 5);

                int followingPlayerIndex = Math.floorMod(nextPlayerIndex + direction, playerCount);

                currentPlayer = players.get(followingPlayerIndex);
                break;
            }
            case SKIP_ALL:
                // we don't need to do anything. By not changing the player index, the current player just gets to go again
                break;
            case DRAW_COLOUR: {
                int nextPlayerIndex = Math.floorMod(currentPlayer.getTurn() + direction, playerCount);
                Face.Colour drawnColour = drawCards(players.get(nextPlayerIndex), 1);
                while (drawnColour != card.getColour()) {
                    drawnColour = drawCards(players.get(nextPlayerIndex), 1);
                }
                int followingPlayerIndex = Math.floorMod(nextPlayerIndex + direction, playerCount);
                currentPlayer = players.get(followingPlayerIndex);
                break;
            }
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

    /**
     * Checks if the round is over
     * @return a boolean, true if the round is over, false otherwise
     */
    public boolean isRoundOver(){
        for (Player player : players){
            if (player.getHand().isEmpty()){
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if the entire game is over
     * @return a boolean, true if the game is over, false otherwise
     */
    public boolean isGameOver(){
        for (Player player : players){
            if (player.getPoints() >= WINNING_SCORE){
                return true;
            }
        }
        return false;
    }

    /**
     * Adds the given view
     * @param view the view to be added
     */
    public void addUnoView(UnoView view) {
        views.add(view);
        view.handleStatusUpdate(createEvent());
    }

    /**
     * Calls status update handling on all views
     */
    private void notifyViews() {
        UnoEvent event = createEvent();

        for (UnoView view : views) {
            view.handleStatusUpdate(event);
        }
    }

    /**
     * Create and return an event with all the parameters needed for UnoEvent
     * @return new UnoEvent
     */
    private UnoEvent createEvent() {
        return new UnoEvent(
                this, currentPlayer, players, getTopCard(),
                flipped, isRoundOver(), isGameOver());
    }

    public Face.Colour getActiveColour() {
        return deck.getDiscard().getLast().getColour();
    }

    public boolean getFlipValue() {
        return flipped;
    }

    /**
     * Counts the points to be given to the victorious player at the end of the round
     * @param winner
     */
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
                        case DRAW_FIVE:
                            points += 20;
                            break;
                        case SKIP_ALL:
                            points += 30;
                            break;
                        case DRAW_COLOUR:
                            points += 60;
                            break;
                        case FLIP:
                            points += 20;
                            break;
                        default:
                            throw new IllegalStateException("Unexpected value: " + card.getType());
                    }
                }
            }
        }
        winner.addPoint(points);
    }

    /**
     * A getter for the current player
     * @return a player: the current player
     */
    public Player getCurrentPlayer(){
        return currentPlayer;
    }

    /**
     * Gets the top card of the deck
     * @return a card: the top card of the deck
     */
    public Card getTopCard() {
        return deck.getDiscard().getLast();
    }

    /**
     * Gets all the players in the game
     * @return a list of all the players in the game
     */
    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }
}