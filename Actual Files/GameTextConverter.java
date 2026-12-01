/**
 * A class that takes a game state for an Uno game and turns it into a string for storage in a text file.
 * GameToText
 * @author Benjamin Kealey 101339153
 * @version December 01, 2026
 */

public class GameTextConverter {
    
    public static String gameToText(Table table) {
        StringBuilder sb = new StringBuilder();

        String playerCount = String.valueOf(table.getPlayers().size());
        String flipped = table.getFlipValue()? String.valueOf(1) : String.valueOf(0);
        String turn = String.valueOf(table.getPlayers().indexOf(table.getCurrentPlayer()));
        String direction = String.valueOf(table.getDir());

        StringBuilder handSizes = new StringBuilder();
        for (int i = 0; i < table.getPlayers().size(); i++){
            handSizes.append(table.getPlayers().get(i).getHand().size());
        }
        
        StringBuilder points = new StringBuilder();
        for (int i = 0; i < table.getPlayers().size(); i++){
            points.append(table.getPlayers().get(i).getPoints());
        }

        StringBuilder cards = new StringBuilder();
        for (Player player : table.getPlayers()){
            for (Card card : player.getHand()){
                cards.append(card.getNormalFace().getColour().getColourLetter());
                cards.append(card.getNormalFace().getType().getTypeLetter());
            }
        }

        StringBuilder deck = new StringBuilder();
        for (Card card : table.getDeck().getCardsInDeck()){
            deck.append(card.getColour().getColourLetter());
            deck.append(card.getType().getTypeLetter());
        }
        StringBuilder discard = new StringBuilder();
        for (Card card : table.getDeck().getDiscard()){
            discard.append(card.getColour().getColourLetter());
            discard.append(card.getType().getTypeLetter());
        }

        sb.append(playerCount);
        sb.append(flipped);
        sb.append(turn);
        sb.append(direction);
        sb.append(deck);
        sb.append(discard);
        sb.append(handSizes);
        sb.append(points);
        sb.append(cards);

        return sb.toString();
    }

    /**
     * 
     * @param table a new, empty table that has not been set up.
     */
    public Table textToGame(String game){
        Table table = new Table();

        for (int i = 0; i < (game.charAt(0)-'0'); i++){ // subtracting '0' from the char should turn it into an int
            table.getPlayers().add(new Player(String.valueOf(i), i));
        } // this should add the correct number of players to the game
          // TODO: AI players

        table.setTotalPlayerCount(game.charAt(0) -'0');
        table.setFlipped(game.charAt(1) == '1'? true : false);
        table.setCurrentPlayer(table.getPlayers().get(game.charAt(2) - '0'));
        table.setDir(game.charAt(3) - '0');
        for (Player player : table.getPlayers()){
            player.addPoint(Integer.valueOf(game.substring(16 + 3*(table.getPlayers().size()-1), 19 + 3*(table.getPlayers().size()-1))));
        }

        return table;

    }
}

// info : [numPlayers][flipped][turn][direction][p1CardNum][p2CardNum][p3CardNum][p4CardNum][p1Points][p2Points][p3Points][p4Points][p1Cards][p2Cards][p3Cards][p4Cards]
// digs : [    1     ][   1   ][ 1  ][    1    ][    3    ][    3    ][    3    ][    3    ][    3   ][    3   ][    3   ][    3   ][  112  ][  112  ][  112  ][  112  ]
