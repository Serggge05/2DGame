package ru.rsreu.lyikin;

import java.util.ArrayList;
import java.util.List;

public class Controller {

    private Model model;
    private List<GameStateListener> listeners = new ArrayList<>();

    public Controller(Model model) {
        this.model = model;
    }

    public Model getModel() {
        return model;
    }

    public void startGame() {
        model.startGame();
        notifyGameStateChanged();
    }

    public void stopGame() {
        model.stopGame();
        notifyGameStateChanged();
    }

    public void pauseGame() {
        model.pauseGame();
        notifyGameStateChanged();
    }

    public void movePlayer(int deltaX, int deltaY) {
        model.movePlayer(deltaX, deltaY);
        notifyGameStateChanged();
    }

    public void repairFunction() {
        model.repairFunction();
        notifyGameStateChanged();
    }


    private void notifyGameStateChanged() {
        for (GameStateListener listener : listeners) {
            listener.onGameStateChanged();
        }
    }


}
