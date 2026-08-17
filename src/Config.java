package src;

import java.util.List;

public class Config {

    private static volatile boolean enabled = true;

    public static final int MAX_SIMULTANEOUS_SOUNDS = 4;

    public static float VOLUME = 0.7f;

    public static void setVolume(float value) {
    if (value < 0.0f || value > 1.0f) {
        throw new IllegalArgumentException(
            "Volume must be between 0.0 and 1.0"
        );
    }

    VOLUME = value;
}

public static float getVolume() {
    return VOLUME;
}

    public static final SoundPack MEME_SOUNDS = new SoundPack("memes", 
    List.of(
        "universfield-shotgun-blast-352038.wav",
        "50986408-aa-with-reverb-meme-381632.wav",
        "alex_jauk-woooooaah-199849.wav",
        "johnnybacon156-fah-469417.wav"

    )
    );
        
    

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