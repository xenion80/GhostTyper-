package src;

import java.awt.AWTException;
import java.awt.Image;
import java.awt.MenuItem;
import java.awt.PopupMenu;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.image.BufferedImage;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Set;
import java.awt.Menu;

import java.nio.file.Path;
import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;

public class KeyboardFX implements NativeKeyListener {

    private TrayIcon trayIcon;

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

    @Override
    public void nativeKeyPressed(NativeKeyEvent e) {

        int keyCode = e.getKeyCode();

        System.out.println(
            "Key: " +
            NativeKeyEvent.getKeyText(keyCode) +
            " | Code: " +
            keyCode +
            " | Allowed: " +
            SOUND_KEYS.contains(keyCode)
        );

        // Escape = exit
        if (keyCode == NativeKeyEvent.VC_ESCAPE) {
            System.out.println("Shutting down hook...");
            cleanUp();
            return;
        }

        if (Config.isEnabled() && SOUND_KEYS.contains(keyCode)) {
            AudioPlayer.playRandomSound();
        }
    }

private void createTrayIcon(List<SoundPack> soundPacks) {

    if (!SystemTray.isSupported()) {
        System.out.println("System tray is not supported.");
        return;
    }

    SystemTray tray = SystemTray.getSystemTray();

    Image image = createTrayImage();

    PopupMenu popupMenu = new PopupMenu();

    // Enable / Disable / Exit
    MenuItem enableItem = new MenuItem("Enable");
    MenuItem disableItem = new MenuItem("Disable");
    MenuItem exitItem = new MenuItem("Exit");

    // Sound Pack submenu
    Menu soundPackMenu = new Menu("Sound Pack");

    for (SoundPack pack : soundPacks) {

        MenuItem packItem = new MenuItem(pack.getName());

        packItem.addActionListener(e -> {

            AudioPlayer.setSoundPack(pack);

            if (trayIcon != null) {
                trayIcon.setToolTip(
                    "Keyboard FX - " + pack.getName()
                );
            }

            System.out.println(
                "Switched to sound pack: "
                + pack.getName()
            );
        });

        soundPackMenu.add(packItem);
    }

    //volume
    Menu volumeMenu = new Menu("Volume");

MenuItem volume25 = new MenuItem("25%");
MenuItem volume50 = new MenuItem("50%");
MenuItem volume75 = new MenuItem("75%");
MenuItem volume100 = new MenuItem("100%");

volume25.addActionListener(e -> Config.setVolume(0.25f));
volume50.addActionListener(e -> Config.setVolume(0.50f));
volume75.addActionListener(e -> Config.setVolume(0.75f));
volume100.addActionListener(e -> Config.setVolume(1.0f));

volumeMenu.add(volume25);
volumeMenu.add(volume50);
volumeMenu.add(volume75);
volumeMenu.add(volume100);

    // Enable action
    enableItem.addActionListener(e -> {

        Config.setEnabled(true);

        if (trayIcon != null) {
            trayIcon.setToolTip(
                "Keyboard FX - Enabled"
            );
        }

        System.out.println("Keyboard FX enabled.");
    });

    // Disable action
    disableItem.addActionListener(e -> {

        Config.setEnabled(false);

        if (trayIcon != null) {
            trayIcon.setToolTip(
                "Keyboard FX - Disabled"
            );
        }

        System.out.println("Keyboard FX disabled.");
    });

    // Exit action
    exitItem.addActionListener(e -> cleanUp());

    // Build menu
    popupMenu.add(enableItem);
    popupMenu.add(disableItem);

    popupMenu.addSeparator();

    popupMenu.add(soundPackMenu);
    popupMenu.add(volumeMenu);

    popupMenu.addSeparator();

    popupMenu.add(exitItem);

    // Create tray icon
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
            "Could not add tray icon: "
            + e.getMessage()
        );
    }
}

    private Image createTrayImage() {

        BufferedImage image = new BufferedImage(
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

public static void main(String[] args) throws URISyntaxException {

    // Load sound packs first
   Path applicationDirectory =
        Path.of(
            KeyboardFX.class
                .getProtectionDomain()
                .getCodeSource()
                .getLocation()
                .toURI()
        )
        .getParent();

Path soundsDirectory =
        applicationDirectory.resolve("sounds");

SoundPackManager packManager =
        new SoundPackManager(soundsDirectory.toString());

    packManager.loadSoundPacks();

    if (packManager.getSoundPacks().isEmpty()) {
        System.out.println("No sound packs found.");
        return;
    }

    // Select the first sound pack for now
    AudioPlayer.setSoundPack(
            packManager.getSoundPacks().get(0)
    );

    // Register global keyboard hook
    try {
        GlobalScreen.registerNativeHook();
    } catch (NativeHookException e) {
        e.printStackTrace();
        return;
    }

    KeyboardFX app = new KeyboardFX();

    GlobalScreen.addNativeKeyListener(app);

    // Create system tray
    app.createTrayIcon(packManager.getSoundPacks());

    System.out.println("Keyboard FX is running.");
    System.out.println("Active sound pack: "
            + packManager.getSoundPacks().get(0).getName());
    System.out.println("Right-click the tray icon to control it.");
    System.out.println("Press ESC to exit.");
}
}