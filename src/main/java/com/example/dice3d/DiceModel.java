package com.example.dice3d;

import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.Cylinder;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;
import javafx.scene.Group;
import javafx.scene.PointLight;
import javafx.scene.AmbientLight;
import javafx.scene.shape.RectangleBuilder;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class DiceModel {
    
    private static final double DICE_SIZE = 1.0;
    private static final double DOT_RADIUS = 0.12;
    private static final double DOT_DEPTH = 0.05;
    
    private final Group diceGroup;
    private final Map<String, PhongMaterial> faceMaterials;
    private final Map<String, Group> faces;
    private PointLight pointLight;
    private AmbientLight ambientLight;
    
    private final Random random = new Random();
    
    public DiceModel() {
        diceGroup = new Group();
        faceMaterials = new HashMap<>();
        faces = new HashMap<>();
        
        createDice();
        createLights();
    }
    
    private void createDice() {
        // Создаем куб
        Box cube = new Box(DICE_SIZE, DICE_SIZE, DICE_SIZE);
        cube.setMaterial(new PhongMaterial(Color.LIGHTGRAY));
        cube.setTranslateX(0);
        cube.setTranslateY(0);
        cube.setTranslateZ(0);
        
        diceGroup.getChildren().add(cube);
        
        // Создаем грани с точками
        createFaceWithDots("front", 0, 0, DICE_SIZE / 2, 0, 0, 0, getDotsForFace(1));
        createFaceWithDots("back", 0, 0, -DICE_SIZE / 2, 0, 180, 0, getDotsForFace(6));
        createFaceWithDots("right", DICE_SIZE / 2, 0, 0, 0, 90, 0, getDotsForFace(3));
        createFaceWithDots("left", -DICE_SIZE / 2, 0, 0, 0, -90, 0, getDotsForFace(4));
        createFaceWithDots("top", 0, DICE_SIZE / 2, 0, 90, 0, 0, getDotsForFace(5));
        createFaceWithDots("bottom", 0, -DICE_SIZE / 2, 0, -90, 0, 0, getDotsForFace(2));
    }
    
    private boolean[][] getDotsForFace(int number) {
        // Расположение точек на грани (3x3 сетка)
        switch (number) {
            case 1:
                return new boolean[][]{
                    {false, false, false},
                    {false, true,  false},
                    {false, false, false}
                };
            case 2:
                return new boolean[][]{
                    {true,  false, false},
                    {false, false, false},
                    {false, false, true}
                };
            case 3:
                return new boolean[][]{
                    {true,  false, false},
                    {false, true,  false},
                    {false, false, true}
                };
            case 4:
                return new boolean[][]{
                    {true,  false, true},
                    {false, false, false},
                    {true,  false, true}
                };
            case 5:
                return new boolean[][]{
                    {true,  false, true},
                    {false, true,  false},
                    {true,  false, true}
                };
            case 6:
                return new boolean[][]{
                    {true,  false, true},
                    {true,  false, true},
                    {true,  false, true}
                };
            default:
                return new boolean[3][3];
        }
    }
    
    private void createFaceWithDots(String name, double x, double y, double z, 
                                     double rotX, double rotY, double rotZ, 
                                     boolean[][] dots) {
        Group faceGroup = new Group();
        
        // Создаем фон грани
        Rectangle faceBg = new Rectangle(DICE_SIZE, DICE_SIZE);
        faceBg.setFill(Color.WHITE);
        faceBg.setStroke(Color.BLACK);
        faceBg.setStrokeWidth(0.02);
        faceBg.setTranslateX(-DICE_SIZE/2);
        faceBg.setTranslateY(-DICE_SIZE/2);
        
        // Создаем PhongMaterial для грани
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseColor(Color.WHITE);
        material.setSpecularColor(Color.LIGHTGRAY);
        
        // Добавляем точки
        double cellSize = DICE_SIZE / 3;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (dots[row][col]) {
                    Cylinder dot = new Cylinder(DOT_RADIUS, DOT_DEPTH, 32);
                    dot.setMaterial(new PhongMaterial(Color.rgb(30, 30, 30)));
                    
                    double dotX = (col - 1) * cellSize;
                    double dotY = (row - 1) * cellSize;
                    dot.setTranslateX(dotX);
                    dot.setTranslateY(dotY);
                    dot.setTranslateZ(DOT_DEPTH / 2);
                    
                    faceGroup.getChildren().add(dot);
                }
            }
        }
        
        faceGroup.getChildren().add(faceBg);
        
        // Применяем трансформации
        faceGroup.setTranslateX(x);
        faceGroup.setTranslateY(y);
        faceGroup.setTranslateZ(z);
        faceGroup.setRotateX(rotX);
        faceGroup.setRotateY(rotY);
        faceGroup.setRotateZ(rotZ);
        
        faces.put(name, faceGroup);
        diceGroup.getChildren().add(faceGroup);
        
        // Сохраняем материал для возможного изменения текстуры
        faceMaterials.put(name, material);
    }
    
    public void createLights() {
        // Фоновое освещение
        ambientLight = new AmbientLight(Color.rgb(80, 80, 100, 0.3));
        
        // Точечный источник света
        pointLight = new PointLight(Color.WHITE);
        pointLight.setTranslateX(3);
        pointLight.setTranslateY(4);
        pointLight.setTranslateZ(5);
        
        // Настройка затухания
        pointLight.setAttenuation(0.1, 0.05, 0.02);
    }
    
    public Group getLights() {
        Group lightGroup = new Group();
        lightGroup.getChildren().addAll(ambientLight, pointLight);
        return lightGroup;
    }
    
    public Group createGround() {
        Group ground = new Group();
        
        // Создаем поверхность (плоскость)
        Rectangle groundPlane = new Rectangle(8, 6);
        groundPlane.setFill(Color.rgb(40, 40, 50));
        groundPlane.setStroke(Color.rgb(60, 60, 70));
        groundPlane.setStrokeWidth(0.05);
        groundPlane.setTranslateX(-4);
        groundPlane.setTranslateY(-3);
        groundPlane.setTranslateZ(-DICE_SIZE/2 - 0.05);
        
        // Создаем сетку для визуального эффекта
        for (int i = -4; i <= 4; i++) {
            Rectangle lineH = new Rectangle(8, 0.03);
            lineH.setFill(Color.rgb(80, 80, 90));
            lineH.setTranslateX(-4);
            lineH.setTranslateY(i - 3);
            lineH.setTranslateZ(-DICE_SIZE/2 - 0.04);
            
            Rectangle lineV = new Rectangle(0.03, 6);
            lineV.setFill(Color.rgb(80, 80, 90));
            lineV.setTranslateX(i - 4);
            lineV.setTranslateY(-3);
            lineV.setTranslateZ(-DICE_SIZE/2 - 0.04);
            
            ground.getChildren().addAll(lineH, lineV);
        }
        
        ground.getChildren().add(groundPlane);
        return ground;
    }
    
    public void setAttenuation(double value) {
        // q - квадратичное затухание влияет на дальность света
        pointLight.setAttenuation(0.1, 0.05, value);
    }
    
    public void setAmbientLight(double value) {
        ambientLight.setColor(Color.rgb(80, 80, 100, value));
    }
    
    public void setLightIntensity(double value) {
        pointLight.setColor(Color.color(value, value, value));
    }
    
    public void randomizeTextures() {
        // Случайно меняем цвета граней для эффекта вращения
        for (Map.Entry<String, PhongMaterial> entry : faceMaterials.entrySet()) {
            double r = 0.8 + random.nextDouble() * 0.4;
            double g = 0.7 + random.nextDouble() * 0.5;
            double b = 0.6 + random.nextDouble() * 0.5;
            entry.getValue().setDiffuseColor(Color.color(r, g, b));
        }
    }
    
    public Group getDiceGroup() {
        return diceGroup;
    }
}