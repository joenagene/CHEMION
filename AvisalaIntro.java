import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.sound.sampled.*;
import javax.swing.*;

public class AvisalaIntro extends JPanel {

    private BufferedImage logo;
    private Clip sound;
    private float opacity = 0f;

    private static final int DURATION = 5000;
    private static final int FADE_DURATION = 1500;

    public AvisalaIntro() {
        setBackground(Color.BLACK);

        try {
            logo = ImageIO.read(
                new File("assets/backgrounds/avisala_logo.png")
            );
        } catch (Exception e) {
            System.err.println("AVISALA logo could not be loaded.");
        }
    }

    public void start(Runnable onFinish) {
        playSound();

        long startTime = System.nanoTime();

        Timer timer = new Timer(16, null);

        timer.addActionListener(e -> {
            long elapsed =
                (System.nanoTime() - startTime) / 1_000_000;

            if (elapsed < FADE_DURATION) {
                opacity = elapsed / (float) FADE_DURATION;

            } else if (elapsed < DURATION - FADE_DURATION) {
                opacity = 1f;

            } else if (elapsed < DURATION) {
                opacity = (DURATION - elapsed)
                        / (float) FADE_DURATION;

            } else {
                opacity = 0f;
                timer.stop();
                stopSound();
                onFinish.run();
                return;
            }

            repaint();
        });

        timer.start();
    }

    private void playSound() {
        try (AudioInputStream audio =
                AudioSystem.getAudioInputStream(
                    new File("assets/audio/avisala_intro.wav")
                )) {

            sound = AudioSystem.getClip();
            sound.open(audio);
            sound.start();

        } catch (Exception e) {
            stopSound();
            System.err.println("AVISALA intro sound could not be played.");
        }
    }

    private void stopSound() {
        if (sound != null) {
            sound.stop();
            sound.close();
            sound = null;
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        if (logo == null) return;

        Graphics2D g = (Graphics2D) graphics.create();

        g.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );

        g.setComposite(
            AlphaComposite.getInstance(
                AlphaComposite.SRC_OVER, opacity
            )
        );

        double scale = Math.min(
            getWidth() / (double) logo.getWidth(),
            getHeight() / (double) logo.getHeight()
        );

        int width = (int) (logo.getWidth() * scale);
        int height = (int) (logo.getHeight() * scale);

        int x = (getWidth() - width) / 2;
        int y = (getHeight() - height) / 2;

        g.drawImage(logo, x, y, width, height, null);
        g.dispose();
    }
}