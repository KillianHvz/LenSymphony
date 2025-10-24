package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

public class TriangleWaveSynthesizer implements NoteSynthesizer {
    /**
     * The single instance of this synthesizer (Singleton pattern).
     */
    private static final TriangleWaveSynthesizer INSTANCE = new TriangleWaveSynthesizer();
    /**
     * Private constructor to prevent external instantiation.
     * Use {@link #getInstance()} to retrieve the instance.
     */
    private TriangleWaveSynthesizer() {}
    /**
     * Returns the singleton instance of this synthesizer.
     *
     * @return the unique {@link TriangleWaveSynthesizer} instance
     */
    public static TriangleWaveSynthesizer getInstance() {
        return INSTANCE;
    }
    /**
     * Synthesizes a musical note as a triangle wave.
     * <p>
     * The generated waveform is smoother than square waves, giving
     * a round and soft sound characteristic of certain woodwind
     * and electronic instruments.
     * </p>
     *
     * @param note   the note to synthesize (contains frequency and duration)
     * @param tempo  the tempo in beats per minute
     * @param volume the volume (amplitude) of the sound, typically between 0.0 and 1.0
     * @return an array of audio samples representing the triangle wave
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double durationSeconds = note.getDuration(tempo) / 1000.0;
        int samplesCount = (int) (SAMPLE_RATE * durationSeconds);
        double[] samples = new double[samplesCount];

        if (note.getFrequency() == 0) return samples;

        double f = note.getFrequency();
        for (int i = 0; i < samplesCount; i++) {
            double t = i / (double) SAMPLE_RATE;
            samples[i] = volume * (2 / Math.PI) * Math.asin(Math.sin(2 * Math.PI * f * t));
        }

        return samples;
    }
}
