package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import java.util.Random;

/**
 * The {@code SnareDrumSynthesizer} class implements a percussive synthesizer
 * that produces a sound similar to a snare drum.
 *
 * <p>
 * This synthesizer generates white noise modulated by a sharp amplitude
 * envelope — a fast attack followed by an exponential decay — to simulate
 * the short, crisp "hit" of a snare drum.
 * </p>
 *
 * <p>
 * It follows the <strong>Singleton pattern</strong> since there is no need
 * for multiple instances of the same snare synthesizer. The single shared
 * instance can be accessed via {@link #getInstance()}.
 * </p>
 *
 * <h2>Sound Model</h2>
 * <ul>
 *     <li>White noise forms the base sound (using {@link Random})</li>
 *     <li>An exponential envelope controls amplitude over time</li>
 *     <li>Short attack phase (~10 ms) and rapid decay create a percussive feel</li>
 * </ul>
 *
 * <p>The resulting waveform can be expressed as:</p>
 * <pre>
 * s(t) = V * E(t) * random(-1, 1)
 * </pre>
 * where:
 * <ul>
 *     <li>{@code V} is the volume (0.0–1.0)</li>
 *     <li>{@code E(t)} is the amplitude envelope (attack + decay)</li>
 *     <li>{@code random(-1, 1)} is the white noise component</li>
 * </ul>
 *
 * @author Léo Monsterleet
 * @version 1.0
 */
public class SnareDrumSynthesizer implements NoteSynthesizer {

    /**
     * Singleton instance of the snare drum synthesizer.
     */
    private static final SnareDrumSynthesizer INSTANCE = new SnareDrumSynthesizer();

    /**
     * Returns the singleton instance of {@code SnareDrumSynthesizer}.
     *
     * @return the single shared {@code SnareDrumSynthesizer} instance.
     */
    public static SnareDrumSynthesizer getInstance() {
        return INSTANCE;
    }

    /**
     * Duration (in seconds) of the attack phase.
     * This defines how quickly the sound reaches its peak amplitude.
     */
    private final double attackTime;

    /**
     * Random number generator used to create white noise.
     */
    private final Random random;

    /**
     * Constructs a new {@code SnareDrumSynthesizer} with default envelope parameters.
     * <p>
     * Attack time is fixed to 10 ms, and the exponential decay is defined
     * in the {@link #calculateEnvelope(double)} method.
     * </p>
     */
    public SnareDrumSynthesizer() {
        super();
        this.attackTime = 0.01;
        this.random = new Random();
    }

    /**
     * Calculates the amplitude envelope value at a given time {@code t}.
     * <ul>
     *     <li>If {@code t < attackTime}, amplitude increases linearly (attack phase)</li>
     *     <li>Otherwise, amplitude decays exponentially (decay phase)</li>
     * </ul>
     *
     * @param t The elapsed time since the beginning of the note, in seconds.
     * @return The envelope amplitude value at time {@code t}.
     */
    private double calculateEnvelope(double t) {
        if (t < attackTime) {
            return t / attackTime;
        } else {
            return Math.exp(15 * (attackTime - t));
        }
    }

    /**
     * Synthesizes a snare drum–like sound as an array of audio samples.
     *
     * <p>
     * The sound is created by combining random noise with a time-dependent
     * amplitude envelope that shapes the transient hit.
     * </p>
     *
     * @param note   The {@link Note} to be synthesized.
     *               Its duration determines the total sample count.
     * @param tempo  The tempo in beats per minute (BPM).
     * @param volume The overall sound volume (a value between 0.0 and 1.0).
     * @return An array of {@code double} values representing the synthesized
     *         snare drum audio samples.
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        int durationMs = note.getDuration(tempo);
        double totalTime = durationMs / 1000.0;
        int sampleCount = (int) (totalTime * SAMPLE_RATE);
        double[] samples = new double[sampleCount];
        double [] si = new double[sampleCount];

        if (note.getFrequency()==0){
            return si;
        }
        for (int i = 0; i < sampleCount; i++) {
            double t = (double) i / SAMPLE_RATE;
            samples[i] = volume * calculateEnvelope(t) * random.nextDouble(-1, 1);
        }
        return samples;
    }
}

