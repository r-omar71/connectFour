import java.awt.Color;

// The state that ThemeManager holds: each theme is a set of UI colours
public enum Theme {

    //     name     background                board                    emptyCell                 text                      subText                    buttonBackground
    DARK ("Dark",  new Color(10, 10, 28),    new Color(25, 70, 185),  new Color(10, 10, 28),    Color.WHITE,              new Color(160, 160, 200), new Color(25, 25, 55)),
    LIGHT("Light", new Color(240, 240, 245), new Color(25, 70, 185),  new Color(240, 240, 245), new Color(30, 30, 40),    new Color(90, 90, 110),   new Color(225, 225, 235)),
    OCEAN("Ocean", new Color(8, 40, 60),     new Color(0, 120, 140),  new Color(8, 40, 60),     new Color(220, 245, 250), new Color(130, 190, 205), new Color(15, 60, 85));

    private final String displayName;
    private final Color background;
    private final Color board;
    private final Color emptyCell;
    private final Color text;
    private final Color subText;
    private final Color buttonBackground;

    Theme(String displayName, Color background, Color board, Color emptyCell,
          Color text, Color subText, Color buttonBackground) {
        this.displayName = displayName;
        this.background = background;
        this.board = board;
        this.emptyCell = emptyCell;
        this.text = text;
        this.subText = subText;
        this.buttonBackground = buttonBackground;
    }

    public String getDisplayName()     { return displayName; }
    public Color getBackground()       { return background; }
    public Color getBoard()            { return board; }
    public Color getEmptyCell()        { return emptyCell; }
    public Color getText()             { return text; }
    public Color getSubText()          { return subText; }
    public Color getButtonBackground() { return buttonBackground; }

    // The theme that comes after this one (used by the "Change Theme" button)
    public Theme next() {
        Theme[] all = values();
        return all[(ordinal() + 1) % all.length];
    }
}