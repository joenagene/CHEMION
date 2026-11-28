package game;

import javax.sound.sampled.*;
import java.io.File;

public final class EndingAudio {

    private Clip background;
    private Clip typing;
    private Clip connectionLost;
    private Clip titleReveal;

    private boolean typingActive;

    private Clip load(String name, float volume) {
        Clip clip = null;

        try (AudioInputStream stream =
                AudioSystem.getAudioInputStream(
                    new File("assets/audio/" + name))) {

            clip = AudioSystem.getClip();
            clip.open(stream);

            if (clip.isControlSupported(
                    FloatControl.Type.MASTER_GAIN)) {

                FloatControl gain = (FloatControl)
                    clip.getControl(FloatControl.Type.MASTER_GAIN);

                float db = (float) (20 * Math.log10(
                    Math.max(0.0001f, volume)));

                gain.setValue(Math.max(gain.getMinimum(),
                    Math.min(gain.getMaximum(), db)));
            }

            return clip;

        } catch (Exception e) {
            if (clip != null) clip.close();
            System.err.println(
                "Ending audio error: " + name + ": " + e.getMessage()
            );
            return null;
        }
    }

    private void play(Clip clip, boolean loop) {
        if (clip == null || !clip.isOpen()) return;

        clip.stop();
        clip.setFramePosition(0);

        if (loop) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        } else {
            clip.start();
        }
    }

    private void stopClip(Clip clip) {
        if (clip != null && clip.isOpen()) {
            clip.stop();
        }
    }

    private void closeClip(Clip clip) {
        if (clip != null) {
            clip.stop();
            clip.close();
        }
    }

    public void start() {
        stopAll();

        background = load("ending_background.wav", 0.40f);
        typing = load("ending_typing.wav", 0.55f);
        connectionLost = load("ending_connection_lost.wav", 0.35f);
        titleReveal = load("ending_title_reveal.wav", 0.85f);

        play(background, true);
    }

    public void setTyping(boolean active) {
        if (typingActive == active) return;

        typingActive = active;

        if (active) {
            play(typing, true);
        } else {
            stopClip(typing);
        }
    }

    public void onSceneChanged(int scene) {

        setTyping(false);

        switch (scene) {

            case 1:
                stopClip(background);
                play(connectionLost, false);
                break;

            case 2:
                stopClip(connectionLost);
                break;

            case 3:
            case 4:
                stopClip(background);
                stopClip(connectionLost);
                stopClip(titleReveal);
                break;

            case 5:
                stopClip(background);
                stopClip(connectionLost);
                play(titleReveal, false);
                break;

            default:
                break;
        }
    }

    public void stopAll() {

        typingActive = false;

        closeClip(background);
        closeClip(typing);
        closeClip(connectionLost);
        closeClip(titleReveal);

        background = null;
        typing = null;
        connectionLost = null;
        titleReveal = null;
    }
}