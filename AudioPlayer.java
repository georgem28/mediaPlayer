import be.tarsos.dsp.AudioDispatcher;
import be.tarsos.dsp.AudioEvent;
import be.tarsos.dsp.AudioProcessor;
import be.tarsos.dsp.io.jvm.JVMAudioInputStream;
import be.tarsos.dsp.resample.RateTransposer;
import be.tarsos.dsp.effects.DelayEffect;
import be.tarsos.dsp.filters.LowPassSP;
import be.tarsos.dsp.filters.HighPass;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;
import java.io.File;

public class AudioPlayer {
    private File currentFile;
    private AudioDispatcher dispatcher;
    private Thread dispatcherThread;
    private SourceDataLine lineOut;
    private boolean isPlaying = false;

    public void load(File file) {
        this.currentFile = file;
    }

    public boolean isFileLoaded() {
        return currentFile != null;
    }

    public String getFileName() {
        return currentFile != null ? currentFile.getName() : "";
    }

    public void play(float speed, String effect, int strength) throws Exception {
        pause();

        if (currentFile == null) return;

        AudioInputStream originalStream = AudioSystem.getAudioInputStream(currentFile);
        float sampleRate = originalStream.getFormat().getSampleRate();

        javax.sound.sampled.AudioFormat monoFormat = new javax.sound.sampled.AudioFormat(
                sampleRate, 16, 1, true, false
        );

        AudioInputStream convertedStream = AudioSystem.getAudioInputStream(monoFormat, originalStream);
        JVMAudioInputStream tarsosStream = new JVMAudioInputStream(convertedStream);

        int bufferSize = 4096;
        dispatcher = new AudioDispatcher(tarsosStream, bufferSize, 0);

        if (speed != 1.0f) {
            dispatcher.addAudioProcessor(new RateTransposer(speed));
        }

        float normalizedStrength = strength / 100.0f;
        switch (effect.toLowerCase()) {
            case "echo":
                if (strength > 0) dispatcher.addAudioProcessor(new DelayEffect(0.5, normalizedStrength, sampleRate));
                break;
            case "reverb":
                if (strength > 0) {
                    dispatcher.addAudioProcessor(new DelayEffect(0.03, normalizedStrength * 0.7f, sampleRate));
                    dispatcher.addAudioProcessor(new DelayEffect(0.06, normalizedStrength * 0.5f, sampleRate));
                }
                break;
            case "filter":
                if (strength > 0) {
                    if (strength < 50) {
                        dispatcher.addAudioProcessor(new LowPassSP(500 + (strength * 50), sampleRate));
                    } else {
                        dispatcher.addAudioProcessor(new HighPass(100 + ((strength - 50) * 100), sampleRate));
                    }
                }
                break;
            case "wash":
                if (strength > 0) dispatcher.addAudioProcessor(new DelayEffect(0.005 + (normalizedStrength * 0.02), 0.6, sampleRate));
                break;
            case "roll":
                if (strength > 0) {
                    dispatcher.addAudioProcessor(new LowPassSP(150, sampleRate));
                    dispatcher.addAudioProcessor(new DelayEffect(0.4, normalizedStrength * 0.8f, sampleRate));
                }
                break;
            default:
                break;
        }

        DataLine.Info info = new DataLine.Info(SourceDataLine.class, monoFormat);
        lineOut = (SourceDataLine) AudioSystem.getLine(info);
        lineOut.open(monoFormat, bufferSize);
        lineOut.start();

        dispatcher.addAudioProcessor(new AudioProcessor() {
            @Override
            public boolean process(AudioEvent audioEvent) {
                byte[] audioBuffer = audioEvent.getByteBuffer();
                if (lineOut != null && lineOut.isOpen()) {
                    lineOut.write(audioBuffer, 0, audioBuffer.length);
                }
                return true;
            }
            @Override
            public void processingFinished() {
                cleanupLine();
            }
        });

        isPlaying = true;
        dispatcherThread = new Thread(dispatcher, "Audio Engine Thread");
        dispatcherThread.start();
    }

    public void pause() {
        if (isPlaying) {
            isPlaying = false;
            if (dispatcher != null) {
                dispatcher.stop();
            }
            cleanupLine();
            if (dispatcherThread != null && dispatcherThread.isAlive()) {
                dispatcherThread.interrupt();
                dispatcherThread = null;
            }
        }
    }

    private void cleanupLine() {
        if (lineOut != null) {
            if (lineOut.isActive()) lineOut.stop();
            if (lineOut.isOpen()) lineOut.close();
            lineOut = null;
        }
    }
}