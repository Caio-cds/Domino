package util;

import java.net.URL;
import javax.sound.sampled.*;

public class SoundPlayer {

    private static Clip clip;

    public static synchronized void tocar(String nomeArquivo, boolean loop) {

        new Thread(() -> {
            try {

                // Sons em loop representam musica/ambiente; por isso substituem o loop anterior.
                if (loop) {
                    parar();
                }

                // Os arquivos ficam no classpath em /sounds para funcionar dentro do projeto.
                URL url = SoundPlayer.class.getResource("/sounds/" + nomeArquivo);

                if (url == null) {
                    System.out.println("Som não encontrado: /sounds/" + nomeArquivo);
                    return;
                }

                AudioInputStream audio = AudioSystem.getAudioInputStream(url);
                Clip som = AudioSystem.getClip();
                som.open(audio);

                if (loop) {
                    clip = som;
                    clip.loop(Clip.LOOP_CONTINUOUSLY);
                } else {
                    som.start();

                    // Efeitos curtos liberam o Clip assim que terminam de tocar.
                    som.addLineListener(e -> {
                        if (e.getType() == LineEvent.Type.STOP) {
                            som.close();
                        }
                    });
                }

            } catch (Exception e) {
                System.out.println("Erro ao tocar som: " + nomeArquivo);
                e.printStackTrace();
            }
        }).start();
    }

    public static synchronized void parar() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
    }
}
