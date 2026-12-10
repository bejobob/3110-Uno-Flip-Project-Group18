import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.util.ArrayDeque;
import java.util.Deque;
import java.io.*;
import java.nio.file.Files;

/**
 * The controller for the Uno game
 * @author Justin Sy 101265596
 * @author Noah Bruce 101352106
 * @author Benjamin Kealey 101339153
 * @version December 07, 2026
 */
public class UnoController implements ActionListener{
    Table table;
    private final Deque<String> undoStack = new ArrayDeque<>();
    private final Deque<String> redoStack = new ArrayDeque<>();
    private boolean processingAction;
    private boolean historyPaused;

    /** Whether automatic AI turns are paused after restoring history. */
    public boolean isHistoryPaused() { return historyPaused; }


    /**
    private byte[] snapshot(Serializable game){
        try (var bos = new ByteArrayOutputStream();
             var oos = new ObjectOutputStream(bos)){
                oos.writeObject(game);
                return bos.toByteArray();
             } catch (IOException e){
                throw new UncheckedIOException(e);
             }
    }

    @SuppressWarnings("unchecked")
    private Table restore(byte[] data){
        try (var ois = new ObjectInputStream(new ByteArrayInputStream(data))){
            return (Table) ois.readObject();
        } catch (IOException | ClassNotFoundException e){
            throw new UncheckedIOException(null);
        }
    }

    public void recordBeforEdit(Serializable state){
        undoStack.push(snapshot(state));
        redoStack.clear();
    }

    public void undo(){
        if (undoStack.isEmpty()) return;
        byte[] current = snapshot(table);
        byte[] previous = undoStack.pop();
        redoStack.push(current);
        replaceTable(restore(previous));
    }

    public void redo(){
        if (redoStack.isEmpty()) return;
        byte[] current = snapshot(table);
        byte[] next = redoStack.pop();
        undoStack.push(current);
        replaceTable(restore(next));
    }
        **/

    /** Resumes automatic play, without changing history until a move occurs. */
    public void resumePlay() { historyPaused = false; }

    public boolean canUndo() { return !undoStack.isEmpty(); }
    public boolean canRedo() { return !redoStack.isEmpty(); }

    private void refreshHistory() {
        view.updateUndoRedoButtons(canUndo(), canRedo());
    }

    private void clearHistory() {
        undoStack.clear();
        redoStack.clear();
        historyPaused = false;
        refreshHistory();
    }

    /** Restores one snapshot, retaining the current state for the opposite operation. */
    private void restoreHistory(Deque<String> source, Deque<String> destination) {
        if (source.isEmpty()) return;
        try {
            String current = GameTextConverter.gameToText(table);
            Table restored = GameTextConverter.textToGame(source.peek());
            historyPaused = true;
            replaceTable(restored);
            destination.push(current);
            source.pop();
            refreshHistory();
        } catch (RuntimeException ex) {
            view.showGameError("Could not restore history: " + ex.getMessage());
        }
    }


    // To give access to the GUI (including the colour dropdown)
    private UnoFrame view;

    /**
     * Constructor
     * @param table the table/model
     * @param view the view
     */
    public UnoController(Table table, UnoFrame view){
        this.table = table;
        this.view = view;
        //recordBeforEdit(table);
    }

    /**
     * Called whenever a button is pressed
     * @param e the event to be processed
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        String[] a = e.getActionCommand().split(" ");
        if (processingAction) return;
        processingAction = true;
        boolean move = switch (a[0]) {
            case "AI_TURN", "DRAW", "UNO", "NEXT", "PLAY" -> true;
            default -> false;
        };
        String before = null;
        try {
            if (move) before = GameTextConverter.gameToText(table);
            switch(a[0]){
                case "AI_TURN":
                    table.playAITurn();
                    break;
                case "DRAW":
                    table.drawForTurn();
                    break;
                case "UNO":
                    if (table.callUno() ) {
                        System.out.println("UNO!");
                    }
                    else {
                        JOptionPane.showMessageDialog(view, "You can only call UNO when you have 2 cards remaining!",
                                "Invalid action",
                                JOptionPane.WARNING_MESSAGE);
                    }
                    break;
                case "NEXT":
                    if (table.isGameOver()) {
                        JOptionPane.showMessageDialog(view, "Game Over!", "Game Over",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                    else if (table.isRoundOver()) {
                        table.startNextRound();
                        System.out.println("Starting next round...");
                    }
                    else {
                        JOptionPane.showMessageDialog(view, "Round still in progress...",
                                "Invalid Action",
                                JOptionPane.WARNING_MESSAGE);
                    }
                    break;
                case "PLAY":
                    //table.playCard(Integer.parseInt(a[1]), hand.get(Integer.parseInt(a[1])).getColour());
                    int index = Integer.parseInt(a[1]);
                    Card selectedCard = table.getCurrentPlayer().getHand().get(index);
                    Face.Colour chosenColour = selectedCard.getColour();

                    // Check to see if played card is a WILD card
                    if (selectedCard.getType() == Face.Type.WILD ||
                            selectedCard.getType() == Face.Type.WILD_DRAW_TWO ||
                            selectedCard.getType() == Face.Type.DRAW_COLOUR) {
                        chosenColour = view.chooseWildColour();

                        if (chosenColour == null) {
                            break;
                        }
                    }
                    System.out.println("Playing: " + selectedCard
                            + " | Chosen colour: " + chosenColour);
                    table.playCard(index, selectedCard.getColour(), chosenColour);
                    break;
                case "SAVE":
                    saveGame();
                    
                    break;
                case "LOAD":
                    loadGame();
                    break;
                case "UNDO":
                    restoreHistory(undoStack, redoStack);
                    break;
                case "REDO":
                    restoreHistory(redoStack, undoStack);
                    break;
                case "NEW_GAME":
                    startNewGame();
                    break;
                }
            
           // Only actual state changes create history or invalidate redo.
            if (move && !before.equals(GameTextConverter.gameToText(table))) {
                undoStack.push(before);
                redoStack.clear();
                historyPaused = false;
            }
        } finally {
            processingAction = false;
            refreshHistory();
            view.refreshAITurn();
        }
    }

        /** Saves the current game to the selected text file. */
    private void saveGame() {
        File file = view.chooseSaveFile();
        if (file == null) return;
        try {
            Files.writeString(file.toPath(), GameTextConverter.gameToText(table));
            view.setStatusMessage("Game saved: " + file.getName());
        } catch (IOException | RuntimeException ex) {
            view.showGameError("Could not save game: " + ex.getMessage());
        }
    }

    /** Reads and decodes a saved game before replacing the current table. */
    private void loadGame() {
        File file = view.chooseLoadFile();
        if (file == null || !view.confirmLoadGame()) return;
        try {
            Table restored = GameTextConverter.textToGame(Files.readString(file.toPath()));
            replaceTable(restored);
            clearHistory();
        } catch (IOException | RuntimeException ex) {
            view.showGameError("Could not load game: " + ex.getMessage());
        }
    }

    /** Starts a fresh game with the same human/AI configuration and strategies. */
    private void startNewGame() {
        if (!view.confirmNewGame()) return;
        try {
            int aiCount = table.getNumAi();
            String[] strategies = new String[aiCount];
            int i = 0;
            for (Player player : table.getPlayers()) {
                if (player instanceof AIPlayer ai) {
                    strategies[i++] = ai.getStrategy() instanceof RandomStrategy ? "Random" : "Priority";
                }
            }
            Table fresh = new Table(table.getPlayers().size() - aiCount, aiCount, strategies);
            Card top = fresh.getTopCard();
            if (top.getType() == Face.Type.WILD || top.getType() == Face.Type.WILD_DRAW_TWO) {
                Face.Colour colour = view.chooseWildColour(fresh.getFlipValue());
                if (colour == null) return;
                fresh.setStartingWildColour(colour);
            }
            replaceTable(fresh);
            clearHistory();
        } catch (RuntimeException ex) {
            view.showGameError("Could not start game: " + ex.getMessage());
        }
    }

    /** Reconnects a restored model to the existing controller and view.
     * Also intended for reuse by undo/redo; history management belongs to its caller.
     * @param replacement the fully initialized replacement table
     */
    public void replaceTable(Table replacement) {
        if (replacement == null || replacement.getCurrentPlayer() == null || replacement.getTopCard() == null)
            throw new IllegalArgumentException("Incomplete game state");
        table = replacement;
        view.replaceModel(replacement);
    }

    /**
     * Passes the selected starting Wild card colour to the model
     *
     * @param colour the colour selected by the player
     * */
    public void setStartingWildColour(Face.Colour colour) {
        table.setStartingWildColour(colour);
    }
}