package src;

import java.io.File;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;

public class AudioPlayer {

    private static final ExecutorService manager =
            Executors.newFixedThreadPool(Config.MAX_SIMULTANEOUS_SOUNDS);

    private static final Semaphore audioSlots =
            new Semaphore(Config.MAX_SIMULTANEOUS_SOUNDS);

    private static final Random random = new Random();

    public static void playSound(String filepath) {

        if (!audioSlots.tryAcquire()) {
            return;
        }

        manager.submit(() -> {

            try {
                File soundFile = new File(filepath);

                AudioInputStream audioInputStream =
                        AudioSystem.getAudioInputStream(soundFile);

                Clip clip = AudioSystem.getClip();

                clip.addLineListener(event -> {

                    if (event.getType() == LineEvent.Type.STOP) {

                        clip.close();

                        try {
                            audioInputStream.close();
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }

                        audioSlots.release();
                    }
                });

                clip.open(audioInputStream);
                clip.start();

            } catch (Exception e) {

                System.out.println(
                        "Error playing sound: " + e.getMessage()
                );

                // Playback never started, so return the permit.
                audioSlots.release();
            }
        });
    }

    public static void playRandomSound() {

        String shot =
                Config.SOUNDS[random.nextInt(Config.SOUNDS.length)];

        playSound(shot);
    }

    public static void shutdown() {
        manager.shutdown();
    }

    private AudioPlayer() {
        // Prevent creating AudioPlayer objects
    }
}