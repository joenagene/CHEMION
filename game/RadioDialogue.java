package game;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public final class RadioDialogue {

    private final String[][] lines;
    private final String scientist;

    private final BufferedImage scientistPortrait;
    private final BufferedImage labPortrait;

    private int index;
    private int elapsed;
    private int totalElapsed;
    private int closingTicks;

    private boolean finished;

    private static final int TYPE_SPEED = 24;
    private static final int FADE_IN = 180;
    private static final int FADE_OUT = 180;
    private static final int LINE_FADE = 180;

    private static final Color ACCENT =
        new Color(185, 143, 232);

    private static final Color BODY =
        new Color(239, 234, 245);

    public RadioDialogue(
            String scientist,
            String[][] lines) {

        this.scientist = scientist;
        this.lines = lines;

        scientistPortrait = loadPortrait(
            "dr. " + scientist + ".png"
        );

        labPortrait = loadPortrait(
            "lab_control.png"
        );

        finished = lines == null || lines.length == 0;
    }

    private BufferedImage loadPortrait(String name) {

        String[] folders = {
            "assets/portraits/",
            "assets/characters/portraits/"
        };

        for (String folder : folders) {

            try {

                BufferedImage img = ImageIO.read(
                    new File(folder + name)
                );

                if (img != null) {
                    return cropPortrait(img);
                }

            } catch (Exception ignored) {
            }
        }

        return null;
    }

    private BufferedImage cropPortrait(
            BufferedImage img) {

        int minX = img.getWidth();
        int minY = img.getHeight();
        int maxX = -1;
        int maxY = -1;

        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {

                int alpha =
                    (img.getRGB(x, y) >>> 24) & 255;

                if (alpha > 40) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }

        if (maxX < minX || maxY < minY) {
            return img;
        }

        int width = maxX - minX + 1;
        int height = maxY - minY + 1;

        // Focus on head and upper body.
        int cropHeight = Math.min(
            height,
            Math.max(
                width,
                (int) (height * 0.65)
            )
        );

        return img.getSubimage(
            minX,
            minY,
            width,
            cropHeight
        );
    }

    public boolean isClosing() {
        return closingTicks > 0;
    }

    public float getClosingProgress() {
        if (finished) return 1f;
        if (closingTicks <= 0) return 0f;

        return smooth(
            1f - closingTicks / (float) FADE_OUT
        );
    }

    public float getOpeningProgress() {
        return smooth(
            totalElapsed / (float) FADE_IN
        );
    }

    public boolean isFinished() {
        return finished;
    }

    public void update() {

        if (finished) return;

        elapsed += 16;
        totalElapsed += 16;

        if (closingTicks > 0) {

            closingTicks -= 16;

            if (closingTicks <= 0) {
                finished = true;
            }
        }
    }

    public void next() {

        if (finished || closingTicks > 0) return;

        AudioManager.playClick();

        if (index == lines.length - 1) {
            closingTicks = FADE_OUT;
        } else {
            index++;
            elapsed = 0;
        }
    }

    private float smooth(float value) {

        float t = Math.max(
            0f,
            Math.min(1f, value)
        );

        return t * t * (3f - 2f * t);
    }

    public void draw(Graphics2D raw, int w, int h) {

        if (finished) return;

        Graphics2D g = (Graphics2D) raw.create();

        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setRenderingHint(
            RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        float alpha = smooth(
            totalElapsed / (float) FADE_IN
        );

        if (closingTicks > 0) {
            alpha = smooth(
                closingTicks / (float) FADE_OUT
            );
        }

        // Subtle cinematic background dimming.
        g.setComposite(
            AlphaComposite.getInstance(
                AlphaComposite.SRC_OVER,
                alpha * 0.12f
            )
        );

        g.setColor(new Color(7, 5, 14));
        g.fillRect(0, 0, w, h);

        g.setComposite(
            AlphaComposite.getInstance(
                AlphaComposite.SRC_OVER,
                alpha
            )
        );

        String speaker = lines[index][0];
        String body = lines[index][1];

        boolean isScientist =
            speaker.equalsIgnoreCase("Scientist");

        String name = isScientist
            ? "DR. " + scientist.toUpperCase()
            : "LAB CONTROL";

        BufferedImage portrait = isScientist
            ? scientistPortrait
            : labPortrait;

        int bw = Math.min(840, w - 60);
        int bh = 146;

        int slide = (int) ((1f - alpha) * (bw + 60));

        int x = (w - bw) / 2 + slide;
        int y = h - bh - 78;

        // Soft shadow.
        g.setColor(new Color(0, 0, 0, 105));

        g.fillRoundRect(
            x + 3, y + 7,
            bw, bh, 10, 10
        );

        // Main dialogue panel.
        g.setPaint(new GradientPaint(
            x, y,
            new Color(28, 23, 41),
            x, y + bh,
            new Color(12, 11, 21)
        ));

        g.fillRoundRect(
            x, y, bw, bh, 8, 8
        );

        g.setColor(new Color(87, 68, 110));

        g.setStroke(new BasicStroke(1.2f));

        g.drawRoundRect(
            x, y, bw, bh, 8, 8
        );

        // Angular accent corners.
        g.setColor(ACCENT);
        g.setStroke(new BasicStroke(2f));

        g.drawLine(x, y, x + 28, y);
        g.drawLine(x, y, x, y + 22);

        g.drawLine(
            x + bw - 28, y + bh,
            x + bw, y + bh
        );

        g.drawLine(
            x + bw, y + bh - 22,
            x + bw, y + bh
        );

        // Large portrait frame.
        int portraitX = x + 16;
        int portraitY = y - 18;
        int portraitW = 148;
        int portraitH = 148;

        g.setPaint(new GradientPaint(
            portraitX, portraitY,
            new Color(48, 35, 65),
            portraitX, portraitY + portraitH,
            new Color(17, 13, 28)
        ));

        g.fillRoundRect(
            portraitX,
            portraitY,
            portraitW,
            portraitH,
            6, 6
        );

        g.setColor(new Color(112, 85, 144));

        g.drawRoundRect(
            portraitX,
            portraitY,
            portraitW,
            portraitH,
            6, 6
        );

        if (portrait != null) {

            int inner = 138;

            double scale = Math.min(
                inner / (double) portrait.getWidth(),
                inner / (double) portrait.getHeight()
            );

            int pw = (int) (
                portrait.getWidth() * scale
            );

            int ph = (int) (
                portrait.getHeight() * scale
            );

            int px = portraitX
                + (portraitW - pw) / 2;

            int py = portraitY
                + portraitH - ph - 5;

            Shape oldClip = g.getClip();

            g.clipRect(
                portraitX + 2,
                portraitY + 2,
                portraitW - 4,
                portraitH - 4
            );

            g.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
            );

            g.drawImage(
                portrait,
                px, py, pw, ph, null
            );

            g.setClip(oldClip);
        }

        int textX = x + 184;
        int textWidth = bw - 206;

        // Speaker name.
        g.setFont(new Font(
            Font.MONOSPACED,
            Font.BOLD,
            17
        ));

        g.setColor(ACCENT);
        g.drawString(name, textX, y + 25);

        // Divider.
        g.setColor(new Color(66, 51, 84));

        g.drawLine(
            textX, y + 34,
            x + bw - 20, y + 34
        );

        // Typewriter text.
        g.setFont(new Font(
            Font.SANS_SERIF,
            Font.PLAIN,
            16
        ));

        g.setColor(BODY);

        int visible = body.length();

        drawWrapped(
            g,
            body,
            visible,
            textX,
            y + 57,
            textWidth
        );

                // CHEMION pixel-style NEXT / DONE button.
        String buttonText =
            index == lines.length - 1
                ? "DONE"
                : "NEXT >";

        int buttonW = 112;
        int buttonH = 29;
        int buttonX = x + bw - buttonW - 18;
        int buttonY = y + bh - buttonH - 9;

        int cut = 6;

        Polygon shape = new Polygon(
            new int[]{
                buttonX + cut,
                buttonX + buttonW - cut,
                buttonX + buttonW,
                buttonX + buttonW,
                buttonX + buttonW - cut,
                buttonX + cut,
                buttonX,
                buttonX
            },
            new int[]{
                buttonY,
                buttonY,
                buttonY + cut,
                buttonY + buttonH - cut,
                buttonY + buttonH,
                buttonY + buttonH,
                buttonY + buttonH - cut,
                buttonY + cut
            },
            8
        );

        g.setColor(new Color(37, 32, 57));
        g.fillPolygon(shape);

        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(167, 101, 221));
        g.drawPolygon(shape);

        g.setStroke(new BasicStroke(1f));
        g.setColor(new Color(100, 76, 135));

        g.drawRect(
            buttonX + 5,
            buttonY + 5,
            buttonW - 10,
            buttonH - 10
        );

        g.setFont(new Font(
            Font.MONOSPACED,
            Font.BOLD,
            12
        ));

        g.setColor(new Color(244, 183, 255));

        FontMetrics fmButton = g.getFontMetrics();

        g.drawString(
            buttonText,
            buttonX + (
                buttonW -
                fmButton.stringWidth(buttonText)
            ) / 2,
            buttonY + (
                buttonH - fmButton.getHeight()
            ) / 2 + fmButton.getAscent()
        );

g.dispose();
    }

    private void drawWrapped(
            Graphics2D g,
            String text,
            int visible,
            int x,
            int y,
            int maxWidth) {

        FontMetrics fm = g.getFontMetrics();

        int start = 0;

        while (start < text.length()) {

            int end = start;
            int lastSpace = -1;

            while (end < text.length()) {

                if (text.charAt(end) == ' ') {
                    lastSpace = end;
                }

                String candidate =
                    text.substring(start, end + 1);

                if (fm.stringWidth(candidate)
                        > maxWidth) {

                    if (lastSpace > start) {
                        end = lastSpace;
                    }

                    break;
                }

                end++;
            }

            if (end == start) end++;

            int visibleEnd = Math.min(
                end, visible
            );

            if (visibleEnd > start) {

                g.drawString(
                    text.substring(start, visibleEnd),
                    x, y
                );
            }

            if (visible < end) break;

            start = end;

            while (start < text.length()
                    && text.charAt(start) == ' ') {
                start++;
            }

            y += 21;
        }
    }
}