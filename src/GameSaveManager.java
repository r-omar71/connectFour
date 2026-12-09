import java.util.ArrayList;

// CareTaker class
// keeps the list of saved games, it doesn't change anything inside them
public class GameSaveManager {

    // list of saves (index 0 = Save 1)
    private final ArrayList<GameMemento> savedGames = new ArrayList<GameMemento>();

    // add a new save
    public void addMemento(GameMemento memento) {
        savedGames.add(memento);
    }

    // get the save the user picked
    public GameMemento getMemento(int index) {
        return savedGames.get(index);
    }

    // number of saves, GameMenu uses it to make the Load list
    public int getSaveCount() {
        return savedGames.size();
    }
}
