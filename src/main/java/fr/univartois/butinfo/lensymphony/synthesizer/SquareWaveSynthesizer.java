package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
/**
 * Synthesizer generating a square wave signal.
 * Produces a bright, electronic tone similar to classic 8-bit sounds.
 * @author Lebas Enzo
 * @version 0.1.0
 */
public class SquareWaveSynthesizer implements NoteSynthesizer {
    /**
     * The single instance of this synthesizer (Singleton pattern).
     */
    private static final SquareWaveSynthesizer INSTANCE = new SquareWaveSynthesizer();
    /**
     * Private constructor to prevent external instantiation.
     * Use {@link #getInstance()} to access the unique instance.
     */
    public SquareWaveSynthesizer() {
    }
    /**
     * Returns the unique instance of the {@link SquareWaveSynthesizer}.
     *
     * @return the singleton instance of this synthesizer
     */
    public static SquareWaveSynthesizer getInstance() {
        return INSTANCE;
    }
    /**
     * Synthesizes a musical note as a square wave.
     * <p>
     * The signal alternates between +volume and -volume, producing
     * a sharp, digital sound similar to early video game tones.
     * </p>
     *
     * @param note   the note to synthesize (contains frequency and duration)
     * @param tempo  the tempo in beats per minute
     * @param volume the volume (amplitude) of the sound, typically between 0.0 and 1.0
     * @return an array of audio samples representing the square wave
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
            samples[i] = volume * Math.signum(Math.sin(2 * Math.PI * f * t));
        }

        return samples;


    }
}
