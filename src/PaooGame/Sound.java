package PaooGame;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.net.URL;

public class Sound {

    Clip clip;
    URL soundpaths[]= new URL[10];

    public Sound() {
        soundpaths[0] = getClass().getResource("/Sounds/ui_confirm.wav");
    }

    public void SetFile(int i) {
        try {
            AudioInputStream ais = AudioSystem.getAudioInputStream(soundpaths[i]);

            AudioFormat baseFormat = ais.getFormat();
            System.out.println(baseFormat);
            AudioFormat targetFormat = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    44100.0f,16,

                    baseFormat.getChannels(),
                    baseFormat.getChannels() * 2,
                    44100.0f,
                    false
            );

            AudioInputStream convertedAis = AudioSystem.getAudioInputStream(targetFormat, ais);

            clip = AudioSystem.getClip();
            clip.open(convertedAis);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void Play()
    {
        clip.start();
    }

    public void Loop()
    {
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    public void stop()
    {
        clip.stop();
    }
}
