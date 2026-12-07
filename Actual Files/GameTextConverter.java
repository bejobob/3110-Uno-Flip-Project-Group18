import java.util.ArrayList;

/**
 * A class that takes a game state for an Uno game and turns it into a string for storage in a text file.
 * GameToText
 * @author Benjamin Kealey 101339153
 * @version December 05, 2026
 */

public class GameTextConverter {

    private static final int NUMPLAYERS = 0;
    private static final int NUMAI = 1;
    private static final int AIINDEX = 2;
    private static final int AISTRAT = 2;
    private static final int FLIPPED = 2;
    private static final int TURN = 3;
    private static final int DIR = 4;
    private static final int CARDS = 5;
    
    /**
     * Takes a game state and turns it into a string
     * @param table the current state of the game
     * @return a string representation of all the information needed to determin the game state
     */
    public static String gameToText(Table table) {
        StringBuilder sb = new StringBuilder();

        String playerCount = String.valueOf(table.getModPlayers().size());
        String flipped = table.getFlipValue()? String.valueOf(1) : String.valueOf(0);
        String turn = String.valueOf(table.getModPlayers().indexOf(table.getCurrentPlayer()));
        String direction = String.valueOf(table.getDir() == 1 ? 1 : 0);
        String numAI = String.valueOf(table.getNumAi());
        String aiIndex = "";
        String aiStrat = "";
        
        for (int i : table.getAiIndex()){
            aiIndex = aiIndex + String.valueOf(i);
        }

        for (int i = 0; i < table.getModPlayers().size(); i++){
            if (table.getModPlayers().get(i) instanceof AIPlayer){
                AIPlayer curr = (AIPlayer) table.getModPlayers().get(i);
                if (curr.getStrategy() instanceof StrategyOne){
                    aiStrat = aiStrat + "1";
                } else if (curr.getStrategy() instanceof RandomStrategy){
                    aiStrat = aiStrat + "2";
                }
            }
        }

        StringBuilder points = new StringBuilder();
        for (Player player : table.getPlayers()){
            points.append(String.format("%03d", player.getPoints()));

        } // all point totals take up 3 characters

        StringBuilder cards = new StringBuilder();
        for (Player player : table.getModPlayers()){
            for (Card card : player.getHand()){
                cards.append(card.getNormalFace().getColour().getColourLetter());
                cards.append(card.getNormalFace().getType().getTypeLetter());
                cards.append(card.getNumber());
            }
            cards.append('z');
        }

        StringBuilder deck = new StringBuilder();
        for (Card card : table.getDeck().getCardsInDeck()){
            deck.append(card.getColour().getColourLetter());
            deck.append(card.getType().getTypeLetter());
            deck.append(card.getNumber());
        }
        deck.append('z');
        StringBuilder discard = new StringBuilder();
        for (Card card : table.getDeck().getDiscard()){
            discard.append(card.getColour().getColourLetter());
            discard.append(card.getType().getTypeLetter());
            discard.append(card.getNumber());
        }
        discard.append('z');

        sb.append(playerCount);
        sb.append(numAI);
        sb.append(aiIndex);
        sb.append(aiStrat);
        sb.append(flipped);
        sb.append(turn);
        sb.append(direction);
        sb.append(cards);
        sb.append(points);
        sb.append(deck);
        sb.append(discard);


        return sb.toString();
    }

    /**
     * 
     * @param game The string representation of the game with all the information needed to recreate it
     * @return a Table, set up with all the information in Game.
     */
    public static Table textToGame(String game){
        Table table = new Table();

        int numPlayers = game.charAt(NUMPLAYERS) - '0'; // NUM PLAYERS
        int numAI = game.charAt(NUMAI ) - '0'; // NUM AI PLAYERS
        table.setTotalPlayerCount(numPlayers);
        ArrayList<Integer> aiIndex = new ArrayList<>();
        for (int i = 0; i < numAI; i++){
            aiIndex.add(game.charAt(AIINDEX + 1) - '0'); // POSITION OF AI PLAYERS
        }
        ArrayList<Integer> aiStrat = new ArrayList<>();
        for (int i = 0; i < numAI; i++){
            aiStrat.add(game.charAt(AISTRAT + numAI) - '0'); // AI STRATEGY
        }
        int flipped = game.charAt(FLIPPED + numAI*2) - '0'; // FLIP
        int turn = game.charAt(TURN + numAI*2) - '0'; // CURRENT TURN
        int direction = (game.charAt(DIR + numAI*2) - '0') == 1? 1 : -1; // DIRECTION
        

        int aiCount = 0;
        for (int i = 0; i < numPlayers; i++){
            if (aiIndex.contains(i)){
                table.getModPlayers().add(new AIPlayer(String.valueOf(i), i, intToStrat(aiStrat.get(aiCount), table)));
                aiCount++;
            }
            table.getModPlayers().add(new Player(String.valueOf(i), i)); // PLAYERS AND AI PLAYERS
        }

        table.setCurrentPlayer(table.getModPlayers().get(turn));
        table.setDir(direction);

        int hand = CARDS + 2*aiCount;
        int player = 0;
        while (player < numPlayers){
            if (game.charAt(hand) == 'z'){
                hand++;
                player++;
            } else {
                table.getModPlayers().get(player).getHand().add(new Card(game.charAt(hand), game.charAt(hand+1), Integer.valueOf(game.charAt(hand+2)-'0'), flipped));
                hand+=3;
            }
        }// at this point, hand should point to the first player point entry
        
        for (int i = 0; i < numPlayers; i++){
            table.getModPlayers().get(i).addPoint(Integer.valueOf(game.substring(hand, hand+3)));
            hand += 3;
        } // hand now points to the deck

        while(game.charAt(hand) != 'z'){
            table.getDeck().getCardsInDeck().add(new Card(game.charAt(hand), game.charAt(hand+1), Integer.valueOf(game.charAt(hand + 2)-'0'), flipped));
            hand += 3;
        }
        hand++;
        
        while(game.charAt(hand) != 'z'){
            table.getDeck().getDiscard().add(new Card(game.charAt(hand), game.charAt(hand+1), Integer.valueOf(game.charAt(hand + 2)-'0'), flipped));
            hand += 3;
        }


        return table;
    }

    /**
     * Determines which strategy an AIPlayer was using based off an interger value
     * @param strat the integer representing the strategy
     * @param table needed to innitialize a Strategy
     * @return the strategy the ai player was using
     */
    public static Strategy intToStrat(int strat, Table table){
        switch (strat) {
            case 1:
                return new StrategyOne(table);
            case 2:
                return new RandomStrategy(table);
            default:
                return null;
        }
    }
}