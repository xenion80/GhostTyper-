package src;

import java.io.File;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;

public class AudioPlayer {
    private static SoundPack currentPack;

    private static final ExecutorService manager =
            Executors.newFixedThreadPool(Config.MAX_SIMULTANEOUS_SOUNDS);

    private static final Semaphore audioSlots =
            new Semaphore(Config.MAX_SIMULTANEOUS_SOUNDS);

    private static final Random random = new Random();

    public static void setSoundPack(SoundPack pack) {
    currentPack = pack;
}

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
                if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
    FloatControl volumeControl =
            (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                float min = volumeControl.getMinimum();
                float max = volumeControl.getMaximum();

                float volume = Config.getVolume();

                float gain = min + (max - min) * volume;

                volumeControl.setValue(gain);
                

            }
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

        if (currentPack == null) {
            return;
        }

        List<String> sounds = currentPack.getSounds();

        String sound = sounds.get(
            random.nextInt(sounds.size())
        );

        playSound(sound);
    }

    public static void shutdown() {
        manager.shutdown();
    }

    private AudioPlayer() {
        // Prevent creating AudioPlayer objects
    }
}