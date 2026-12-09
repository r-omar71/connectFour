import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Client: talks to GameFacade only, never to Board directly
// Observer: redraws itself with the new colours when the theme changes
// Memento: client, does the save and load
public class BoardPanel extends JPanel implements Observer {

    private static final int CELL_SIZE = 100;
    private static final int ROWS = 6;
    private static final int COLS = 7;
    private static final int HEADER_HEIGHT = 100;

    private final GameFacade game;   // the Facade
    private final ThemeManager themeManager;   // the Subject
    private Theme theme;                       // observerState
    private final GameSaveManager saveManager; // caretaker
    private boolean aiThinking = false;        // true while the AI is choosing its move
    private int hoveredCol = -1;     // UI only: which column the mouse is over

    public BoardPanel(GameFacade game, ThemeManager themeManager, GameSaveManager saveManager){
        this.game = game;
        this.saveManager = saveManager;
        this.themeManager = themeManager;
        this.themeManager.attach(this);           // subscribe to theme changes
        this.theme = themeManager.getState();     // start with the current theme

        setPreferredSize(new Dimension(COLS * CELL_SIZE, ROWS * CELL_SIZE + HEADER_HEIGHT));
        setBackground(theme.getBackground());

        // Mouse click: a human chooses a column
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (game.isGameOver())
                     return;
                if (!(game.getCurrentPlayer() instanceof HumanPlayer))
                     return;

                int col = e.getX() / CELL_SIZE;
                if (col < 0 || col >= COLS) 
                    return;

                ((HumanPlayer) game.getCurrentPlayer()).setPendingMove(col);
                processTurn();
            }
        });

        // Mouse move: update the hover indicator
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int col = e.getX() / CELL_SIZE;
                if (col != hoveredCol) {
                    hoveredCol = (col >= 0 && col < COLS) ? col : -1;
                    repaint();
                }
            }
        });

        // Start the first turn (needed if the first player is AI)
        SwingUtilities.invokeLater(this::processTurn);
    }

    // Called by ThemeManager whenever the theme changes
    @Override
    public void update() {
        theme = themeManager.getState();
        setBackground(theme.getBackground());
        repaint();
    }

    // Memento: Save Game.
    // we don't save if the game already ended
    public boolean saveGame() {
        if (game.isGameOver())
            return false;
        saveManager.addMemento(game.storeInMemento());
        return true;
    }

    // Memento: Load Game.
    // can't load while the AI is thinking, or its move will be played on the loaded board
    public boolean loadGame(int index) {
        if (aiThinking)
            return false;
        game.restoreFromMemento(saveManager.getMemento(index));
        repaint();
        processTurn();   // if it's the AI's turn it plays
        return true;
    }

        // Runs one turn: Human (already clicked) or AI (thinks in background)
    private void processTurn() {
        if (game.isGameOver()) 
            return;

        if (game.getCurrentPlayer() instanceof HumanPlayer) {
            HumanPlayer human = (HumanPlayer) game.getCurrentPlayer();
            if (!human.hasPendingMove()) 
                return;

            int col = game.requestMove();
            if (game.playMove(col)) {      // false = column full, do nothing
                afterMove();
            }

        } else {
            SwingWorker<Integer, Void> worker = new SwingWorker<>() {
                @Override
                protected Integer doInBackground() {
                    // runs on background thread so UI doesn't freeze
                    return game.requestMove();
                }

                @Override
                protected void done() {
                    // runs back on UI thread when AI is done thinking
                    aiThinking = false;
                    try {
                        if (game.playMove(get())) {   // false = invalid move, do nothing
                            afterMove();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            };
            aiThinking = true;
            worker.execute();
        }
    }

        // UI-only reaction after a move (the logic itself is inside the Facade)
    private void afterMove() {
        repaint();
        if (game.isGameOver()) {
            showGameOverDialog();
        } else {
            processTurn();   // trigger next turn in case it's AI
        }
    }

    // Game Over window (Builder from Stage 1) + Play Again / Quit
    private void showGameOverDialog() {
        SwingUtilities.invokeLater(() -> {
            String message = game.isDraw() ? "It's a draw!" :
                    (game.getWinner() == Cell.R ? "Red" : "Yellow") + " wins!";
            Window window = SwingUtilities.getWindowAncestor(this);
            DialogBuilder gameOverBuilder = new ChoiceDialogBuilder(window, theme);
            GameOverDialog gameOverDialog = new GameOverDialog(gameOverBuilder);
            int choice = gameOverDialog.construct(message);
            if (choice == GameOverDialog.PLAY_AGAIN) {
                game.reset();
                repaint();
                processTurn();
            } else {
                System.exit(0);
            }
        });
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawHeader(g2);
        drawHoverIndicator(g2);
        drawBoard(g2);
    }

    private void drawHeader(Graphics2D g2) {
        // Title
        g2.setColor(theme.getText());
        g2.setFont(new Font("Georgia", Font.BOLD, 30));
        FontMetrics titleMetrics = g2.getFontMetrics();
        String title = "CONNECT FOUR";
        int titleX = (COLS * CELL_SIZE - titleMetrics.stringWidth(title)) / 2;
        g2.drawString(title, titleX, 40);

        // Status
        String status;
        Color statusColor;

        if (game.getWinner() != null) {
            status = (game.getWinner() == Cell.R ? "Red" : "Yellow") + " wins!";
            statusColor = game.getWinner() == Cell.R ? new Color(220, 60, 60) : new Color(240, 200, 40);
        } else if (game.isDraw()) {
            status = "It's a draw!";
            statusColor = theme.getSubText();
        } else {
            String playerLabel = game.getCurrentPlayer().getColour() == Cell.R ? "Red" : "Yellow";
            status = playerLabel + "'s turn";
            statusColor = game.getCurrentPlayer().getColour() == Cell.R
                    ? new Color(220, 60, 60)
                    : new Color(240, 200, 40);
        }

        // Coloured dot
        g2.setColor(statusColor);
        int dotX = COLS * CELL_SIZE / 2 - 110;
        g2.fillOval(dotX, 54, 18, 18);

        // Status text
        g2.setFont(new Font("Georgia", Font.PLAIN, 18));
        g2.drawString(status, dotX + 26, 68);
    }

        private void drawHoverIndicator(Graphics2D g2) {
        if (hoveredCol < 0 || game.isGameOver()) return;
        if (!(game.getCurrentPlayer() instanceof HumanPlayer)) return;

        Color playerColor = game.getCurrentPlayer().getColour() == Cell.R
                ? new Color(220, 60, 60, 160)
                : new Color(240, 200, 40, 160);

        g2.setColor(playerColor);
        g2.fillOval(
                hoveredCol * CELL_SIZE + 10,
                HEADER_HEIGHT - CELL_SIZE + 10,
                CELL_SIZE - 20,
                CELL_SIZE - 20
        );
    }

    private void drawBoard(Graphics2D g2) {
        // Board shadow
        g2.setColor(new Color(0, 0, 0, 80));
        g2.fillRoundRect(6, HEADER_HEIGHT + 6, COLS * CELL_SIZE, ROWS * CELL_SIZE, 18, 18);

        // Board background
        g2.setColor(theme.getBoard());
        g2.fillRoundRect(0, HEADER_HEIGHT, COLS * CELL_SIZE, ROWS * CELL_SIZE, 18, 18);

        // Cells
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Cell cell = game.getCell(row, col);

                // Cell shadow
                g2.setColor(new Color(0, 0, 0, 60));
                g2.fillOval(
                        col * CELL_SIZE + 11,
                        HEADER_HEIGHT + row * CELL_SIZE + 11,
                        CELL_SIZE - 20,
                        CELL_SIZE - 20
                );

                if (cell == Cell.R) {
                    g2.setColor(new Color(220, 60, 60));
                } else if (cell == Cell.Y) {
                    g2.setColor(new Color(240, 200, 40));
                } else {
                    g2.setColor(theme.getEmptyCell());
                }

                g2.fillOval(
                        col * CELL_SIZE + 10,
                        HEADER_HEIGHT + row * CELL_SIZE + 10,
                        CELL_SIZE - 20,
                        CELL_SIZE - 20
                );

                // Shine effect on empty cells
                if (cell == Cell.EMPTY) {
                    g2.setColor(new Color(255, 255, 255, 15));
                    g2.fillOval(
                            col * CELL_SIZE + 18,
                            HEADER_HEIGHT + row * CELL_SIZE + 14,
                            (CELL_SIZE - 20) / 2,
                            (CELL_SIZE - 20) / 3
                    );
                }
            }
        }
    }
}