package com.example.stromecek;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class HelloController {
    private final Random random = new Random();

    private double width;
    private double height;
    private static final Color[] BARVY_BANEK = {
            Color.rgb(220, 20, 60),
            Color.rgb(255, 0, 0),
            Color.rgb(178, 34, 34),
            Color.rgb(255, 99, 71),
            Color.rgb(255, 140, 0),
            Color.rgb(255, 215, 0),
            Color.rgb(255, 255, 102),
            Color.rgb(205, 127, 50),
            Color.rgb(192, 192, 192),
            Color.rgb(255, 255, 255),
            Color.rgb(135, 206, 250),
            Color.rgb(30, 144, 255),
            Color.rgb(65, 105, 225),
            Color.rgb(0, 206, 209),
            Color.rgb(127, 255, 212),
            Color.rgb(148, 0, 211),
            Color.rgb(186, 85, 211),
            Color.rgb(255, 0, 255),
            Color.rgb(255, 105, 180),
            Color.rgb(255, 182, 193)
    };
    @FXML
    private Pane root;

    @FXML
    private Canvas canvas;

    @FXML
    private void initialize() {
        canvas.widthProperty().bind(root.widthProperty());
        canvas.heightProperty().bind(root.heightProperty());

        canvas.widthProperty().addListener((obs, stara, nova) -> prekresli());
        canvas.heightProperty().addListener((obs, stara, nova) -> prekresli());
    }

    private void prekresli() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        width = canvas.getWidth();
        height = canvas.getHeight();

        double size = Math.min(width, height);

        // pozadí
        gc.setFill(Color.MIDNIGHTBLUE);
        gc.fillRect(0, 0, width, height);

        kmen(gc, size);
        //trojuhelnik(gc, width/3*2, height/5, width/2, height - height/10, 50);
        trojuhelnik(gc, size/3*2, size/4.5, width/2, height - height/10, 50);

    }

    private void trojuhelnik(GraphicsContext gc, double W, double H, double X, double Y, int zelena) {
        // nakresli 1 článek stromu
        gc.setFill(Color.rgb(0, zelena, 0));
        gc.fillPolygon(new double[]{X, X + W / 2, X - W / 2}, new double[]{Y - H, Y, Y}, 3);

        // nakresli baňky
        int pocetBanek = (int) Math.round(W / 50);
        List<double[]> body = new ArrayList<>();

        for (int i = 0; i < pocetBanek; i++) {

            double[] bod;
            int pokusy = 0;
            do {
                bod = nahodnyBod(W, H, X, Y);
                pokusy++;
            } while (overlapBodu(body, bod, (int) (W/10)) && pokusy < 50);

            if (overlapBodu(body, bod, (int) (W/10))) break;

            body.add(bod);

            gc.setFill(BARVY_BANEK[random.nextInt(BARVY_BANEK.length)]);
            double velikost = random.nextDouble(W/20, W/10);
            gc.fillOval(bod[0] - velikost/2, bod[1] - velikost/2, velikost, velikost);
        }

        if (H > 10 && W > 10) {
            trojuhelnik(gc, W/5*4, H/5*4, X, Y - H/5*4, Math.min(255, zelena + 10));
        } else {
            double r = Math.min(width, height) / 30;
            hvezda(gc, X, Y - H, r, r * 0.4);
        }
    }
    private double[] nahodnyBod(double W, double H, double X, double Y) {
        double t = Math.sqrt(0.04 + random.nextDouble() * 0.96);

        double x = X + (random.nextDouble() - 0.5) * W * t;
        double y = Y - H + t * H;

        return new double[]{x, y};
    }
    private boolean overlapBodu(List<double[]> body, double[] bod, int vzdalenost) {
        for (double[] jiny : body) {
            double dx = jiny[0] - bod[0];
            double dy = jiny[1] - bod[1];

            if (dx * dx + dy * dy < vzdalenost * vzdalenost) {
                return true;
            }
        }
        return false;
    }

    private void kmen(GraphicsContext gc, double size) {
        gc.setFill(Color.rgb(71, 26, 4));
        gc.fillRect(this.width/2 - size/20, this.height - this.height/10, size/10, size/10);
    }

    private void hvezda(GraphicsContext gc, double stredX, double stredY, double vnejsi, double vnitrni) {
        double[] x = new double[10];
        double[] y = new double[10];

        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? vnejsi : vnitrni;
            double uhel = Math.toRadians(-90 + i * 36);
            x[i] = stredX + r * Math.cos(uhel);
            y[i] = stredY + r * Math.sin(uhel);
        }

        gc.setFill(Color.GOLD);
        gc.fillPolygon(x, y, 10);
    }

}