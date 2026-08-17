package src;
import java.util.Set;

import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;

public class GlobalKeyboardTest implements NativeKeyListener {
    private static final Set<Integer> SOUND_KEYS = Set.of(
    NativeKeyEvent.VC_0,
    NativeKeyEvent.VC_1,
    NativeKeyEvent.VC_2,
    NativeKeyEvent.VC_3,
    NativeKeyEvent.VC_4,
    NativeKeyEvent.VC_5,
    NativeKeyEvent.VC_6,
    NativeKeyEvent.VC_7,
    NativeKeyEvent.VC_8,
    NativeKeyEvent.VC_9,

    NativeKeyEvent.VC_A,
    NativeKeyEvent.VC_B,
    NativeKeyEvent.VC_C,
    NativeKeyEvent.VC_D,
    NativeKeyEvent.VC_E,
    NativeKeyEvent.VC_F,
    NativeKeyEvent.VC_G,
    NativeKeyEvent.VC_H,
    NativeKeyEvent.VC_I,
    NativeKeyEvent.VC_J,
    NativeKeyEvent.VC_K,
    NativeKeyEvent.VC_L,
    NativeKeyEvent.VC_M,
    NativeKeyEvent.VC_N,
    NativeKeyEvent.VC_O,
    NativeKeyEvent.VC_P,
    NativeKeyEvent.VC_Q,
    NativeKeyEvent.VC_R,
    NativeKeyEvent.VC_S,
    NativeKeyEvent.VC_T,
    NativeKeyEvent.VC_U,
    NativeKeyEvent.VC_V,
    NativeKeyEvent.VC_W,
    NativeKeyEvent.VC_X,
    NativeKeyEvent.VC_Y,
    NativeKeyEvent.VC_Z,

    NativeKeyEvent.VC_SPACE,
    NativeKeyEvent.VC_ENTER,
    NativeKeyEvent.VC_BACKSPACE
);
public void nativeKeyPressed(NativeKeyEvent e) {
        String key=NativeKeyEvent.getKeyText(e.getKeyCode());
        int keyCode = e.getKeyCode();
         System.out.println(
        "Key: " + key +
        " | Code: " + keyCode +
        " | Allowed: " + SOUND_KEYS.contains(keyCode)
    );
         if (e.getKeyCode()==NativeKeyEvent.VC_ESCAPE) {
            System.out.println("Shutting down hook...");
            cleanUp();
            return;
            
        }
        
       if (Config.isEnabled()&&SOUND_KEYS.contains(keyCode)) {
            AudioPlayer.playRandomSound();
        }
    }



        
        
   
    
     private void cleanUp() {
        try {
             GlobalScreen.unregisterNativeHook(); // Disconnect keyboard tracker
            AudioPlayer.shutdown();
            } catch (NativeHookException ex) {
            ex.printStackTrace();
        }
        System.exit(0);
    }


    
    

    public static void main(String[] args) {

        try {
            GlobalScreen.registerNativeHook();
        } catch (NativeHookException e) {
            // TODO: handle exception
            e.printStackTrace();
            return;
        }

        GlobalKeyboardTest app=new GlobalKeyboardTest();
        GlobalScreen.addNativeKeyListener(app);
        
    }



}


