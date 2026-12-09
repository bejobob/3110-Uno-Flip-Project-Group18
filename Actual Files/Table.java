import java.util.Collections;
import java.util.List;
import java.io.Serializable;
import java.util.ArrayList;


/**
 * Main class for an UNO game. This class is responsible for managing the state of the game (players, cards, turns).
 * It also manages the deck and dealing
 * @author Benjamin Kealey 101339153,
 * @author Jayden Lin 101342813,
 * @author Justin Sy 101265596
 * @author Noah Bruce 101352106
 * @version December 07, 2026
 */

public class Table implements Serializable{
    private List<UnoView> views = new ArrayList<>();

    private List<Player> players;
    //private List<AIPlayer> aiPlayers;
    private Deck deck;
    //private int playerCount;
    private int aiPlayerCount;
    private int totalPlayerCount;
    private int direction; // used to move on to the next player. 1 is clockwise, -1 is counter-clockwise
    private Player currentPlayer;
    private boolean flipped = false;


    final int INITIAL_CARDS = 7;
    final int WINNING_SCORE = 500;

    boolean called_uno;

    /**
     * Constructor
     * @param playerCount the number of players to create around the table
     * @param aiPlayerCount the number of AI players to create around the table
     */
    public Table(int playerCount, int aiPlayerCount){
        this(playerCount, aiPlayerCount, new String[aiPlayerCount]);
    }

    public Table(int playerCount, int aiPlayerCount, String[] strategies){
        this.players = new ArrayList<>();
        //this.playerCount = playerCount;
        this.aiPlayerCount = aiPlayerCount;
        totalPlayerCount = playerCount + aiPlayerCount;
        called_uno = false;
        for (int i = 0; i < playerCount; i++) {
            players.add(new Player(Integer.toString(i), i));
        }
        for (int i = 0; i < aiPlayerCount; i++) {
            Strategy strategy = "Random".equals(strategies[i])
                    ? new RandomStrategy(this) : new StrategyOne(this);
            players.add(new AIPlayer("AI Player " + (i + 1), playerCount + i, strategy));
        }

        init();
    }

    /**
     * This is an alternative constructor. It does not set anything, and just creates a new, empty, uninitialized Table.
     * This is used for when we set up the game from a saved state. We will use setters and getters to make sure all the
     * values are set correctly.
     */
    public Table(){
        players = new ArrayList<>();
        deck = new Deck();
        deck.getCardsInDeck().clear();
        deck.getDiscard().clear();
    }

    /**
     * Setup for the table that didn't make sense to place in the constructor
     */
    public void init(){
        deck = new Deck();
        direction = 1;
        flipped = false;

        for (Player player : players){
            player.clearHand();
            for (int i = 0; i < INITIAL_CARDS; i++){
                player.addCardToHand(deck.drawCard()); // you start with 7 cards in UNO
            }
        }

//        deck.forceTopCard(Card.Type.NUMBER);
        deck.discardCard(deck.drawCard()); // place the first card on the discard pile
        currentPlayer = players.getFirst(); // the first player is the starting player

        if (deck.getDiscard().getLast().getType() == Face.Type.DRAW_ONE || deck.getDiscard().getLast().getType() == Face.Type.REVERSE || deck.getDiscard().getLast().getType() == Face.Type.SKIP) {
            handleCard(deck.getDiscard().getLast()); // the rules state that if the first card to be turned over is an action card, it still takes effect
        }
        if (deck.getDiscard().getLast().getType() == Face.Type.FLIP) {
            deck.flipDeck();
            flipped = true;
            for (Player player : players) {
                for (Card c : player.getHand()) {
                    c.flipCard();
                }
            }
        }

        // for if wild_draw_four comes first
        while(deck.getDiscard().getLast().getType() == Face.Type.WILD_DRAW_TWO) {
            deck.discardCard(deck.drawCard());
            if (deck.getDiscard().getLast().getType() != Face.Type.WILD_DRAW_TWO){
                deck.reshuffleDeck(deck.getDiscard());
            }
        }
        // M4 FIX (Noah): Removed temporary converter debug output.

    }

    public Table reset(Table newTable){
        return newTable;
    }

    /**
     * Moves the turn on to the next player's
     */
    private void advanceTurn(int quant, boolean skipPenalty) {
        currentPlayer = players.get(Math.floorMod(currentPlayer.getTurn() + direction*quant, totalPlayerCount));
        called_uno = false;

    }

    /** Executes one AI turn after the view has displayed the turn notification. */
    public void playAITurn() {
        if (!(currentPlayer instanceof AIPlayer ai) || isRoundOver() || isGameOver()) return;
        ArrayList<Card> hand = new ArrayList<>(ai.getHand());
        int index = ai.getStrategy().pickCardToPlay(hand);
        if (index < 0 || index >= hand.size()) { drawForTurn(); return; }
        Card card = hand.get(index);
        if (hand.size() == 2) called_uno = true;
        Face.Colour colour = card.getColour();
        if (card.getType() == Face.Type.WILD || card.getType() == Face.Type.WILD_DRAW_TWO
                || card.getType() == Face.Type.DRAW_COLOUR) {
            Face.Colour[] choices = flipped
                    ? new Face.Colour[]{Face.Colour.PINK, Face.Colour.TEAL, Face.Colour.ORANGE, Face.Colour.PURPLE}
                    : new Face.Colour[]{Face.Colour.RED, Face.Colour.GREEN, Face.Colour.BLUE, Face.Colour.YELLOW};
            colour = choices[0];
            int best = -1;
            for (Face.Colour choice : choices) {
                int count = 0;
                for (Card c : hand) if (c.getColour() == choice) count++;
                if (count > best) { best = count; colour = choice; }
            }
        }
        if (!playCard(index, card.getColour(), colour)) drawForTurn();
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
        advanceTurn(1, false);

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
            if (drawnCard == null) {
                break;
            }
            player.addCardToHand(drawnCard);
        }
        return drawnCard != null ? drawnCard.getColour() : null;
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
                advanceTurn(2, false);
                break;

            case REVERSE:
                direction *= -1;
                // If there are only 2 players, Reverse acts as a skip
                if (totalPlayerCount == 2) {
                    break;
                }
                advanceTurn(1, false);
                break;
            case FLIP:
                flipped = !flipped;
                deck.flipDeck();
                advanceTurn(1, false);
                for (Player player : players) {
                    for (Card c : player.getHand()) {
                        c.flipCard();
                    }
                }
                break;

            case DRAW_ONE: {
                advanceTurn(1, true);
                // Draw one card
                drawCards(currentPlayer, 1);
                // Skip the next players turn and gives turn to player who is allowed
                advanceTurn(1, false);
                break;
            }

            case WILD:
                advanceTurn(1, false);
                break;

            case WILD_DRAW_TWO: {
                advanceTurn(1, true);

                drawCards(currentPlayer, 2);

                advanceTurn(1, false);
                break;
            }
            case NUMBER:
                advanceTurn(1, false);
                break;

            case DRAW_FIVE: {
                advanceTurn(1, true);

                drawCards(currentPlayer, 5);

                advanceTurn(1, false);
                break;
            }
            case SKIP_ALL:
                // we don't need to do anything. By not changing the player index, the current player just gets to go again
                break;
            case DRAW_COLOUR: {
                advanceTurn(1, true);
                Face.Colour drawnColour = drawCards(currentPlayer, 1);
                while (drawnColour != null && drawnColour != card.getColour()) {
                    drawnColour = drawCards(currentPlayer, 1);
                }
                advanceTurn(1, false);
                break;
            }
            default:
                throw new IllegalStateException("Unexpected value: " + card.getType());
        }
    }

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
                    if (card.getType() == Face.Type.NUMBER){
                        points += card.getNumber();
                    } else {
                        points += card.getType().getValue();
                    }
                }
            }
        }
        winner.addPoint(points);
    }

    /**
     * Sets the colour of the starting Wild card and notifies the
     * registered views of the updated game state
     *
     * @param colour the colour selected by the player
     * */
    public void setStartingWildColour(Face.Colour colour) {
        if (colour == null) {
            return;
        }
        Card topCard = getTopCard();

        if (topCard.getType() == Face.Type.WILD || topCard.getType() == Face.Type.WILD_DRAW_TWO) {
            topCard.setColour(colour);
            notifyViews();
        }
    }

    /**
     * A getter for the current player
     * @return a player: the current player
     */
    public Player getCurrentPlayer(){
        return currentPlayer;
    }

    public Deck getDeck(){
        return this.deck;
    }

    public Player getNextPlayer() {return players.get(Math.floorMod(players.indexOf(currentPlayer) + direction, players.size()));}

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

    public List<Player> getModPlayers(){
        return players;
    }

    public void setTotalPlayerCount(int n){
        totalPlayerCount = n;
    }

    public void setFlipped(boolean f){
        flipped = f;
    }

    public int getDir(){
        return direction;
    }
    public void setDir(int d){
        direction = d;
    }

    /** M4 FIX (Noah): Restore the saved AI count. */
    public void setAiPlayerCount(int count) { aiPlayerCount = count; }

    /** Removes a listener when replacing a loaded model. */
    public void removeUnoView(UnoView view) { views.remove(view); }

    public int getNumAi(){
        return aiPlayerCount;
    }
    public ArrayList<Integer> getAiIndex(){
        ArrayList<Integer> toReturn = new ArrayList<>();
        for (Player player : players){
            if (player instanceof AIPlayer){
                toReturn.add(players.indexOf(player));
            }
        }
        return toReturn;
    }

    public void setCurrentPlayer(Player p){
        currentPlayer = p;
    }

    @Override
    public String toString(){
        StringBuilder toReturn =  new StringBuilder();

        toReturn.append("PLAYER COUNT: " + players.size() + "\n");
        toReturn.append("AI PLAYER COUNT: " + aiPlayerCount + "\n");
        toReturn.append("FLIPPED: " + flipped + "\n");
        toReturn.append("TURN: " + players.indexOf(currentPlayer) + "\n");
        toReturn.append("DIRECTION: " + direction + "\n");
        for (int i = 0; i < totalPlayerCount; i++){
            toReturn.append("PLAYER" + i + " CARDS: ");
            for (Card card : players.get(i).getHand()){
                toReturn.append(card + ", ");
            }
            toReturn.append("\n");
        }

        for (int i = 0; i < totalPlayerCount; i++){
            toReturn.append("PLAYER" + i + " POINTS: " + players.get(i).getPoints() + "\n");
        }

        toReturn.append("DECK SIZE: " + deck.getCardsInDeck().size() + "\n");
        toReturn.append("DISCARD SIZE: " + deck.getDiscard().size() + "\n");


        return toReturn.toString();
    }
}