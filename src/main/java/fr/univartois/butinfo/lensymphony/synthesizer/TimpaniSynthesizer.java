package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * A synthesizer that generates the sound of timpani (kettle drums).
 * Unlike the bass drum, the timpani sound depends on the note being played.
 * The frequency of the sound slightly decreases over time, starting from the
 * frequency of the note and ending around 60% of that frequency. This
 * reproduces the characteristic resonant "bloom" of orchestral timpani.
 *
 * The instantaneous frequency is given by:
 *     f(t) = f + (t * (0.6 * f - f)) / D
 * and the waveform:
 *     s(t) = V * exp(-3t) * sin(2π * f(t) * t)
 * where:
 * This class follows the Singleton design pattern — only one instance
 * of {@code TimpaniSynthesizer} exists in the program.
 *
 * @author Killian
 * @version 1.0
 */
public final class TimpaniSynthesizer implements NoteSynthesizer {

    /**
     * The single shared instance of this synthesizer (Singleton pattern).
     */
    private static final TimpaniSynthesizer INSTANCE = new TimpaniSynthesizer();

    /**
     * Private constructor to prevent external instantiation.
     */
    private TimpaniSynthesizer() {
        // Singleton pattern
    }

    /**
     * Returns the single instance of the {@code TimpaniSynthesizer}.
     *
     * @return The unique {@code NoteSynthesizer} instance.
     */
    public static NoteSynthesizer getInstance() {
        return INSTANCE;
    }

    /**
     * Synthesizes the sound of timpani for a given note.
     *
     * The frequency slightly decreases during the note, simulating
     * the natural detuning effect of a real timpani membrane.
     *
     * @param note   The note to synthesize.
     * @param tempo  The tempo in beats per minute (BPM).
     * @param volume The playback volume (0.0–1.0).
     *
     * @return A double array containing the synthesized samples.
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double duration = note.getDuration(tempo) / 1000.0; // Convert ms to seconds
        int totalSamples = (int) (SAMPLE_RATE * duration);
        double[] samples = new double[totalSamples];

        // No sound for rests
        if (note.getFrequency() == 0) {
            return samples;
        }

        // Starting and ending frequencies depend on the note
        double fStart = note.getFrequency();
        double fEnd = 0.6 * fStart;

        // Generate the timpani waveform
        for (int i = 0; i < totalSamples; i++) {
            double t = i / (double) SAMPLE_RATE;

            // Frequency interpolation between fStart and fEnd
            double currentFreq = fStart + (t * (fEnd - fStart)) / duration;

            // Exponential amplitude decay
            double envelope = Math.exp(-3.0 * t);

            // Final waveform sample
            samples[i] = volume * envelope * Math.sin(2 * Math.PI * currentFreq * t);
        }

        return samples;
    }
}
