package game;

import java.awt.*;
import javax.swing.*;

public class LevelTransition extends JPanel {

    private final String levelNumber;
    private final int levelIndex;

    private long cinematicElapsed() {

        if (startTime == 0) return 0L;

        long elapsed =
            System.currentTimeMillis() - startTime;

        

        return Math.max(0L, elapsed);
    }
    private final String levelName;
    private final Runnable onComplete;

    private Timer timer;
    private long startTime;
    private boolean soundPlayed;
    private boolean gameplayMusicStarted;
    private boolean autoGameplayMusic = true;

    public void setAutoGameplayMusic(boolean enabled) {
        autoGameplayMusic = enabled;
    }

    private static final int SOUND_DELAY = 800;
    private static final int FADE_START = 3500;
    private static final int DURATION = 5500;

    public LevelTransition(int level, String name,
                           Runnable onComplete) {

        this.levelIndex = level;
        this.levelNumber = String.format("LEVEL %02d", level);
        this.levelName = name.toUpperCase();
        this.onComplete = onComplete;

        setOpaque(false);
        setFocusable(true);
    }

    public void start() {
        if (timer != null) {
            timer.stop();
        }

        soundPlayed = false;
        gameplayMusicStarted = false;
        startTime = System.currentTimeMillis();

        timer = new Timer(16, e -> {

            long elapsed = cinematicElapsed();

            if (!soundPlayed && elapsed >= SOUND_DELAY) {
                soundPlayed = true;
                AudioManager.playCinematic();
            }

            if (autoGameplayMusic && !gameplayMusicStarted && elapsed >= FADE_START) {
                gameplayMusicStarted = true;
                AudioManager.playGameplayMusic(levelIndex);
            }
            repaint();

            if (elapsed >= DURATION) {
                timer.stop();

                if (onComplete != null) {
                    onComplete.run();
                }
            }
        });

        timer.start();
    }

    public void stop() {
        if (timer != null) {
            timer.stop();
        }

        AudioManager.stopCinematic();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        long elapsed = cinematicElapsed();


        float backgroundAlpha = 1f;

        if (elapsed >= FADE_START) {
            backgroundAlpha = 1f -
                (elapsed - FADE_START) /
                (float) (DURATION - FADE_START);
        }

        backgroundAlpha = Math.max(
            0f, Math.min(1f, backgroundAlpha)
        );

        g2.setComposite(
            AlphaComposite.getInstance(
                AlphaComposite.SRC_OVER,
                backgroundAlpha
            )
        );

        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, getWidth(), getHeight());


        float alpha;

        if (elapsed < 800) {
            alpha = 0f;
        } else if (elapsed < 1800) {
            alpha = (elapsed - 800) / 1000f;
        } else if (elapsed < FADE_START) {
            alpha = 1f;
        } else {
            alpha = 1f -
                (elapsed - FADE_START) /
                (float) (DURATION - FADE_START);
        }

        alpha = Math.max(0f, Math.min(1f, alpha));

        g2.setComposite(
            AlphaComposite.getInstance(
                AlphaComposite.SRC_OVER, alpha
            )
        );

                int centerY = getHeight() / 2;
        Color accent;

        switch (levelIndex) {
            case 1: accent = new Color(100, 220, 140); break;
            case 2: accent = new Color(100, 210, 205); break;
            case 3: accent = new Color(235, 175, 65); break;
            case 4: accent = new Color(185, 125, 240); break;
            default: accent = new Color(240, 65, 85); break;
        }

        drawLevelEffect(g2, accent, elapsed, centerY);

        g2.setFont(new Font("Monospaced", Font.BOLD, 24));
        g2.setColor(accent);
        drawCentered(g2, levelNumber, centerY - 65);

        int titleSize = Math.min(48,
            Math.max(20, getWidth() / 22));

        g2.setFont(new Font("Serif", Font.BOLD, titleSize));
        g2.setColor(new Color(220, 220, 220));
        drawCentered(g2, levelName, centerY);

        g2.setFont(new Font("Monospaced", Font.BOLD, 16));
        g2.setColor(accent);
        drawCentered(g2, "THREAT DETECTED", centerY + 55);

        g2.dispose();
    }

    private void drawLevelEffect(
            Graphics2D g, Color accent,
            long elapsed, int cy) {

        Graphics2D fx = (Graphics2D) g.create();

        int w = getWidth();
        int h = getHeight();
        int cx = w / 2;

        fx.setColor(new Color(
            accent.getRed(),
            accent.getGreen(),
            accent.getBlue(), 55
        ));

        fx.setStroke(new BasicStroke(2f));

        switch (levelIndex) {
            case 1:
                for (int y = 0; y < h; y += 18) {
                    fx.drawLine(0, y, w, y);
                }

                int scan = (int) (elapsed / 5 % Math.max(1, h));
                fx.setColor(accent);
                fx.drawLine(0, scan, w, scan);
                break;

            case 2:
                int[] xs = {
                    0, cx-100, cx-70, cx-45,
                    cx-20, cx, cx+25, cx+50,
                    cx+100, w
                };

                int y = cy + 105;

                int[] ys = {
                    y, y, y-12, y+12,
                    y-55, y+35, y-15, y,
                    y, y
                };

                fx.setColor(accent);
                fx.drawPolyline(xs, ys, xs.length);
                break;

            case 3:
                for (int x = -80; x < w; x += 65) {
                    fx.fillPolygon(
                        new int[]{x,x+22,x+65,x+43},
                        new int[]{25,25,65,65}, 4
                    );
                    fx.fillPolygon(
                        new int[]{x,x+22,x+65,x+43},
                        new int[]{h-65,h-65,h-25,h-25}, 4
                    );
                }
                break;

            case 4:
                for (int i = 0; i < 5; i++) {
                    int r = 90 + i * 48;
                    fx.drawOval(
                        cx-r, cy-r, r*2, r*2
                    );
                }
                break;

            default:
                for (int i = 0; i < 4; i++) {
                    int pad = 20 + i * 12;
                    fx.drawRect(
                        pad, pad,
                        w-pad*2, h-pad*2
                    );
                }

                fx.setFont(new Font(
                    "Monospaced", Font.BOLD, 14
                ));

                fx.setColor(accent);
                fx.drawString(
                    "CRITICAL BIOHAZARD",
                    45, 45
                );
                break;
        }

        fx.dispose();
    }

    private void drawCentered(Graphics2D g2,
                              String text, int y) {

        FontMetrics fm = g2.getFontMetrics();

        int x = (getWidth() - fm.stringWidth(text)) / 2;

        g2.drawString(text, x, y);
    }
}