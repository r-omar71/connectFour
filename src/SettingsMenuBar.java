import javax.swing.*;

// Observer: the Settings > Theme menu bar.
// Choosing a theme changes the Subject's state, and the bar recolours itself when notified.
public class SettingsMenuBar extends JMenuBar implements Observer {

    private final ThemeManager themeManager;   // the Subject
    private final JMenu settingsMenu;

    public SettingsMenuBar(ThemeManager themeManager) {
        this.themeManager = themeManager;

        settingsMenu = new JMenu("Settings");
        JMenu themeMenu = new JMenu("Theme");
        ButtonGroup group = new ButtonGroup();

        for (Theme t : Theme.values()) {
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(t.getDisplayName());
            item.setSelected(t == themeManager.getState());
            item.addActionListener(e -> themeManager.setState(t));
            group.add(item);
            themeMenu.add(item);
        }

        settingsMenu.add(themeMenu);
        add(settingsMenu);

        this.themeManager.attach(this);   // subscribe to theme changes
        update();                         // apply the current theme
    }

    // Called by ThemeManager whenever the theme changes
    @Override
    public void update() {
        Theme theme = themeManager.getState();
        setBackground(theme.getBackground());
        settingsMenu.setForeground(theme.getText());
    }
}