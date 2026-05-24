package com.example.dice3d;

import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class DiceController {
    
    private final DiceModel model;
    private final Group root;
    private final SubScene subScene;
    private final PerspectiveCamera camera;
    
    private double mouseXOld = 0;
    private double mouseYOld = 0;
    private double rotateX = 30;
    private double rotateY = 45;
    
    private Timeline throwAnimation;
    private boolean isThrowing = false;
    
    public DiceController() {
        model = new DiceModel();
        root = new Group();
        
        // Создаем сцену
        subScene = new SubScene(root, 800, 700, true, SceneAntialiasing.BALANCED);
        subScene.setFill(Color.rgb(30, 30, 40));
        
        // Настройка камеры
        camera = new PerspectiveCamera(true);
        camera.setNearClip(0.1);
        camera.setFarClip(1000);
        camera.setTranslateZ(-8);
        camera.setTranslateX(0);
        camera.setTranslateY(0);
        subScene.setCamera(camera);
        
        // Добавляем кубик и поверхность
        root.getChildren().addAll(model.getDiceGroup(), model.createGround());
        
        // Добавляем освещение
        root.getChildren().addAll(model.getLights());
        
        // Настройка мыши для поворота
        setupMouseControl();
    }
    
    private void setupMouseControl() {
        subScene.setOnMousePressed((MouseEvent event) -> {
            mouseXOld = event.getSceneX();
            mouseYOld = event.getSceneY();
        });
        
        subScene.setOnMouseDragged((MouseEvent event) -> {
            double deltaX = event.getSceneX() - mouseXOld;
            double deltaY = event.getSceneY() - mouseYOld;
            
            rotateX += deltaY * 0.5;
            rotateY += deltaX * 0.5;
            
            // Ограничиваем вертикальный поворот
            rotateX = Math.max(-90, Math.min(90, rotateX));
            
            model.getDiceGroup().setRotateX(rotateX);
            model.getDiceGroup().setRotateY(rotateY);
            
            mouseXOld = event.getSceneX();
            mouseYOld = event.getSceneY();
        });
    }
    
    public void zoom(double factor) {
        double newZ = camera.getTranslateZ() * factor;
        newZ = Math.max(-20, Math.min(-3, newZ));
        camera.setTranslateZ(newZ);
    }
    
    public void setAttenuation(double value) {
        model.setAttenuation(value);
    }
    
    public void setAmbientLight(double value) {
        model.setAmbientLight(value);
    }
    
    public void setLightIntensity(double value) {
        model.setLightIntensity(value);
    }
    
    public void throwDice() {
        if (isThrowing) return;
        isThrowing = true;
        
        if (throwAnimation != null) {
            throwAnimation.stop();
        }
        
        // Случайные углы поворота для броска
        double targetRotateX = rotateX + (Math.random() * 720 - 360);
        double targetRotateY = rotateY + (Math.random() * 720 - 360);
        double targetRotateZ = Math.random() * 360;
        
        // Анимация подбрасывания (изменение позиции по Y)
        TranslateTransition jump = new TranslateTransition(Duration.millis(400), model.getDiceGroup());
        jump.setFromY(0);
        jump.setToY(-1.5);
        jump.setAutoReverse(true);
        jump.setCycleCount(2);
        
        // Вращение во время прыжка
        RotateTransition rotateAnim = new RotateTransition(Duration.millis(800), model.getDiceGroup());
        rotateAnim.setToX(targetRotateX);
        rotateAnim.setToY(targetRotateY);
        rotateAnim.setToZ(targetRotateZ);
        rotateAnim.setInterpolator(Interpolator.EASE_BOTH);
        
        // Приземление
        TranslateTransition land = new TranslateTransition(Duration.millis(200), model.getDiceGroup());
        land.setToY(0);
        land.setDelay(Duration.millis(600));
        
        // Звуковой эффект (имитация - просто мигание)
        Timeline flash = new Timeline(
            new KeyFrame(Duration.ZERO, e -> subScene.setFill(Color.rgb(50, 50, 60))),
            new KeyFrame(Duration.millis(50), e -> subScene.setFill(Color.rgb(30, 30, 40))),
            new KeyFrame(Duration.millis(100), e -> subScene.setFill(Color.rgb(50, 50, 60))),
            new KeyFrame(Duration.millis(150), e -> subScene.setFill(Color.rgb(30, 30, 40)))
        );
        
        throwAnimation = new Timeline(
            new KeyFrame(Duration.millis(0), e -> {}),
            new KeyFrame(Duration.millis(800), e -> {
                rotateX = targetRotateX % 360;
                rotateY = targetRotateY % 360;
                if (rotateX < -180) rotateX += 360;
                if (rotateX > 180) rotateX -= 360;
                if (rotateY < -180) rotateY += 360;
                if (rotateY > 180) rotateY -= 360;
                rotateX = Math.max(-90, Math.min(90, rotateX));
                isThrowing = false;
            })
        );
        
        jump.play();
        rotateAnim.play();
        land.play();
        flash.play();
        throwAnimation.play();
        
        // Обновляем текстуры для имитации изменения выпавшей грани
        Timeline updateTextures = new Timeline(
            new KeyFrame(Duration.millis(400), e -> model.randomizeTextures())
        );
        updateTextures.setCycleCount(3);
        updateTextures.play();
    }
    
    public void startAnimation() {
        // Инициализация вращения
        model.getDiceGroup().setRotateX(rotateX);
        model.getDiceGroup().setRotateY(rotateY);
    }
    
    public SubScene getView() {
        return subScene;
    }
}