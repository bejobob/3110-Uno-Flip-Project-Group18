import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Swing view for the UNO game. Displays the game state and sends mouse
 * actions to a controller; it does not change the model directly.
 *
 * @author Noah Bruce 101352106
 * @author Benjamin Kealey 101339153 (but mostly Noah, like really mostly him)
 * @version November 15 2026
 */
public class UnoFrame extends JFrame implements UnoView {
    private final List<JButton> cardsList;
    private final JButton drawCard;
    private final JButton playCard; // "Next Player" button (kept for compatibility)
    private final JButton unoButton;
    private final Dimension cardDimension = new Dimension(200, 280);
    Table model;
    private boolean roundOverShown = false;
    private boolean flipped = false;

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
                new String[]{"2", "3", "4"},
                "2"
        );

        if (playerCount == null) {
            JOptionPane.showMessageDialog(this, "Game cancelled.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
            System.exit(0);
        }

        int playerValue = Integer.parseInt(playerCount);
        String[] aiOptions = new String[5 - playerValue];
        for (int i = 0; i < aiOptions.length; i++) {
            aiOptions[i] = String.valueOf(i);
        }

        String aiCount = (String) JOptionPane.showInputDialog(
                null,
                "Select AI player count:",
                "Select",
                JOptionPane.PLAIN_MESSAGE,
                null,
                aiOptions,
                "0"
        );
        
        if (aiCount == null) {
            JOptionPane.showMessageDialog(this, "Game cancelled.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
            System.exit(0);
        }
        
        int aiValue = Integer.parseInt(aiCount);
        this.model = new Table(playerValue, aiValue);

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
        model.addUnoView(this);
        
        if (model.getTopCard().getType() == Face.Type.WILD || model.getTopCard().getType() == Face.Type.WILD_DRAW_TWO){
            Face.Colour colour = chooseWildColour();

            while (colour == null) {
                colour = chooseWildColour();
            }

            // Pass the selected Wild card colour to the controller
            ((UnoController) controller).setStartingWildColour(colour);
        }
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);
        this.setVisible(true);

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
                    statusLabel.setForeground(UIManager.getColor("Label.foreground"));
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
        currentPlayerLabel.setText("Current Player: " + (player.getTurn() + 1));

        // Update discard card
        Card topCard = event.getTopCard();
        topCardLabel.setText("Top Card: " + topCard.toString());
        topCardLabel.setForeground(topCard.getAWTColour());

        // Update Scoreboard
        StringBuilder scores = new StringBuilder();

        for (Player p : event.getPlayers()) {
            scores.append("Player ").append(p.getTurn() + 1).append(": ");
            scores.append(p.getPoints()).append(" points\n");
        }

        scoreboard.setText(scores.toString());

        updateCardDisplay(hand);

        if (event.isGameOver()) {
            setStatusMessage("Game Over!");
        }
        else if (event.isRoundOver()) {
            setStatusMessage("Round Over!");
        }
        else {
            setStatusMessage("Ready");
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

            if (event.isGameOver()) {
                JOptionPane.showMessageDialog(this,
                        "Player " + (winner.getTurn() + 1) + " wins the game!"
                                + "\nFinal Score: " + winner.getPoints() + " points",
                        "Game Over",
                        JOptionPane.INFORMATION_MESSAGE);
            }
            else {
                JOptionPane.showMessageDialog(this,
                        "Player " + (winner.getTurn() + 1) + " wins the round!"
                                + "\nClick Next Round to continue.",
                        "Round Over",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }
        else if (!event.isRoundOver()) {
            roundOverShown = false;
        }
    }

    /** Kept for compatibility with the original UnoFrame API. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UnoFrame());
    }
}