package com.example.dice3d;

import javafx.application.Application;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class DiceApp extends Application {
    
    private DiceController controller;
    
    @Override
    public void start(Stage primaryStage) {
        controller = new DiceController();
        
        // Основной контейнер
        BorderPane root = new BorderPane();
        root.setCenter(controller.getView());
        
        // Панель управления
        VBox controlPanel = createControlPanel();
        root.setRight(controlPanel);
        
        // Кнопка броска
        HBox bottomPanel = createBottomPanel();
        root.setBottom(bottomPanel);
        
        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(getClass().getResource("/style.css") != null ? 
            getClass().getResource("/style.css").toExternalForm() : "");
        
        // Добавляем обработчик колесика мыши для зума
        scene.addEventFilter(ScrollEvent.SCROLL, event -> {
            double delta = event.getDeltaY() > 0 ? 0.9 : 1.1;
            controller.zoom(delta);
            event.consume();
        });
        
        primaryStage.setTitle("3D Dice - Игральный кубик");
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // Запускаем анимацию для поворотов при броске
        controller.startAnimation();
    }
    
    private VBox createControlPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #2c3e50; -fx-border-color: #34495e;");
        panel.setPrefWidth(250);
        
        Label title = new Label("Настройки освещения");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        
        // Регулировка затухания
        Label attenuationLabel = new Label("Затухание света:");
        attenuationLabel.setStyle("-fx-text-fill: #ecf0f1;");
        Slider attenuationSlider = new Slider(0, 0.5, 0.1);
        attenuationSlider.setShowTickLabels(true);
        attenuationSlider.setShowTickMarks(true);
        attenuationSlider.setMajorTickUnit(0.1);
        attenuationSlider.setMinorTickCount(5);
        attenuationSlider.setBlockIncrement(0.01);
        
        Label attenuationValue = new Label("0.10");
        attenuationValue.setStyle("-fx-text-fill: #ecf0f1;");
        
        attenuationSlider.valueProperty().addListener((obs, old, val) -> {
            double value = val.doubleValue();
            attenuationValue.setText(String.format("%.2f", value));
            controller.setAttenuation(value);
        });
        
        HBox attenuationRow = new HBox(10, attenuationSlider, attenuationValue);
        
        // Регулировка фонового света
        Label ambientLabel = new Label("Фоновое освещение:");
        ambientLabel.setStyle("-fx-text-fill: #ecf0f1;");
        Slider ambientSlider = new Slider(0, 1, 0.3);
        ambientSlider.setShowTickLabels(true);
        ambientSlider.setShowTickMarks(true);
        ambientSlider.setMajorTickUnit(0.2);
        ambientSlider.setMinorTickCount(4);
        
        Label ambientValue = new Label("0.30");
        ambientValue.setStyle("-fx-text-fill: #ecf0f1;");
        
        ambientSlider.valueProperty().addListener((obs, old, val) -> {
            double value = val.doubleValue();
            ambientValue.setText(String.format("%.2f", value));
            controller.setAmbientLight(value);
        });
        
        HBox ambientRow = new HBox(10, ambientSlider, ambientValue);
        
        // Регулировка яркости точечного источника
        Label intensityLabel = new Label("Яркость света:");
        intensityLabel.setStyle("-fx-text-fill: #ecf0f1;");
        Slider intensitySlider = new Slider(0, 2, 1);
        intensitySlider.setShowTickLabels(true);
        intensitySlider.setShowTickMarks(true);
        intensitySlider.setMajorTickUnit(0.5);
        
        Label intensityValue = new Label("1.00");
        intensityValue.setStyle("-fx-text-fill: #ecf0f1;");
        
        intensitySlider.valueProperty().addListener((obs, old, val) -> {
            double value = val.doubleValue();
            intensityValue.setText(String.format("%.2f", value));
            controller.setLightIntensity(value);
        });
        
        HBox intensityRow = new HBox(10, intensitySlider, intensityValue);
        
        panel.getChildren().addAll(
            title,
            new Separator(),
            attenuationLabel, attenuationRow,
            ambientLabel, ambientRow,
            intensityLabel, intensityRow
        );
        
        return panel;
    }
    
    private HBox createBottomPanel() {
        HBox panel = new HBox(20);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #34495e;");
        
        Button throwButton = new Button("🎲 БРОСИТЬ КУБИК 🎲");
        throwButton.setStyle(
            "-fx-font-size: 18px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-color: #e74c3c; " +
            "-fx-text-fill: white; " +
            "-fx-padding: 10 30 10 30; " +
            "-fx-background-radius: 25;"
        );
        throwButton.setOnAction(e -> controller.throwDice());
        
        Label infoLabel = new Label("Управление: перетаскивание мышью - поворот | колесико мыши - масштаб");
        infoLabel.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 12px;");
        
        panel.getChildren().addAll(throwButton, infoLabel);
        
        return panel;
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}