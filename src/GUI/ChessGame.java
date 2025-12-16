package GUI;

import ChessCore.Move;

import java.util.Stack;

// Originator
public class ChessGame {
    private String currentState;
    private Stack<Memento> history = new Stack<>();

    public void makeMove(Move move) {
        // Execute the move
        // Save the state in a memento
        history.push(new Memento(currentState));
    }

    public void undo() {
        if (!history.isEmpty()) {
            Memento memento = history.pop();

            currentState = memento.getState();
        }
    }

}
