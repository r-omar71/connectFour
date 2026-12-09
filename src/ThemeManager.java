import java.util.ArrayList;
import java.util.List;

// Subject: holds the current theme and the list of observers,
// and notifies all of them whenever the theme changes
public class ThemeManager {

    private final List<Observer> observers = new ArrayList<>();
    private Theme state;

    public ThemeManager(Theme initialTheme) {
        this.state = initialTheme;
    }

    public Theme getState() {
        return state;
    }

    public void setState(Theme state) {
        this.state = state;
        notifyAllObservers();
    }

    public void attach(Observer observer) {
        observers.add(observer);
    }

    public void detach(Observer observer) {
        observers.remove(observer);
    }

    private void notifyAllObservers() {
        for (Observer observer : observers) {
            observer.update();
        }
    }
}