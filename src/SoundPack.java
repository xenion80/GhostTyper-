package src;

import java.util.List;

public class SoundPack {
    private final String name;
    private final List<String> sounds;

    public SoundPack(String name,List<String> sounds){
        this.name=name;
        this.sounds=sounds;
    }

    public String getName(){
        return name;
    }
    public List<String> getSounds(){
        return sounds;
    }
    
}
