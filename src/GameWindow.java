import javax.swing.*;
import java.util.Random;

public class GameWindow extends JFrame {

    private final ThemeManager themeManager;

    public GameWindow(ThemeManager themeManager) {
        this.themeManager = themeManager;

        setTitle("Connect 4");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // Show mode selection dialog.
        // "Change Theme" switches the theme and shows the dialog again with the new colours
        int mode;
        do {
            DialogBuilder modeBuilder = new ChoiceDialogBuilder(this, themeManager.getState());
            ModeDialog modeDialog = new ModeDialog(modeBuilder);
            mode = modeDialog.construct();
            if (mode == ModeDialog.CHANGE_THEME) {
                themeManager.setState(themeManager.getState().next());
            }
        } while (mode == ModeDialog.CHANGE_THEME);

        if (mode == ModeDialog.CANCELLED) {
            System.exit(0);
        }

        // Randomly assign colours to players
        boolean firstIsRed = new Random().nextBoolean();
        Cell colourOne = firstIsRed ? Cell.R : Cell.Y;
        Cell colourTwo = firstIsRed ? Cell.Y : Cell.R;

        // Build players based on chosen mode
        int difficulty = 0;
        if (mode == ModeDialog.HUMAN_VS_AI ) {
            DialogBuilder difficultyBuilder = new ChoiceDialogBuilder(this, themeManager.getState());
            DifficultyDialog difficultyDialog = new DifficultyDialog(difficultyBuilder);
            difficulty = difficultyDialog.construct();
            if (difficulty == DifficultyDialog.CANCELLED) {
                System.exit(0);
            }
        }

        // Decide what type of player sits in each seat (game rules)
            int typeOne, typeTwo, aiLevel;
            switch (mode) {
                case ModeDialog.HUMAN_VS_AI:
                    typeOne = PlayerFactory.HUMAN;
                    typeTwo = PlayerFactory.AI;
                    aiLevel = difficulty;
                break;
                case ModeDialog.AI_VS_AI:
                    typeOne = PlayerFactory.AI;
                    typeTwo = PlayerFactory.AI;
                    aiLevel = 3;
                break;
                default: // HUMAN_VS_HUMAN
                    typeOne = PlayerFactory.HUMAN;
                    typeTwo = PlayerFactory.HUMAN;
                    aiLevel = 0;
            }

             // Ask the factory to create them (object creation)
            Player playerOne = PlayerFactory.createPlayer(typeOne, colourOne, aiLevel);
            Player playerTwo = PlayerFactory.createPlayer(typeTwo, colourTwo, aiLevel);
        


        GameFacade game = new GameFacade(playerOne, playerTwo);
        GameSaveManager saveManager = new GameSaveManager();   // caretaker
        BoardPanel boardPanel = new BoardPanel(game, themeManager, saveManager);
        add(boardPanel);

        SettingsMenuBar menuBar = new SettingsMenuBar(themeManager);
        menuBar.add(new GameMenu(themeManager, boardPanel, saveManager), 0);   // put Game before Settings
        setJMenuBar(menuBar);
        pack();
        setLocationRelativeTo(null);
    }
}