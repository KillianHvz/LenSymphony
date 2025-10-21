package fr.univartois.butinfo.lensymphony.synthesizer;

import java.util.ArrayList;
import java.util.List;

/**
 * The {@code CompositeMusicSynthesizer} class implements the {@link MusicSynthesizer} interface
 * and allows combining multiple synthesizers into a single composite sound.
 * <p>
 * Each individual synthesizer is first synthesized separately, and then their audio samples
 * are mixed together and averaged to prevent clipping. The resulting samples are clamped
 * to the range [-1, 1] to ensure valid audio output.
 * </p>
 *
 * <p>Example usage:</p>
 * <pre>{@code
 * List<MusicSynthesizer> synths = List.of(new SineWaveSynth(), new SquareWaveSynth());
 * CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(synths);
 * composite.synthesize();
 * double[] result = composite.getSamples();
 * }</pre>
 *
 * @author Léo Monsterleet
 * @version 1.0
 */
public class CompositeMusicSynthesizer implements MusicSynthesizer {

    /**
     * The list of individual synthesizers to be combined.
     */
    private final List<MusicSynthesizer> synthesizers;

    /**
     * The array of mixed and normalized audio samples.
     * <p>
     * This field remains {@code null} until {@link #synthesize()} has been called.
     * </p>
     */
    private double[] mixedSamples = null;

    /**
     * Creates a new {@code CompositeMusicSynthesizer} from an existing list of synthesizers.
     *
     * @param synthesizers The list of synthesizers to combine.
     *                     A defensive copy of the list is created to ensure immutability.
     */
    public CompositeMusicSynthesizer(List<MusicSynthesizer> synthesizers) {
        this.synthesizers = new ArrayList<>(synthesizers);
    }

    /**
     * Synthesizes the combined audio signal from all contained synthesizers.
     * <ul>
     *   <li>Each individual synthesizer is first synthesized.</li>
     *   <li>All generated samples are summed together.</li>
     *   <li>The resulting samples are averaged to prevent clipping.</li>
     *   <li>Each sample is clamped to the range [-1, 1] to ensure valid output.</li>
     * </ul>
     * <p>
     * If no synthesizers are present, the result will be an empty array.
     * </p>
     */
    @Override
    public void synthesize() {
        // First, synthesize all individual synthesizers
        for (MusicSynthesizer synth : synthesizers) {
            synth.synthesize();
        }

        // Handle the empty case
        if (synthesizers.isEmpty()) {
            mixedSamples = new double[0];
            return;
        }

        // Find the maximum sample length
        int maxLength = 0;
        for (MusicSynthesizer synth : synthesizers) {
            maxLength = Math.max(maxLength, synth.getSamples().length);
        }

        // Initialize temporary mix buffer
        double[] mixBuffer = new double[maxLength];

        // Sum samples from all synthesizers
        for (MusicSynthesizer synth : synthesizers) {
            double[] samples = synth.getSamples();
            for (int i = 0; i < samples.length; i++) {
                mixBuffer[i] += samples[i];
            }
        }

        // Average and normalize the result
        int numSynthesizers = synthesizers.size();
        mixedSamples = new double[maxLength];
        for (int i = 0; i < maxLength; i++) {
            mixedSamples[i] = mixBuffer[i] / numSynthesizers;

            // Clamp samples to [-1, 1]
            if (mixedSamples[i] > 1.0) {
                mixedSamples[i] = 1.0;
            } else if (mixedSamples[i] < -1.0) {
                mixedSamples[i] = -1.0;
            }
        }
    }

    /**
     * Returns the array of synthesized audio samples.
     * <p>
     * If {@link #synthesize()} has not been called yet, an empty array is returned.
     * </p>
     *
     * @return A {@code double[]} array representing the synthesized audio samples.
     */
    @Override
    public double[] getSamples() {
        if (mixedSamples == null) {
            return new double[0];
        }
        return mixedSamples;
    }

    /**
     * Returns the number of synthesizers contained within this composite synthesizer.
     *
     * @return The number of internal synthesizers.
     */
    public int getSynthesizerCount() {
        return synthesizers.size();
    }
}
