import java.io.Serializable;

/**
 * A class that takes a game state for an Uno game and turns it into a string for storage in a text file.
 * GameToText
 * @author Benjamin Kealey 101339153
 * @author Noah Bruce 101352106 (Entirely Ben, I made some tiny changes)
 * @version December 07, 2026
 */

public class GameTextConverter implements Serializable{

    // M4 FIX (Noah): delimit variable-length fields and save both faces.
    /**
     * Converts a complete game state to text.
     * @param table a Table object that contains all the information needed to store the game state
     * @return a string representation of the game state
     */
    public static String gameToText(Table table) {
        StringBuilder sb = new StringBuilder("UNO4|" );
        sb.append(table.getPlayers().size()).append('|')
                .append(table.getFlipValue()).append('|')
                .append(table.getPlayers().indexOf(table.getCurrentPlayer())).append('|')
                .append(table.getDir()).append('|').append(table.called_uno).append('|');
        // M4 FIX (Noah): Store strategy alongside its player, avoiding index offsets.
        for (Player p : table.getPlayers()) {
            int strategy = p instanceof AIPlayer ai ?
                    (ai.getStrategy() instanceof RandomStrategy ? 2 : 1) : 0;
            sb.append(strategy).append('|').append(p.getTurn()).append('|')
                    .append(java.util.Base64.getEncoder().encodeToString(p.getName().getBytes(java.nio.charset.StandardCharsets.UTF_8))).append('|')
                    .append(p.getPoints()).append('|');
            appendCards(sb, p.getHand(), table.getFlipValue());
        }
        appendCards(sb, table.getDeck().getCardsInDeck(), table.getFlipValue());
        appendCards(sb, table.getDeck().getDiscard(), table.getFlipValue());
        return sb.toString();
    }

    // M4 FIX (Noah): Preserve both faces, including selected wild colours.
    /**
     * Adds both faces of each Card in a List to the provided Stringbuilder
     * @param sb the stringbuilder
     * @param cards a List of Cards
     * @param flipped whether or not the current face of the card is the flipped face or not
     */
    private static void appendCards(StringBuilder sb, java.util.List<Card> cards, boolean flipped) {
        for (Card c : cards) {
            appendFace(sb, c.getNormalFace());
            appendFace(sb, c.getFlipFace());
        }
        sb.append('z').append('|');
    }

    /**
     * Appends a Card Face to the provided StringBuilder
     * @param sb the StringBuilder
     * @param f the Face
     */
    private static void appendFace(StringBuilder sb, Face f) {
        sb.append(f.getColour().getColourLetter()).append(f.getType().getTypeLetter()).append(f.getNumber());
    }

    /**
     * Restores a game, rejecting malformed or unsupported saved text.
     * @param game the string representation of a game
     * @return a newly made Table with all of the set values the String representation specifies
     * @throws IllegalArgumentException
     */
    public static Table textToGame(String game) throws IllegalArgumentException{
        try {
            String[] fields = game.strip().split("\\|", -1);
            int i = 0;
            if (!fields[i++].equals("UNO4")) throw new IllegalArgumentException("Unsupported save format");
            int count = Integer.parseInt(fields[i++]);
            boolean flipped = readBoolean(fields[i++]);
            int turn = Integer.parseInt(fields[i++]);
            int direction = Integer.parseInt(fields[i++]);
            boolean uno = readBoolean(fields[i++]);
            if (count < 2 || count > 10 || turn < 0 || turn >= count || Math.abs(direction) != 1)
                throw new IllegalArgumentException("Invalid table state");
            Table table = new Table();
            table.setTotalPlayerCount(count);
            table.setFlipped(flipped);
            table.setDir(direction);
            table.called_uno = uno;
            int aiCount = 0;
            for (int p = 0; p < count; p++) {
                int strategy = Integer.parseInt(fields[i++]);
                int order = Integer.parseInt(fields[i++]);
                String name = new String(java.util.Base64.getDecoder().decode(fields[i++]), java.nio.charset.StandardCharsets.UTF_8);
                int points = Integer.parseInt(fields[i++]);
                if (strategy < 0 || strategy > 2 || order != p || points < 0) throw new IllegalArgumentException("Invalid player");
                // M4 FIX (Noah): Create exactly one player per entry.
                Player player = strategy == 0 ? new Player(name, order) : new AIPlayer(name, order, intToStrat(strategy, table));
                if (strategy != 0) aiCount++;
                player.addPoint(points);
                readCards(fields[i++], player.getHand(), flipped);
                table.getModPlayers().add(player);
            }
            table.setAiPlayerCount(aiCount);
            table.setCurrentPlayer(table.getPlayers().get(turn));
            readCards(fields[i++], table.getDeck().getCardsInDeck(), flipped);
            readCards(fields[i++], table.getDeck().getDiscard(), flipped);
            if (table.getDeck().getDiscard().isEmpty() || i != fields.length - 1 || !fields[i].isEmpty())
                throw new IllegalArgumentException("Invalid discard or trailing data");
            return table;
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Invalid UNO save: " + e.getMessage(), e);
        }
    }

    /**
     * reads a string representation of "true" or "false" and returns the boolean equivalent
     * @param value the string
     * @return true or false, depending on the contents of value
     * @throws IllegalArgumentException
     */
    private static boolean readBoolean(String value) throws IllegalArgumentException {
        if (!value.equals("true") && !value.equals("false")) throw new IllegalArgumentException("Invalid boolean");
        return Boolean.parseBoolean(value);
    }

    /**
     * Reads the string representations of a number of cards, creates the corresponding Card objects, and adds them to a given list
     * @param text the String representation of the cards
     * @param cards the list of cards to have the Cards appended to
     * @param flipped whether or not the current face of the cards should be flipped
     * @throws IllegalArgumentException
     */
    private static void readCards(String text, java.util.List<Card> cards, boolean flipped) throws IllegalArgumentException {
        if (!text.endsWith("z") || (text.length() - 1) % 6 != 0) throw new IllegalArgumentException("Invalid card list");
        for (int i = 0; i < text.length() - 1; i += 6) {
            Card c = new Card(readFace(text, i), readFace(text, i + 3));
            if (flipped) c.flipCard();
            cards.add(c);
        }
    }


    /**
     * Reads the String representation of a Face and returns the equivalent Face object
     * @param text the String representation of the Face
     * @param i the index of the desired Face in the string
     * @return a Face object equivalent to the string representation in text
     * @throws IllegalArgumentException
     */
    private static Face readFace(String text, int i) throws IllegalArgumentException {
        Face.Colour colour = null;
        Face.Type type = null;
        for (Face.Colour c : Face.Colour.values()) if (c.getColourLetter() == text.charAt(i)) colour = c;
        for (Face.Type t : Face.Type.values()) if (t.getTypeLetter() == text.charAt(i+1)) type = t;
        int number = text.charAt(i+2) - '0';
        if (colour == null || type == null || number < 0 || number > 9 || (type != Face.Type.NUMBER && number != 0))
            throw new IllegalArgumentException("Invalid card face");
        return new Face(colour, type, number);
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