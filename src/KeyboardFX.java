package src;

import java.awt.AWTException;
import java.awt.Image;
import java.awt.MenuItem;
import java.awt.PopupMenu;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.Toolkit;

import java.awt.event.ActionListener;

import java.awt.image.BufferedImage;

import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;

public class KeyboardFX implements NativeKeyListener {

    private TrayIcon trayIcon;

    @Override
    public void nativeKeyPressed(NativeKeyEvent e) {

        int keyCode = e.getKeyCode();

        String key = NativeKeyEvent.getKeyText(keyCode);

        System.out.println("Key Pressed: " + key);

        // Escape = emergency exit
        if (keyCode == NativeKeyEvent.VC_ESCAPE) {
            cleanUp();
            return;
        }

        if (Config.isEnabled() && shouldPlaySound(keyCode)) {
            AudioPlayer.playRandomSound();
        }
    }

    private boolean shouldPlaySound(int keyCode) {

        return (keyCode >= NativeKeyEvent.VC_0 &&
                keyCode <= NativeKeyEvent.VC_9)

                ||

               (keyCode >= NativeKeyEvent.VC_A &&
                keyCode <= NativeKeyEvent.VC_Z)

                ||

               keyCode == NativeKeyEvent.VC_SPACE
                || keyCode == NativeKeyEvent.VC_ENTER
                || keyCode == NativeKeyEvent.VC_BACKSPACE;
    }

    private void createTrayIcon() {

        if (!SystemTray.isSupported()) {

            System.out.println(
                "System tray is not supported on this system."
            );

            return;
        }

        SystemTray tray = SystemTray.getSystemTray();

        Image image = createTrayImage();

        PopupMenu popupMenu = new PopupMenu();

        MenuItem enableItem = new MenuItem("Enable");
        MenuItem disableItem = new MenuItem("Disable");
        MenuItem exitItem = new MenuItem("Exit");

        enableItem.addActionListener(e -> {

            Config.setEnabled(true);

            trayIcon.setToolTip("Keyboard FX - Enabled");

            System.out.println("Keyboard FX enabled.");
        });

        disableItem.addActionListener(e -> {

            Config.setEnabled(false);

            trayIcon.setToolTip("Keyboard FX - Disabled");

            System.out.println("Keyboard FX disabled.");
        });

        exitItem.addActionListener(e -> cleanUp());

        popupMenu.add(enableItem);
        popupMenu.add(disableItem);
        popupMenu.addSeparator();
        popupMenu.add(exitItem);

        trayIcon = new TrayIcon(
                image,
                "Keyboard FX - Enabled",
                popupMenu
        );

        trayIcon.setImageAutoSize(true);

        try {

            tray.add(trayIcon);

        } catch (AWTException e) {

            System.out.println(
                "Could not add tray icon: " + e.getMessage()
            );
        }
    }

    private Image createTrayImage() {

        BufferedImage image =
                new BufferedImage(
                        32,
                        32,
                        BufferedImage.TYPE_INT_ARGB
                );

        var graphics = image.createGraphics();

        graphics.setFont(
                graphics.getFont().deriveFont(24f)
        );

        graphics.drawString("🔊", 2, 25);

        graphics.dispose();

        return image;
    }

    private void cleanUp() {

        System.out.println("Shutting down Keyboard FX...");

        try {

            GlobalScreen.unregisterNativeHook();

        } catch (NativeHookException e) {

            e.printStackTrace();
        }

        AudioPlayer.shutdown();

        if (trayIcon != null) {
            SystemTray.getSystemTray().remove(trayIcon);
        }

        System.exit(0);
    }

    public static void main(String[] args) {

        try {

            GlobalScreen.registerNativeHook();

        } catch (NativeHookException e) {

            e.printStackTrace();

            return;
        }

        KeyboardFX app = new KeyboardFX();

        GlobalScreen.addNativeKeyListener(app);

        app.createTrayIcon();

        System.out.println("Keyboard FX is running.");
        System.out.println("Right-click the tray icon to control it.");
        System.out.println("Press ESC to exit.");
    }
}