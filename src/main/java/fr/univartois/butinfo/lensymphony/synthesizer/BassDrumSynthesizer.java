package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * A synthesizer that generates a bass drum (kick drum) sound.
 * The sound is a deep, short tone with an exponentially decaying amplitude
 * and a frequency that drops over time.
 *
 * Formula:
 *   f(t) = fStart + t * (fEnd - fStart) / D
 *   s(t) = V * exp(-5t) * sin(2π * f(t) * t)
 *
 * @author Killian
 * @version 1.0
 */

public final class BassDrumSynthesizer implements NoteSynthesizer {

    /**
     * The single shared instance of this synthesizer (Singleton pattern).
     */
    private static final BassDrumSynthesizer INSTANCE = new BassDrumSynthesizer();

    /**
     * Private constructor to prevent external instantiation.
     * The synthesizer should be accessed via {@link #getInstance()}.
     */
    private BassDrumSynthesizer() {
        // Singleton pattern
    }

    /**
     * Returns the single instance of the {@code BassDrumSynthesizer}.
     *
     * @return The unique {@code NoteSynthesizer} instance.
     */
    public static NoteSynthesizer getInstance() {
        return INSTANCE;
    }

    /**
     * Synthesizes a bass drum sound based on the given note parameters.
     * The generated waveform starts at {@code fStart} Hz and smoothly decreases
     * to {@code fEnd} Hz while its amplitude exponentially decays to zero.
     *
     * @param note   The note object (its pitch value is ignored for percussion).
     * @param tempo  The tempo in beats per minute (BPM).
     * @param volume The playback volume, between 0.0 and 1.0.
     *
     * @return A double array containing the synthesized audio samples.
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume){
        double duration = note.getDuration(tempo)/1000.;
        int totalSamples = (int) (SAMPLE_RATE * duration);
        double[] samples = new double[totalSamples];

        if(note.getFrequency() == 0) {
            return samples;
        }

        double fStart = 60.0;
        double fEnd = 40.0;

        for (int i = 0; i < totalSamples; i++) {
            double t = i / (double) SAMPLE_RATE;
            double f = fStart + t * (fEnd - fStart) / duration;
            double s = volume * Math.exp(-5 * t) * Math.sin(2 * Math.PI * f * t);
            samples[i] = s;
        }
        return samples;
    }
}
