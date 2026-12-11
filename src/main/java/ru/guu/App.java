package ru.guu;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** ЛЗ15. Окно игры: управление стрелками, счёт, статистика столкновений, перезапуск. */
public class App extends Application {

    private final Game game = new Game();
    private final Label scoreLabel = new Label();
    private final Label collisionsLabel = new Label();
    private final BorderPane root = new BorderPane();

    @Override
    public void start(Stage stage) {
        Label rules = new Label("Стрелки — движение на один шаг. Очко — за каждое перемещение без столкновения. "
                + "Столкновение с красным квадратом: сброс позиции и счёта партии.");
        rules.setWrapText(true);

        Button restart = new Button("Начать заново");
        restart.setFocusTraversable(false);     // кнопка не перехватывает стрелки
        restart.setOnAction(e -> {
            game.reset();                        // статистика столкновений не меняется
            updateLabels();
            root.requestFocus();
        });

        HBox stats = new HBox(20, scoreLabel, collisionsLabel, restart);
        stats.setAlignment(Pos.CENTER_LEFT);

        VBox top = new VBox(6, rules, stats);
        top.setPadding(new Insets(8));

        root.setTop(top);
        root.setCenter(game.getField());
        root.setFocusTraversable(true);

        Scene scene = new Scene(root, Game.WIDTH + 20, Game.HEIGHT + 90);
        // клавиши обрабатываются на сцене: работают, пока окно активно
        scene.setOnKeyPressed(e -> {
            game.handleKeyPress(e.getCode());
            updateLabels();
            e.consume();
        });

        updateLabels();
        stage.setTitle("Лабораторная 15: игра на JavaFX");
        stage.setScene(scene);
        stage.show();
        root.requestFocus();
    }

    private void updateLabels() {
        scoreLabel.setText("Счёт партии: " + game.getScore());
        collisionsLabel.setText("Столкновений за сеанс: " + game.getCollisions());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
