import java.util.ArrayList;

/**
 * A class that takes a game state for an Uno game and turns it into a string for storage in a text file.
 * GameToText
 * @author Benjamin Kealey 101339153
 * @version December 01, 2026
 */



public class GameTextConverter {

    private final int NUMPLAYERS = 0;
    private final int NUMAI = 1;
    private final int AIINDEX = 2;
    private final int AISTRAT = 2;
    private final int FLIPPED = 2;
    private final int TURN = 3;
    private final int DIR = 4;
    private final int CARDS = 5;
    
    public static String gameToText(Table table) {
        StringBuilder sb = new StringBuilder();

        String playerCount = String.valueOf(table.getPlayers().size());
        String flipped = table.getFlipValue()? String.valueOf(1) : String.valueOf(0);
        String turn = String.valueOf(table.getPlayers().indexOf(table.getCurrentPlayer()));
        String direction = String.valueOf(table.getDir());
        String numAI = String.valueOf(table.getNumAi());
        String aiIndex = "";
        String aiStrat = "";
        
        for (int i : table.getAiIndex()){
            aiIndex = aiIndex + String.valueOf(i);
        }

        for (int i = 0; i < table.getPlayers().size(); i++){
            if (table.getPlayers().get(i) instanceof AIPlayer){
                AIPlayer curr = (AIPlayer) table.getPlayers().get(i);
                if (curr.getStrategy() instanceof StrategyOne){
                    aiStrat = aiStrat + "1";
                } else if (curr.getStrategy() instanceof RandomStrategy){
                    aiStrat = aiStrat + "2";
                }
            }
        }

        StringBuilder points = new StringBuilder();
        for (int i = 0; i < table.getPlayers().size(); i++){
            if (table.getPlayers().get(i).getPoints() < 10){
                points.append("00"+String.valueOf(table.getPlayers().get(i).getPoints() < 10));
            } else if (table.getPlayers().get(i).getPoints() < 100) {
                points.append("0"+String.valueOf(table.getPlayers().get(i).getPoints() < 10));
            } else {
                points.append(table.getPlayers().get(i).getPoints());
            }
        } // all point totals take up 3 characters

        StringBuilder cards = new StringBuilder();
        for (Player player : table.getPlayers()){
            for (Card card : player.getHand()){
                cards.append(card.getNormalFace().getColour().getColourLetter());
                cards.append(card.getNormalFace().getType().getTypeLetter());
                cards.append(card.getNumber());
            }
            cards.append(0);
        }

        StringBuilder deck = new StringBuilder();
        for (Card card : table.getDeck().getCardsInDeck()){
            deck.append(card.getColour().getColourLetter());
            deck.append(card.getType().getTypeLetter());
            deck.append(card.getNumber());
        }
        deck.append('0');
        StringBuilder discard = new StringBuilder();
        for (Card card : table.getDeck().getDiscard()){
            discard.append(card.getColour().getColourLetter());
            discard.append(card.getType().getTypeLetter());
            discard.append(card.getNumber());
        }
        discard.append('0');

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
// info : [numPlayers][numAI][AIindex][AIstrat][flipped][turn][direction][p1Cards][p2Cards][p3Cards][p4Cards][p1Points][p2Points][p3Points][p4Points][deck][discard]
// digs : [    1     ][  1  ]    3   ][   3   ][   1   ][ 1  ][    1    ][  112  ][  112  ][  112  ][  112  ][    3   ][    3   ][    3   ][    3   ][ 112][  112  ]

    public Table textToGame(String game){
        Table table = new Table();

        int numPlayers = game.charAt(NUMPLAYERS) - '0'; // NUM PLAYERS
        int numAI = game.charAt(NUMAI ) - '0'; // NUM AI PLAYERS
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
        int direction = game.charAt(DIR + numAI*2) - '0'; // DIRECTION
        

        int aiCount = 0;
        for (int i = 0; i < numPlayers; i++){
            if (aiIndex.contains(i)){
                table.getPlayers().add(new AIPlayer(String.valueOf(i), i, intToStrat(aiStrat.get(aiCount), table)));
                aiCount++;
            }
            table.getPlayers().add(new Player(String.valueOf(i), i)); // PLAYERS AND AI PLAYERS
        }

        table.setCurrentPlayer(table.getPlayers().get(turn));
        table.setDir(direction);

        int hand = CARDS + 2*aiCount;
        int player = 0;
        while (player < numPlayers){
            if (game.charAt(hand) == '0'){
                hand++;
                player++;
            } else {
                table.getPlayers().get(player).getHand().add(new Card(game.charAt(hand), game.charAt(hand+1), Integer.valueOf(game.charAt(hand+2)), flipped));
                hand+=3;
            }
        }// at this point, hand should point to the first player point entry
        
        for (int i = 0; i < numPlayers; i++){
            table.getPlayers().get(i).addPoint(Integer.valueOf(game.substring(hand, hand+3)));
            hand += 3;
        } // hand now points to the deck

        while(game.charAt(hand) != '0'){
            table.getDeck().getCardsInDeck().add(new Card(game.charAt(hand), game.charAt(hand+1), Integer.valueOf(game.charAt(hand + 2)), flipped));
            hand += 3;
        }
        
        while(game.charAt(hand) != '0'){
            table.getDeck().getDiscard().add(new Card(game.charAt(hand), game.charAt(hand+1), Integer.valueOf(game.charAt(hand + 2)), flipped));
            hand += 3;
        }


        return table;
    }
    public Strategy intToStrat(int strat, Table table){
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