package src;
import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;

public class AudioPlayer {
    private static final ExecutorService manager = Executors.newFixedThreadPool(5);
    private static final Semaphore audioSlots=new Semaphore(4);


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
                    }
                });
                clip.open(audioInputStream);
                clip.start();

            } catch (Exception e) {
                // TODO Auto-generated catch block
                System.out.println("error playing sound: " + e.getMessage());
            }finally {

                // Give the slot back regardless of success/failure
                audioSlots.release();
            }
        });
        
    }

    public static void main(String[] args) {
        playSound("universfield-shotgun-blast-352038.wav");
        System.out.println("Program finished");
        manager.shutdown();
    }

}
