package util;

import java.net.URL;
import javax.sound.sampled.*;

// Controla a reprodução de efeitos de som do jogo.
public class SoundPlayer {

    private static Clip clip;
    private static float volumeGlobal = 0.2f; // Volume padrão: 20%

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

                // Aplicar volume global
                if (som.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    FloatControl gainControl = (FloatControl) som.getControl(FloatControl.Type.MASTER_GAIN);
                    float dB = (float) (Math.log(volumeGlobal) / Math.log(10.0) * 20.0);
                    gainControl.setValue(dB);
                }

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

    public static void setVolumeGlobal(float volume) {
        volumeGlobal = Math.max(0.0f, Math.min(1.0f, volume)); // Garante que fique entre 0 e 1

        // Atualizar volume do clip atual se estiver tocando
        if (clip != null && clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float dB = (float) (Math.log(volumeGlobal) / Math.log(10.0) * 20.0);
            gainControl.setValue(dB);
        }
    }

    public static float getVolumeGlobal() {
        return volumeGlobal;
    }

    public static synchronized void parar() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
    }
}
