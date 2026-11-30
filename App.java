package ru.guu;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

public class App extends Application {
    private Circle circle;
    private Timeline spiralAnimation;
    private DoubleProperty progress;
    private Button pauseButton;
    private Label statusLabel;
    private StackPane animationPane;

    @Override
    public void start(Stage stage) {
        circle = new Circle(22, Color.CORAL);
        circle.getStyleClass().add("circle");

        animationPane = new StackPane(circle);
        animationPane.setMinSize(520, 340);
        animationPane.setPrefSize(520, 340);
        animationPane.getStyleClass().add("animation-pane");

        Button startButton = new Button("Запустить спираль");
        startButton.getStyleClass().add("button");
        pauseButton = new Button("Пауза / Продолжить");
        pauseButton.getStyleClass().add("button");
        pauseButton.setDisable(true);
        statusLabel = new Label("Состояние: Готово");
        statusLabel.getStyleClass().add("status-label");

        startButton.setOnAction(event -> startAnimation());
        pauseButton.setOnAction(event -> togglePause());

        HBox controls = new HBox(12, startButton, pauseButton);
        controls.setAlignment(Pos.CENTER);
        VBox root = new VBox(18, new Label("Анимация круга по спирали"), animationPane, controls, statusLabel);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.getStyleClass().add("root");

        Scene scene = new Scene(root, 600, 500);
        var css = getClass().getResource("/ru/guu/styles.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        } else {
            System.err.println("Не найден файл styles.css");
        }

        // Один объект Timeline управляет всем движением и используется повторно.
        progress = new SimpleDoubleProperty(0);
        progress.addListener((observable, oldValue, newValue) -> updateCircle(newValue.doubleValue()));
        spiralAnimation = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(progress, 0)),
                new KeyFrame(Duration.seconds(5), new KeyValue(progress, 1, Interpolator.LINEAR))
        );
        spiralAnimation.setOnFinished(event -> {
            statusLabel.setText("Состояние: Завершено");
            pauseButton.setDisable(true);
            pauseButton.setText("Пауза / Продолжить");
        });

        stage.setTitle("Лабораторная работа №14 — Анимация и стилизация");
        stage.setScene(scene);
        stage.show();
    }

    private void startAnimation() {
        // Останавливаем прежний запуск и возвращаем круг в исходное состояние.
        spiralAnimation.stop();
        progress.set(0);
        circle.setScaleX(1);
        circle.setScaleY(1);
        circle.setOpacity(1);
        updateCircle(0);
        pauseButton.setDisable(false);
        pauseButton.setText("Пауза / Продолжить");
        statusLabel.setText("Состояние: Выполняется");
        spiralAnimation.playFromStart();
    }

    private void togglePause() {
        if (spiralAnimation.getStatus() == javafx.animation.Animation.Status.RUNNING) {
            spiralAnimation.pause();
            statusLabel.setText("Состояние: Пауза");
        } else if (spiralAnimation.getStatus() == javafx.animation.Animation.Status.PAUSED) {
            spiralAnimation.play(); // Продолжаем с текущего положения, не с начала.
            statusLabel.setText("Состояние: Выполняется");
        }
    }

    private void updateCircle(double t) {
        double centerX = animationPane.getWidth() / 2.0;
        double centerY = animationPane.getHeight() / 2.0;
        double maxRadius = Math.min(animationPane.getWidth(), animationPane.getHeight()) * 0.34;
        double radius = 8 + maxRadius * t;
        double angle = 2 * Math.PI * 3 * t;
        double x = radius * Math.cos(angle);
        double y = radius * Math.sin(angle);

        // Координаты вычисляются от центра панели на каждом кадре.
        circle.setTranslateX(x);
        circle.setTranslateY(y);
        circle.setScaleX(1 + 0.4 * t);
        circle.setScaleY(1 + 0.4 * t);
        circle.setOpacity(1 - 0.35 * t);
    }

    @Override
    public void stop() {
        if (spiralAnimation != null) {
            spiralAnimation.stop();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
