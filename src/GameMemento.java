// Memento class
// saves the state of the game so we can go back to it later
public class GameMemento {

    // saved state
    private final Cell[][] grid;
    private final boolean playerOneTurn;  // true if it was player one's turn
    private final Cell winner;            // null if no one won yet
    private final boolean draw;

    public GameMemento(Cell[][] gridSave, boolean playerOneTurn, Cell winner, boolean draw) {
        // we copy each row, if we save the same array the save will change when we play
        this.grid = new Cell[gridSave.length][];
        for (int row = 0; row < gridSave.length; row++) {
            this.grid[row] = gridSave[row].clone();
        }
        this.playerOneTurn = playerOneTurn;
        this.winner = winner;
        this.draw = draw;
    }

    // getters (used by GameFacade when loading)
    public Cell[][] getSavedGrid()     { return grid; }
    public boolean isPlayerOneTurn()   { return playerOneTurn; }
    public Cell getSavedWinner()       { return winner; }
    public boolean isSavedDraw()       { return draw; }
}
