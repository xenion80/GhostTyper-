package src;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class SoundPackManager {

    private final Path soundsDirectory;
    private final List<SoundPack> soundPacks = new ArrayList<>();

    public SoundPackManager(String directory) {
        this.soundsDirectory = Path.of(directory);
    }

    public void loadSoundPacks() {

        if (!Files.exists(soundsDirectory)) {
            System.out.println("Sounds directory does not exist: "
                    + soundsDirectory);
            return;
        }

        if (!Files.isDirectory(soundsDirectory)) {
            System.out.println("Path is not a directory: "
                    + soundsDirectory);
            return;
        }

        try (Stream<Path> folders = Files.list(soundsDirectory)) {

            folders
                .filter(Files::isDirectory)
                .forEach(this::loadSoundPack);

        } catch (IOException e) {
            System.out.println(
                    "Error loading sound packs: " + e.getMessage()
            );
        }
    }

    private void loadSoundPack(Path folder) {

        List<String> sounds = new ArrayList<>();

        try (Stream<Path> files = Files.list(folder)) {

            files
                .filter(Files::isRegularFile)
                .filter(path ->
                        path.toString()
                            .toLowerCase()
                            .endsWith(".wav"))
                .forEach(path ->
                        sounds.add(path.toString())
                );

        } catch (IOException e) {
            System.out.println(
                    "Error reading pack " + folder.getFileName()
                            + ": " + e.getMessage()
            );
        }

        if (!sounds.isEmpty()) {

            SoundPack pack = new SoundPack(
                    folder.getFileName().toString(),
                    sounds
            );

            soundPacks.add(pack);

            System.out.println(
                    "Loaded sound pack: "
                            + pack.getName()
                            + " (" + sounds.size() + " sounds)"
            );
        }
    }

    public List<SoundPack> getSoundPacks() {
        return soundPacks;
    }
    public static void main(String[] args) {

    SoundPackManager manager =
            new SoundPackManager("sounds");

    manager.loadSoundPacks();

    for (SoundPack pack : manager.getSoundPacks()) {

        System.out.println("\nPack: " + pack.getName());

        for (String sound : pack.getSounds()) {
            System.out.println("  " + sound);
        }
    }
}
}