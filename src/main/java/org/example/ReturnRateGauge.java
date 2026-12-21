package org.example;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

// custom drawing (no ready chart): a ring that fills depending on the return rate
public class ReturnRateGauge extends Canvas {

    private double rate;      // the value drawn now, between 0 and 1
    private int returned;
    private int found;

    public ReturnRateGauge(double width, double height) {
        super(width, height);
        draw();
    }

    public void setValues(double rate, int returned, int found) {
        this.rate = rate;
        this.returned = returned;
        this.found = found;
        draw();
    }

    public double getRate() {
        return rate;
    }

    private void draw() {
        GraphicsContext gc = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();
        gc.clearRect(0, 0, w, h);

        // center and radius of the ring
        double size = Math.min(w, h) - 60;
        double centerX = w / 2;
        double centerY = h / 2;
        double radius = size / 2;
        double x = centerX - radius;
        double y = centerY - radius;

        // 1. grey background ring
        gc.setLineWidth(18);
        gc.setStroke(Color.web("#e0e6ed"));
        gc.strokeArc(x, y, size, size, 0, 360, ArcType.OPEN);

        // 2. colored ring: angle = rate * 360 (starts at the top and turns clockwise)
        gc.setStroke(colorOf(rate));
        gc.strokeArc(x, y, size, size, 90, -rate * 360, ArcType.OPEN);

        // 3. small marks every 10% (calculated with cos and sin)
        gc.setLineWidth(2);
        gc.setStroke(Color.web("#8a99ab"));
        for (int i = 0; i < 10; i++) {
            double angle = Math.toRadians(90 - i * 36);
            double x1 = centerX + (radius + 14) * Math.cos(angle);
            double y1 = centerY - (radius + 14) * Math.sin(angle);
            double x2 = centerX + (radius + 22) * Math.cos(angle);
            double y2 = centerY - (radius + 22) * Math.sin(angle);
            gc.strokeLine(x1, y1, x2, y2);
        }

        // 4. the text in the middle
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.setFill(Color.web("#2f5d8a"));
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        gc.fillText(Math.round(rate * 100) + "%", centerX, centerY - 8);
        gc.setFill(Color.GRAY);
        gc.setFont(Font.font("Arial", 12));
        gc.fillText(returned + " of " + found + " found items returned", centerX, centerY + 20);
    }

    // red under 30%, orange under 60%, green otherwise
    private Color colorOf(double value) {
        if (value < 0.3) {
            return Color.web("#d9534f");
        } else if (value < 0.6) {
            return Color.web("#f0ad4e");
        }
        return Color.web("#2ca02c");
    }
}
