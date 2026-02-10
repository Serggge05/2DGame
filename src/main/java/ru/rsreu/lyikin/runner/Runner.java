package ru.rsreu.lyikin;

public class Runner {

    public static void main(String[] args) {

        Model model = new Model();
        Controller controller = new Controller(model);

        controller.startGame();

    }
}
