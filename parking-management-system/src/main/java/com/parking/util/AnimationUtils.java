package com.parking.util;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.util.Duration;

/**
 * Utilitaires pour les animations JavaFX
 * Fournit des animations fluides et professionnelles pour le dashboard
 */
public class AnimationUtils {

    /**
     * Animation de compteur (count-up) pour les chiffres
     * Anime un label de 0 à la valeur finale
     */
    public static void countUpAnimation(Label label, double from, double to, Duration duration) {
        Timeline timeline = new Timeline();

        final double[] current = { from };
        final double increment = (to - from) / (duration.toMillis() / 16.67); // 60 FPS

        KeyFrame keyFrame = new KeyFrame(Duration.millis(16.67), event -> {
            current[0] += increment;
            if ((increment > 0 && current[0] >= to) || (increment < 0 && current[0] <= to)) {
                current[0] = to;
                timeline.stop();
            }

            // Formatage selon la valeur
            if (to >= 1000) {
                label.setText(String.format("%,.0f", current[0]));
            } else {
                label.setText(String.format("%.1f", current[0]));
            }
        });

        timeline.getKeyFrames().add(keyFrame);
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    /**
     * Animation de compteur pour les montants en GNF
     */
    public static void countUpCurrency(Label label, double from, double to, Duration duration) {
        Timeline timeline = new Timeline();

        final double[] current = { from };
        final double increment = (to - from) / (duration.toMillis() / 16.67);

        KeyFrame keyFrame = new KeyFrame(Duration.millis(16.67), event -> {
            current[0] += increment;
            if ((increment > 0 && current[0] >= to) || (increment < 0 && current[0] <= to)) {
                current[0] = to;
                timeline.stop();
            }
            label.setText(String.format("%,.0f GNF", current[0]));
        });

        timeline.getKeyFrames().add(keyFrame);
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    /**
     * Animation fade-in
     */
    public static void fadeIn(Node node, Duration duration) {
        FadeTransition fade = new FadeTransition(duration, node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();
    }

    /**
     * Animation fade-out
     */
    public static void fadeOut(Node node, Duration duration) {
        FadeTransition fade = new FadeTransition(duration, node);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.play();
    }

    /**
     * Animation de scale au survol
     */
    public static void scaleOnHover(Node node) {
        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(200), node);
        scaleUp.setToX(1.05);
        scaleUp.setToY(1.05);

        ScaleTransition scaleDown = new ScaleTransition(Duration.millis(200), node);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);

        node.setOnMouseEntered(e -> scaleUp.playFromStart());
        node.setOnMouseExited(e -> scaleDown.playFromStart());
    }

    /**
     * Animation de pulse (battement)
     */
    public static void pulseAnimation(Node node) {
        ScaleTransition pulse = new ScaleTransition(Duration.millis(800), node);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.1);
        pulse.setToY(1.1);
        pulse.setCycleCount(2);
        pulse.setAutoReverse(true);
        pulse.play();
    }

    /**
     * Animation de rotation
     */
    public static void rotateAnimation(Node node, double degrees, Duration duration) {
        RotateTransition rotate = new RotateTransition(duration, node);
        rotate.setByAngle(degrees);
        rotate.play();
    }

    /**
     * Animation de rotation continue (pour bouton refresh)
     */
    public static RotateTransition continuousRotation(Node node) {
        RotateTransition rotate = new RotateTransition(Duration.seconds(1), node);
        rotate.setByAngle(360);
        rotate.setCycleCount(Timeline.INDEFINITE);
        rotate.setInterpolator(Interpolator.LINEAR);
        return rotate;
    }

    /**
     * Animation de slide-in depuis le haut
     */
    public static void slideInFromTop(Node node, Duration duration) {
        TranslateTransition slide = new TranslateTransition(duration, node);
        slide.setFromY(-100);
        slide.setToY(0);
        slide.play();
    }

    /**
     * Animation de slide-in depuis la gauche
     */
    public static void slideInFromLeft(Node node, Duration duration) {
        TranslateTransition slide = new TranslateTransition(duration, node);
        slide.setFromX(-100);
        slide.setToX(0);
        slide.play();
    }

    /**
     * Animation combinée: fade + slide
     */
    public static void fadeSlideIn(Node node, Duration duration) {
        FadeTransition fade = new FadeTransition(duration, node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);

        TranslateTransition slide = new TranslateTransition(duration, node);
        slide.setFromY(20);
        slide.setToY(0);

        ParallelTransition parallel = new ParallelTransition(fade, slide);
        parallel.play();
    }

    /**
     * Animation de shake (secousse) pour erreurs
     */
    public static void shakeAnimation(Node node) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(50), node);
        shake.setFromX(0);
        shake.setByX(10);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.play();
    }

    /**
     * Animation de bounce (rebond)
     */
    public static void bounceAnimation(Node node) {
        TranslateTransition bounce = new TranslateTransition(Duration.millis(300), node);
        bounce.setFromY(0);
        bounce.setToY(-20);
        bounce.setCycleCount(2);
        bounce.setAutoReverse(true);
        bounce.setInterpolator(Interpolator.EASE_OUT);
        bounce.play();
    }

    /**
     * Animation de glow (lueur) en changeant l'opacité
     */
    public static void glowAnimation(Node node) {
        FadeTransition glow = new FadeTransition(Duration.millis(1000), node);
        glow.setFromValue(0.7);
        glow.setToValue(1.0);
        glow.setCycleCount(Timeline.INDEFINITE);
        glow.setAutoReverse(true);
        glow.play();
    }
}
