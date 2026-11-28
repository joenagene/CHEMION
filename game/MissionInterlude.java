package game;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public final class MissionInterlude extends JPanel {

    private static final int DURATION = 4000;
    private static final int FADE = 450;

    private final int fromLevel;
    private final int toLevel;
    private final Runnable onComplete;
    private final String destination;
    private final Color accent;

    private Timer timer;
    private long startTime;

    public MissionInterlude(
            int fromLevel,
            int toLevel,
            Runnable onComplete) {

        this.fromLevel = fromLevel;
        this.toLevel = toLevel;
        this.onComplete = onComplete;

        switch (toLevel) {
            case 2:
                destination = "CONTAMINATED HOSPITAL";
                accent = new Color(101, 212, 198);
                break;
            case 3:
                destination = "TOXIC CHEMICAL FACTORY";
                accent = new Color(228, 178, 82);
                break;
            case 4:
                destination = "LOST RESEARCH FACILITY";
                accent = new Color(181, 139, 228);
                break;
            default:
                destination = "GENESIS LABORATORY";
                accent = new Color(228, 107, 118);
                break;
        }

        setBackground(Color.BLACK);
        setOpaque(true);
        setFocusable(true);
    }

    public void start() {
        if (timer != null) timer.stop();

        startTime = System.currentTimeMillis();

        timer = new Timer(16, e -> {
            repaint();

            if (System.currentTimeMillis()
                    - startTime >= DURATION) {

                timer.stop();

                if (onComplete != null) {
                    onComplete.run();
                }
            }
        });

        timer.start();
        requestFocusInWindow();
    }

    private void text(
            Graphics2D g,
            String value,
            int x,
            int y,
            int size,
            boolean bold,
            Color color) {

        g.setFont(new Font(
            Font.MONOSPACED,
            bold ? Font.BOLD : Font.PLAIN,
            size
        ));

        g.setColor(color);

        g.drawString(
            value,
            x - g.getFontMetrics().stringWidth(value) / 2,
            y
        );
    }

    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        Graphics2D g =
            (Graphics2D) graphics.create();

        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        double scale = Math.min(
            getWidth() / 960.0,
            getHeight() / 540.0
        );

        g.translate(
            (getWidth() - 960 * scale) / 2,
            (getHeight() - 540 * scale) / 2
        );

        g.scale(scale, scale);

        long elapsed = Math.max(
            0,
            System.currentTimeMillis() - startTime
        );

        float progress = Math.min(
            1f, elapsed / (float) DURATION
        );

        float alpha = Math.max(
            0f,
            Math.min(
                1f,
                Math.min(
                    elapsed / (float) FADE,
                    (DURATION - elapsed) / (float) FADE
                )
            )
        );

        // Background.

        g.setColor(new Color(8, 14, 19));
        g.fillRect(0, 0, 960, 540);

        g.setColor(new Color(25, 39, 46));

        for (int x = 0; x <= 960; x += 30)
            g.drawLine(x, 0, x, 540);

        for (int y = 0; y <= 540; y += 30)
            g.drawLine(0, y, 960, y);

        // Transmission panel.

        g.setColor(new Color(10, 18, 24));
        g.fillRect(80, 42, 800, 456);

        g.setColor(accent.darker());
        g.drawRect(80, 42, 800, 456);

        g.setColor(accent);
        g.fillRect(80, 42, 80, 3);
        g.fillRect(800, 495, 80, 3);

        text(g,
            "LAB CONTROL // SECURE TRANSMISSION",
            480, 77, 15, true, accent);

        text(g,
            "MISSION COMPLETE",
            480, 125, 29, true,
            new Color(224, 235, 231));

        // Tactical map.

        int[] routeX = {
            175, 290, 290, 465,
            465, 650, 650, 785
        };

        int[] routeY = {
            305, 305, 230, 230,
            280, 280, 205, 205
        };

        g.setColor(new Color(27, 43, 49));
        g.fillRect(120, 154, 720, 190);

        g.setColor(new Color(43, 60, 66));

        for (int x = 140; x < 840; x += 35)
            g.drawLine(x, 154, x, 344);

        for (int y = 170; y < 344; y += 35)
            g.drawLine(120, y, 840, y);

        g.setStroke(new BasicStroke(
            2f,
            BasicStroke.CAP_ROUND,
            BasicStroke.JOIN_ROUND,
            1f,
            new float[]{7f, 7f},
            0f
        ));

        g.setColor(accent.darker());

        g.drawPolyline(
            routeX, routeY, routeX.length
        );

        // Animated route.

        double totalLength = 0;

        for (int i = 1; i < routeX.length; i++) {
            totalLength += Point2D.distance(
                routeX[i - 1], routeY[i - 1],
                routeX[i], routeY[i]
            );
        }

        float travel = Math.max(
            0f,
            Math.min(
                1f,
                (elapsed - 500f) / 2900f
            )
        );

        double remaining = totalLength * travel;

        double markerX = routeX[0];
        double markerY = routeY[0];

        g.setStroke(new BasicStroke(3f));
        g.setColor(accent);

        for (int i = 1; i < routeX.length; i++) {

            double length = Point2D.distance(
                routeX[i - 1], routeY[i - 1],
                routeX[i], routeY[i]
            );

            double fraction = Math.max(
                0,
                Math.min(1, remaining / length)
            );

            markerX = routeX[i - 1]
                + (routeX[i] - routeX[i - 1])
                * fraction;

            markerY = routeY[i - 1]
                + (routeY[i] - routeY[i - 1])
                * fraction;

            g.drawLine(
                routeX[i - 1],
                routeY[i - 1],
                (int) markerX,
                (int) markerY
            );

            remaining -= length;

            if (remaining <= 0) break;
        }

        // Origin and destination.

        g.setColor(accent);
        g.fillOval(170, 300, 10, 10);
        g.drawOval(775, 195, 20, 20);

        int pulse = 14 + (int) (
            4 * Math.sin(elapsed / 120.0)
        );

        g.drawOval(
            785 - pulse,
            205 - pulse,
            pulse * 2,
            pulse * 2
        );

        // Moving indicator.

        g.setColor(new Color(235, 250, 245));

        g.fillOval(
            (int) markerX - 5,
            (int) markerY - 5,
            10, 10
        );

        text(g,
            String.format("SECTOR %02d", fromLevel),
            175, 330, 12, true, accent);

        text(g,
            String.format("SECTOR %02d", toLevel),
            785, 180, 12, true, accent);

        text(g,
            "NEXT DESTINATION",
            480, 374, 13, false,
            new Color(151, 170, 178));

        text(g,
            destination,
            480, 410, 26, true, accent);

        String status;

        if (travel < 0.15f) {
            status = "ESTABLISHING SECURE ROUTE...";
        } else if (travel < 1f) {
            status = "TRAVELING TO NEXT SECTOR...";
        } else {
            status = "DESTINATION REACHED";
        }

        text(g,
            status,
            480, 445, 13, false,
            new Color(181, 199, 202));

        // Progress bar.

        g.setColor(new Color(35, 50, 57));
        g.fillRect(160, 465, 640, 4);

        g.setColor(accent);
        g.fillRect(
            160, 465,
            (int) (640 * progress), 4
        );

        // Smooth fade from and to black.

        g.setComposite(
            AlphaComposite.SrcOver.derive(1f - alpha)
        );

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, 960, 540);

        g.dispose();
    }
}