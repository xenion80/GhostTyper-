package src;
import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;

public class GlobalKeyboardTest implements NativeKeyListener {
        private String shot="universfield-shotgun-blast-352038.wav";
public void nativeKeyPressed(NativeKeyEvent e) {
        String key=NativeKeyEvent.getKeyText(e.getKeyCode());
        int keyCode = e.getKeyCode();
        System.out.println("Key Pressed: "+key);
        
        if (keyCode != NativeKeyEvent.VC_SHIFT &&
    ((keyCode >= NativeKeyEvent.VC_0 && keyCode <= NativeKeyEvent.VC_9) ||
     (keyCode >= NativeKeyEvent.VC_A && keyCode <= NativeKeyEvent.VC_Z) ||
     keyCode == NativeKeyEvent.VC_SPACE ||
     keyCode == NativeKeyEvent.VC_ENTER ||
     keyCode == NativeKeyEvent.VC_BACKSPACE)) {

    AudioPlayer.playSound(shot);
}
        
       
       
            
        if (e.getKeyCode()==NativeKeyEvent.VC_ESCAPE) {
            System.out.println("Shutting down hook...");
            cleanUp();
            
        }
   
    }
     private void cleanUp() {
        try {
             GlobalScreen.unregisterNativeHook(); // Disconnect keyboard tracker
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


