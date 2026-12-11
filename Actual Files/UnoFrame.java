import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.util.ArrayList;
import java.util.List;

/**
 * Swing view for the UNO game. Displays the game state and sends mouse
 * actions to a controller; it does not change the model directly.
 *
 * @author Noah Bruce 101352106
 * @author Benjamin Kealey 101339153 (but mostly Noah, like really mostly him)
 * @version December 7, 2026
 */
public class UnoFrame extends JFrame implements UnoView {
    private final List<JButton> cardsList;
    private final JButton drawCard;
    private final JButton playCard; // "Next Player" button (kept for compatibility)
    private final JButton unoButton;
    private final JButton undoButton = new JButton("Undo");
    private final JButton redoButton = new JButton("Redo");
    private final JButton resumeButton = new JButton("Resume AI");
    private final JButton newGameButton = new JButton("New Game");
    private final JMenuItem undoItem = new JMenuItem("Undo");
    private final JMenuItem redoItem = new JMenuItem("Redo");
    private final JMenuItem saveItem = new JMenuItem("Save Game...");
    private final JMenuItem loadItem = new JMenuItem("Load Game...");
    private final JMenuItem newGameItem = new JMenuItem("New Game");
    private boolean milestone4Ready = false;
    private boolean gameCommandInProgress = false;
    private final Dimension cardDimension = new Dimension(200, 280);
    Table model;
    private boolean roundOverShown = false;
    private boolean flipped = false;
    private boolean darkMode = false;
    private final JCheckBox themeSwitch = new JCheckBox("Dark Mode");
    private Player actingAI;
    private Card previousDiscard;
    private final java.util.IdentityHashMap<Card, String> aiCardNames = new java.util.IdentityHashMap<>();
    private final Timer aiTimer = new Timer(1000, e -> {
        if (gameCommandInProgress || historyPaused() || this.controller == null || model.isRoundOver() || model.isGameOver() || !(model.getCurrentPlayer() instanceof AIPlayer)) return;
        actingAI = model.getCurrentPlayer();
        previousDiscard = model.getTopCard();
        aiCardNames.clear();
        for (Card card : actingAI.getHand()) aiCardNames.put(card, card.toString());
        this.controller.actionPerformed(new java.awt.event.ActionEvent(this, 0, "AI_TURN"));
        actingAI = null;
        aiCardNames.clear();
    });
    private boolean settingUp = true;

    private final JPanel cardsPanel;
    private final JLabel topCardLabel;
    private final JLabel currentPlayerLabel;
    private final JLabel statusLabel;
    private final JTextArea scoreboard;
    private ActionListener controller;

    /**
     * Constructor
     */
    public UnoFrame() {
        super("Uno Flip");
        this.cardsList = new ArrayList<>();
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLayout(new BorderLayout(8, 8));
        this.setMinimumSize(new Dimension(850, 600));
        String playerCount = (String) JOptionPane.showInputDialog(
                null,
                "Select player count:",
                "Select",
                JOptionPane.PLAIN_MESSAGE,
                null,
                new String[]{"1", "2", "3", "4"},
                "2"
        );

        if (playerCount == null) {
            JOptionPane.showMessageDialog(this, "Game cancelled.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
            System.exit(0);
        }

        int playerValue = Integer.parseInt(playerCount);
        int minAI = playerValue == 1 ? 1 : 0;
        String[] aiOptions = new String[5 - playerValue - minAI];
        for (int i = 0; i < aiOptions.length; i++) {
            aiOptions[i] = String.valueOf(i + minAI);
        }

        String aiCount = (String) JOptionPane.showInputDialog(
                null,
                "Select AI player count:",
                "Select",
                JOptionPane.PLAIN_MESSAGE,
                null,
                aiOptions,
                aiOptions[0]
        );

        if (aiCount == null) {
            JOptionPane.showMessageDialog(this, "Game cancelled.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
            System.exit(0);
        }

        int aiValue = Integer.parseInt(aiCount);
        String[] strategies = new String[aiValue];
        for (int i = 0; i < aiValue; i++) {
            strategies[i] = (String) JOptionPane.showInputDialog(this,
                    "Select strategy for AI Player " + (i + 1), "AI Strategy",
                    JOptionPane.QUESTION_MESSAGE, null,
                    new String[]{"Priority", "Random"}, "Priority");
            if (strategies[i] == null) {
                System.exit(0);
            }
        }
        this.model = new Table(playerValue, aiValue, strategies);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createTitledBorder("Top Card"));
        topCardLabel = new JLabel("Waiting for game to start", SwingConstants.CENTER);
        topCardLabel.setFont(topCardLabel.getFont().deriveFont(Font.BOLD, 20f));
        topPanel.add(topCardLabel, BorderLayout.CENTER);
        topPanel.setPreferredSize(new Dimension(800, 110));

        currentPlayerLabel = new JLabel("Current Player: -");
        currentPlayerLabel.setFont(currentPlayerLabel.getFont().deriveFont(Font.BOLD));
        statusLabel = new JLabel("Status: Ready");
        JPanel infoPanel = new JPanel(new GridLayout(2, 1));
        infoPanel.add(currentPlayerLabel);
        infoPanel.add(statusLabel);

        JPanel northPanel = new JPanel(new BorderLayout());
        JPanel themePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        themePanel.add(themeSwitch);
        northPanel.add(themePanel, BorderLayout.NORTH);
        themeSwitch.addActionListener(e -> {
            darkMode = themeSwitch.isSelected();
            applyTheme();
        });
        northPanel.add(topPanel, BorderLayout.CENTER);
        northPanel.add(infoPanel, BorderLayout.SOUTH);
        this.add(northPanel, BorderLayout.NORTH);

        cardsPanel = new JPanel();
        cardsPanel.setLayout(new BoxLayout(cardsPanel, BoxLayout.X_AXIS));
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JScrollPane cardScrollPane = new JScrollPane(cardsPanel,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        cardScrollPane.setBorder(BorderFactory.createTitledBorder("Your Cards"));
        this.add(cardScrollPane, BorderLayout.CENTER);

        drawCard = new JButton("Draw Card");
        drawCard.setActionCommand("DRAW");
        unoButton = new JButton("Call UNO!");
        unoButton.setActionCommand("UNO");
        playCard = new JButton("Next Round");
        playCard.setActionCommand("NEXT");

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 8));
        actionsPanel.add(drawCard);
        actionsPanel.add(unoButton);
        actionsPanel.add(playCard);
        actionsPanel.add(undoButton);
        actionsPanel.add(redoButton);
        actionsPanel.add(resumeButton);
        resumeButton.setEnabled(false);
        resumeButton.addActionListener(e -> {
            if (controller instanceof UnoController c) c.resumePlay();
            scheduleAITurn();
        });
        actionsPanel.add(newGameButton);
        createGameMenu();
        setGameControlsEnabled(true); // Save, Load and New Game are connected
        updateUndoRedoButtons(false, false);

        scoreboard = new JTextArea(3, 25);
        scoreboard.setEditable(false);
        scoreboard.setFocusable(false);
        scoreboard.setText("No scores yet");
        JScrollPane scoreScroll = new JScrollPane(scoreboard);
        scoreScroll.setBorder(BorderFactory.createTitledBorder("Scoreboard"));

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(actionsPanel, BorderLayout.NORTH);
        bottomPanel.add(scoreScroll, BorderLayout.SOUTH);
        this.add(bottomPanel, BorderLayout.SOUTH);

        this.setController(new UnoController(model, this));

        // Register GUI to receive updates from the model
        aiTimer.setRepeats(false);
        model.addUnoView(this);

        if (model.getTopCard().getType() == Face.Type.WILD || model.getTopCard().getType() == Face.Type.WILD_DRAW_TWO){
            // Pass the selected Wild card colour to the controller
            Face.Colour choice = chooseWildColour();
            if (choice == null) { dispose(); return; }
            ((UnoController) controller).setStartingWildColour(choice);
        }
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);
        this.setVisible(true);
        settingUp = false;
        scheduleAITurn();

    }

    /** Creates the Milestone 4 menu and keyboard shortcuts. */
    private void createGameMenu() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenu editMenu = new JMenu("Edit");
        configureCommand(newGameItem, "NEW_GAME", KeyEvent.VK_N);
        configureCommand(saveItem, "SAVE", KeyEvent.VK_S);
        configureCommand(loadItem, "LOAD", KeyEvent.VK_O);
        configureCommand(undoItem, "UNDO", KeyEvent.VK_Z);
        configureCommand(redoItem, "REDO", KeyEvent.VK_Y);
        configureCommand(newGameButton, "NEW_GAME", 0);
        configureCommand(undoButton, "UNDO", 0);
        configureCommand(redoButton, "REDO", 0);
        fileMenu.add(newGameItem);
        fileMenu.addSeparator();
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        editMenu.add(undoItem);
        editMenu.add(redoItem);
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        setJMenuBar(menuBar);
    }

    /** Routes new GUI commands to the existing controller. */
    private void configureCommand(AbstractButton control, String command, int key) {
        control.setActionCommand(command);
        if (control instanceof JMenuItem item && key != 0) {
            item.setAccelerator(KeyStroke.getKeyStroke(key, InputEvent.CTRL_DOWN_MASK));
        }
        control.addActionListener(e -> dispatchGameCommand(command));
    }

    /** Pauses automatic AI moves while a game-management command is processed. */
    private void dispatchGameCommand(String command) {
        if (!milestone4Ready || controller == null || gameCommandInProgress) return;
        gameCommandInProgress = true;
        aiTimer.stop();
        try {
            controller.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, command));
        } finally {
            gameCommandInProgress = false;
            scheduleAITurn();
        }
    }

    /**
     * Enables the new controls once the controller implements their commands.
     * @param enabled whether Milestone 4 commands are connected
     */
    public void setGameControlsEnabled(boolean enabled) {
        milestone4Ready = enabled;
        newGameButton.setEnabled(enabled);
        newGameItem.setEnabled(enabled);
        saveItem.setEnabled(enabled);
        loadItem.setEnabled(enabled);
        if (!enabled) updateUndoRedoButtons(false, false);
    }

    /**
     * Updates both the menu items and buttons after a history change.
     * @param canUndo whether a previous state exists
     * @param canRedo whether a subsequent state exists
     */
    public void updateUndoRedoButtons(boolean canUndo, boolean canRedo) {
        undoButton.setEnabled(milestone4Ready && canUndo);
        undoItem.setEnabled(undoButton.isEnabled());
        redoButton.setEnabled(milestone4Ready && canRedo);
        redoItem.setEnabled(redoButton.isEnabled());
    }

    /** @return selected save file, or null if cancelled */
    public File chooseSaveFile() {
        JFileChooser chooser = createSaveChooser();
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return null;
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".txt")) {
            file = new File(file.getPath() + ".txt");
        }
        if (file.exists() && JOptionPane.showConfirmDialog(this,
                "Replace the existing save file?", "Confirm Save",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return null;
        return file;
    }

    /** @return selected saved game, or null if cancelled */
    public File chooseLoadFile() {
        JFileChooser chooser = createSaveChooser();
        return chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION
                ? chooser.getSelectedFile() : null;
    }

    /** Creates a file chooser for UNO saved games. */
    private JFileChooser createSaveChooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("UNO saved games (*.txt, *.uno)", "txt", "uno"));
        return chooser;
    }

    /** @return true if the player confirms starting a new game */
    public boolean confirmNewGame() {
        return model.isGameOver() || JOptionPane.showConfirmDialog(this,
                "Start a new game? Current progress will be lost unless saved.",
                "New Game", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** @return true if the player confirms replacing the current game */
    public boolean confirmLoadGame() {
        return JOptionPane.showConfirmDialog(this,
                "Load a saved game and replace current progress?", "Load Game",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /**
     * Displays a game-management error.
     * @param message description of the error
     */
    public void showGameError(String message) {
        JOptionPane.showMessageDialog(this, message, "UNO Flip", JOptionPane.ERROR_MESSAGE);
    }

    /** Rebinds the view to a replacement table and refreshes its state.
     * @param replacement the restored or newly created model
     */
    public void replaceModel(Table replacement) {
        aiTimer.stop();
        model.removeUnoView(this);
        model = replacement;
        actingAI = null;
        previousDiscard = null;
        aiCardNames.clear();
        roundOverShown = false;
        model.addUnoView(this);
    }

    /**
     * Registers the controller for all existing and future buttons.
     * @param listener controller that handles ActionEvents
     */
    public void setController(ActionListener listener) {
        if (controller != null) {
            drawCard.removeActionListener(controller);
            unoButton.removeActionListener(controller);
            playCard.removeActionListener(controller);
        }
        controller = listener;
        if (controller != null) {
            drawCard.addActionListener(controller);
            unoButton.addActionListener(controller);
            playCard.addActionListener(controller);
        }
    }

    /**
     * Rebuilds the visible hand. Card indices are zero-based in PLAY commands.
     * @param hand cards held by the current player
     */
    public void updateCardDisplay(ArrayList<Card> hand) {
        cardsList.clear();
        cardsPanel.removeAll();
        if (hand != null) {
            for (int i = 0; i < hand.size(); i++) {
                Card selectedCard = hand.get(i);
                JButton button = formatButton(selectedCard);
                button.setActionCommand("PLAY " + i);
                button.addActionListener(e -> {
                    Card topCard = model.getTopCard();
                    if (topCard != null && !selectedCard.isPlayableOn(topCard)) {
                        JOptionPane.showMessageDialog(this,
                                "You cannot play " + selectedCard + " on " + topCard + ".",
                                "Invalid Card", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    statusLabel.setForeground(darkMode ? Color.WHITE : UIManager.getColor("Label.foreground"));
                    if (controller != null) controller.actionPerformed(e);
                });
                cardsList.add(button);
                cardsPanel.add(button);
                cardsPanel.add(Box.createHorizontalStrut(8));
            }
        }
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    /**
     * Creates and formats a Card button
     * @param card the card that the button will represent
     * @return the button
     */
    private JButton formatButton(Card card) {
        JButton button = new JButton("<html><center>" + card.toString().replace("_", " ") + "</center></html>");

        button.setOpaque(true);
        button.setContentAreaFilled(true);

        button.setBackground(card.getAWTColour());
        button.setForeground(card.getColour() == Face.Colour.BLUE ||
                card.getColour() == Face.Colour.RED ||
                (card.getColour() == Face.Colour.WILD && flipped)
                ? Color.WHITE : Color.BLACK);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 16f));

        button.setPreferredSize(cardDimension);
        button.setMinimumSize(cardDimension);
        button.setMaximumSize(cardDimension);
        button.setFocusPainted(false);

        return button;
    }

    /**
     * Refreshes the parts of the view for which the controller has data.
     */
    public void showGameState(Player player, Card topCard, List<Player> players, String status) {
        currentPlayerLabel.setText("Current Player: " + (player == null ? "-" : (player.getTurn() + 1)));
        topCardLabel.setText(topCard == null ? "No discard card" : topCard.toString().replace("_", " "));
        if (topCard != null) topCardLabel.setForeground(topCard.getAWTColour().equals(Color.WHITE)
                ? Color.BLACK : topCard.getAWTColour().darker());
        setStatusMessage(status);
        if (player != null) updateCardDisplay(new ArrayList<>(player.getHand()));
        else updateCardDisplay(new ArrayList<>());
        if (players != null) {
            StringBuilder scores = new StringBuilder();
            for (Player p : players) scores.append(p.getName()).append(": ").append(p.getPoints()).append("\n");
            scoreboard.setText(scores.toString());
        }
    }

    public void setStatusMessage(String message) {
        statusLabel.setText("Status: " + (message == null ? "" : message));
    }

    /**
     * Opens a modal colour dropdown. Returns null for Cancel or window close.
     * The controller must apply the returned colour to the model.
     * @return chosen colour, or null if selection was cancelled
     */
    public Face.Colour chooseWildColour() {
        return chooseWildColour(flipped);
    }

    /** Selects a wild colour for the specified side of a game. */
    public Face.Colour chooseWildColour(boolean flipped){
        String[] choices;
        if (flipped){
            choices = new String[]{"PINK", "TEAL", "ORANGE", "PURPLE"};
        } else {
            choices = new String[]{"RED", "GREEN", "BLUE", "YELLOW"};
        }
        Object choice = null;

        choice = JOptionPane.showInputDialog(
                this,
                "Choose a colour for the WILD CARD:",
                "WILD Colour Selection",
                JOptionPane.QUESTION_MESSAGE,
                null,
                choices,
                choices[0]);

        return choice == null ? null : Face.Colour.valueOf(choice.toString());
    }

    /**
     * Required by the existing UnoView interface. The current Table class does
     * not expose enough public state to refresh the GUI from this callback yet.
     * Once the model is refactored, call showGameState(...) with its state.
     */
    @Override
    public void handleStatusUpdate(UnoEvent event) {
        this.flipped = event.isFlipped();

        //this.model = table;
        // The controller/model must supply the current player, discard and scores.
        Player player = event.getCurrentPlayer();
        ArrayList<Card> hand = new ArrayList<>(player.getHand());

        // Update the current player label
        currentPlayerLabel.setText("Current Player: " + (player instanceof AIPlayer ? player.getName() : (player.getTurn() + 1)));

        // Update discard card
        Card topCard = event.getTopCard();
        topCardLabel.setText("Top Card: " + topCard.toString());
        topCardLabel.setForeground(topCard.getAWTColour());

        // Update Scoreboard
        StringBuilder scores = new StringBuilder();

        for (Player p : event.getPlayers()) {
            // Distinguish AI players from Human players
            if (p instanceof AIPlayer) {
                scores.append(p.getName()).append(": ");
            }
            else {
                scores.append("Player ").append(p.getTurn() + 1).append(": ");
            }
            scores.append(p.getPoints()).append(" points\n");
        }

        scoreboard.setText(scores.toString());

        boolean aiTurn = player instanceof AIPlayer && !event.isRoundOver() && !event.isGameOver();
        updateCardDisplay(aiTurn ? new ArrayList<>() : hand);
        for (JButton button : cardsList) button.setEnabled(!aiTurn && !event.isRoundOver() && !event.isGameOver());
        drawCard.setEnabled(!aiTurn && !event.isRoundOver() && !event.isGameOver());
        unoButton.setEnabled(drawCard.isEnabled());
        playCard.setEnabled(event.isRoundOver() && !event.isGameOver());
        applyTheme();

        if (event.isGameOver()) {
            setStatusMessage("Game Over!" + (milestone4Ready ? " Start a New Game to play again." : ""));
        }
        else if (event.isRoundOver()) {
            setStatusMessage("Round Over!");
        }
        else if (aiTurn) {
            setStatusMessage(player.getName() + "'s turn — choosing a card...");
        }
        else {
            setStatusMessage("Ready");
        }

        if (actingAI != null) {
            String name = actingAI.getName();
            String message = topCard != previousDiscard
                    ? name + " played " + aiCardNames.getOrDefault(topCard, topCard.toString())
                    : name + " drew a card.";
            actingAI = null;
            showAIMovePopup(name, message);
        }

        // Check whether the round or game has ended
        if (event.isRoundOver() && !roundOverShown) {
            roundOverShown = true;
            Player winner = null;

            for (Player p : event.getPlayers()) {
                if (p.getHand().isEmpty()) {
                    winner = p;
                    break;
                }
            }

            if (winner == null) {
                scheduleAITurn();
                return;
            }
            showWinnerCelebration(winner, event.isGameOver());
        }
        else if (!event.isRoundOver()) {
            roundOverShown = false;
        }
        scheduleAITurn();
    }

    /** Displays the completed AI move before allowing the next turn. */
    private void showAIMovePopup(String name, String message) {
        aiTimer.stop();
        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 24f));
        label.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        JOptionPane pane = new JOptionPane(label, JOptionPane.INFORMATION_MESSAGE);
        JDialog dialog = pane.createDialog(this, name + "'s Move");
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        if (darkMode) themeComponent(pane);
        Timer dismiss = new Timer(2000, e -> dialog.dispose());
        dismiss.setRepeats(false);
        dismiss.start();
        dialog.setVisible(true);
        dismiss.stop();
        dialog.dispose();
    }

    /** Schedules one AI move after the current event has finished. */
    private boolean historyPaused() {
        return controller instanceof UnoController c && c.isHistoryPaused();
    }

    /** Refreshes automatic play after a controller action. */
    public void refreshAITurn() { scheduleAITurn(); }

    private void scheduleAITurn() {
        resumeButton.setEnabled(historyPaused() && model.getCurrentPlayer() instanceof AIPlayer
                && !model.isRoundOver() && !model.isGameOver());
        if (!settingUp && !gameCommandInProgress && !historyPaused() && isDisplayable() && model.getCurrentPlayer() instanceof AIPlayer
                && !model.isRoundOver() && !model.isGameOver()) {
            if (!aiTimer.isRunning()) aiTimer.start();
        } else aiTimer.stop();
    }

    private void applyTheme() {
        themeComponent(getContentPane());
        if (getJMenuBar() != null) themeComponent(getJMenuBar());
        Card top = model.getTopCard();
        if (top != null) {
            Color c = top.getAWTColour();
            topCardLabel.setForeground(darkMode ?
                    (c.equals(Color.BLACK) ? Color.WHITE : c.brighter()) :
                    (c.equals(Color.WHITE) ? Color.BLACK : c.darker()));
        }
        repaint();
    }

    private void themeComponent(Component component) {
        if (cardsList.contains(component)) return;
        Color background = darkMode ? new Color(35, 37, 42) : UIManager.getColor("Panel.background");
        Color foreground = darkMode ? new Color(235, 235, 235) : UIManager.getColor("Label.foreground");
        component.setBackground(background);
        component.setForeground(foreground);
        if (component instanceof JButton) component.setBackground(darkMode ? new Color(65, 68, 75) : UIManager.getColor("Button.background"));
        if (component instanceof JComponent jc && jc.getBorder() instanceof javax.swing.border.TitledBorder border)
            border.setTitleColor(foreground);
        if (component instanceof Container container)
            for (Component child : container.getComponents()) themeComponent(child);
    }

    /**
     * Displays a celebration when a player wins a round or game
     *
     */
    private void showWinnerCelebration(Player winner, boolean gameOver) {
        JPanel panel = new JPanel(new GridLayout(5,1,0,10));

        // Create the emojis
        JLabel emoji = new JLabel(gameOver ? "\uD83C\uDF89 \uD83C\uDFC6 \uD83C\uDF89" : "\uD83C\uDF89 \uD83C\uDF8A \uD83C\uDF89",
                SwingConstants.CENTER);
        emoji.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));

        JLabel celebration = new JLabel(gameOver ? "CHAMPION!" : "Congratulations!", SwingConstants.CENTER);

        celebration.setFont(new Font("Arial", Font.BOLD, 32));
        celebration.setForeground(gameOver ? new Color(184, 134, 11) : new Color(22,128,56));

        JLabel message = new JLabel("Player" + (winner.getTurn() + 1)
                + (gameOver ? " wins the game!" : " wins the round"), SwingConstants.CENTER);

        message.setFont(new Font("Arial", Font.BOLD, 32));
        message.setForeground(Color.BLUE);

        JLabel score = new JLabel((gameOver ? "Final Score: " : "Total Score: ")
                + winner.getPoints() + " points", SwingConstants.CENTER);

        score.setFont(new Font("Arial", Font.BOLD, 20));

        JLabel instructions = new JLabel(gameOver ? "Click New Game to play again." : "Click Next Round to continue.",
                SwingConstants.CENTER);

        panel.add(emoji);
        panel.add(celebration);
        panel.add(message);
        panel.add(score);
        panel.add(instructions);

        Color[] colours = {
                Color.RED,
                Color.BLUE,
                new Color(184, 134, 11),
                new Color(22,128,56),
        };

        Timer animation = new Timer(500, e-> {
            int index = java.util.Arrays.asList(colours).indexOf(celebration.getForeground());

            celebration.setForeground(colours[(index + 1) % colours.length]);
        });

        animation.start();
        JOptionPane.showMessageDialog(this, panel, gameOver ? "Game Winner" : "Round Winner", JOptionPane.PLAIN_MESSAGE);
        animation.stop();
    }

    /** Kept for compatibility with the original UnoFrame API. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UnoFrame());
    }
}