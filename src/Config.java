package src;

public class Config {

    // Maximum number of sounds allowed to play simultaneously
    public static final int MAX_SIMULTANEOUS_SOUNDS = 4;

    // Whether the keyboard sound system is enabled
    public static boolean enabled = true;

    // Sound files
    public static final String[] SOUNDS = {
        "universfield-shotgun-blast-352038.wav",
        "50986408-aa-with-reverb-meme-381632.wav",
        "alex_jauk-woooooaah-199849.wav",
        "u_wmdu4evyhn-hankie-pankie-222974.wav"
    };
      public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    private Config() {
        // Prevent creating Config objects
    }
}