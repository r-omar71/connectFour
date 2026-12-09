import javax.swing.*;

// Game menu with Save Game and Load Game (Memento)
// also an observer so the text colour changes with the theme
public class GameMenu extends JMenu implements Observer {

    private final ThemeManager themeManager;
    private final BoardPanel boardPanel;       // calls saveGame / loadGame
    private final GameSaveManager saveManager; // only used to know how many saves there are
    private final JMenu loadMenu;

    public GameMenu(ThemeManager themeManager, BoardPanel boardPanel, GameSaveManager saveManager) {
        super("Game");
        this.themeManager = themeManager;
        this.boardPanel = boardPanel;
        this.saveManager = saveManager;

        // save button
        JMenuItem saveItem = new JMenuItem("Save Game");
        saveItem.addActionListener(e -> {
            if (boardPanel.saveGame()) {
                rebuildLoadMenu();
            } else {
                JOptionPane.showMessageDialog(boardPanel, "The game is over, there is nothing to save.");
            }
        });

        // load list, one item for each save
        loadMenu = new JMenu("Load Game");
        rebuildLoadMenu();

        add(saveItem);
        add(loadMenu);

        this.themeManager.attach(this);
        update();
    }

    // refresh the load list (Save 1, Save 2, ...)
    private void rebuildLoadMenu() {
        loadMenu.removeAll();
        if (saveManager.getSaveCount() == 0) {
            JMenuItem empty = new JMenuItem("No saved games");
            empty.setEnabled(false);
            loadMenu.add(empty);
            return;
        }
        for (int i = 0; i < saveManager.getSaveCount(); i++) {
            int index = i;
            JMenuItem item = new JMenuItem("Save " + (i + 1));
            item.addActionListener(e -> {
                if (!boardPanel.loadGame(index)) {
                    JOptionPane.showMessageDialog(boardPanel, "Wait for the AI to finish its move, then load.");
                }
            });
            loadMenu.add(item);
        }
    }

    // when the theme changes
    @Override
    public void update() {
        setForeground(themeManager.getState().getText());
    }
}
