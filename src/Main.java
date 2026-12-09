import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        //Board.printBoard(grid);
        SwingUtilities.invokeLater(() -> {
            ThemeManager themeManager = new ThemeManager(Theme.DARK);   // the Subject
            GameWindow window = new GameWindow(themeManager);
            window.setVisible(true);
        });
    }
}