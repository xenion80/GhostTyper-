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
    private static final ExecutorService manager = Executors.newFixedThreadPool(Config.MAX_SIMULTANEOUS_SOUNDS);
    private static final Semaphore audioSlots=new Semaphore(Config.MAX_SIMULTANEOUS_SOUNDS);
    private static final Random random = new Random();




    public static void playSound(String filepath) {
        if (!audioSlots.tryAcquire()) {
            return;
        }
        manager.submit(() -> {
            try {
                File soundfile = new File(filepath);
                AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(soundfile);

                Clip clip = AudioSystem.getClip();
                clip.addLineListener(event->{
                    if(event.getType()==LineEvent.Type.STOP){

                        clip.close();
                        try {
                            audioInputStream.close();
                        } catch (Exception e) {
                            // TODO: handle exception
                            e.printStackTrace();
                        }
                        audioSlots.release();
                    }
                });
                clip.open(audioInputStream);
                clip.start();

            } catch (Exception e) {
                // TODO Auto-generated catch block
                System.out.println("error playing sound: " + e.getMessage());
                audioSlots.release();
            }
        });
        
    }
    public static void playRandomSound() {
    String shot = Config.SOUNDS[random.nextInt(Config.SOUNDS.length)];
    playSound(shot);
}

public static void shutdown() {
    manager.shutdown();
}

   

}
