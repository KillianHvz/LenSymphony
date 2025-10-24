package fr.univartois.butinfo.lensymphony.musicxml;

import javax.sound.sampled.*;
import java.io.*;

/**
 * A utility class to save raw synthesized audio samples into a standard 16-bit PCM WAV file.
 */
public final class WavFileWriter {

    private static final float SAMPLE_RATE = 44100f; // Standard CD quality

    private WavFileWriter() {
        throw new AssertionError("No WavFileWriter instances allowed");
    }

    /**
     * Writes the given audio samples into a WAV file.
     *
     * @param file    The file to write to.
     * @param samples The audio samples as double values in [-1.0, 1.0].
     * @throws IOException If an I/O error occurs.
     */
    public static void write(File file, double[] samples) throws IOException {
        byte[] buffer = new byte[samples.length * 2]; // 16-bit PCM = 2 bytes per sample

        int bufferIndex = 0;
        for (double sample : samples) {
            if (sample > 1.0) sample = 1.0;
            if (sample < -1.0) sample = -1.0;

            short pcm = (short) (sample * Short.MAX_VALUE);
            buffer[bufferIndex++] = (byte) (pcm & 0xFF);
            buffer[bufferIndex++] = (byte) ((pcm >> 8) & 0xFF);
        }

        AudioFormat format = new AudioFormat(
                SAMPLE_RATE,
                16, // bits per sample
                1,  // mono
                true,
                false
        );

        try (ByteArrayInputStream bais = new ByteArrayInputStream(buffer);
             AudioInputStream audioStream = new AudioInputStream(bais, format, samples.length)) {
            AudioSystem.write(audioStream, AudioFileFormat.Type.WAVE, file);
        }
    }
}
