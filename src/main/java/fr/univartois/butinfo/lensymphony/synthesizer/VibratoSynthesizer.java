package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * A decorator class that adds vibrato effect to an existing NoteSynthesizer.
 *
 * Vibrato is a musical effect consisting of a regular, pulsating change of pitch.
 * It is characterized by a depth (amplitude) and speed (frequency) according to the formula:
 * ∇(t) = depth · sin(2π · speed · t)
 *
 * The modified sound is produced by combining the original samples with the vibrato values:
 * s′(t) = s(t) + ∇(t)
 *
 * This class follows the decorator pattern, allowing vibrato to be added to any
 * existing NoteSynthesizer implementation without modifying the original synthesizer.
 *
 * @author Léo Monsterleet
 * @version 1.0
 */
public class VibratoSynthesizer extends AbstractNoteSynthesizer {

    /**
     * The depth (amplitude) of the vibrato effect.
     * This determines the intensity of the pitch modulation.
     */
    private final double depth;

    /**
     * The speed (frequency) of the vibrato effect in Hertz.
     * This determines how rapidly the pitch oscillates.
     */
    private final double speed;

    /**
     * Constructs a new VibratoSynthesizer with the specified parameters.
     *
     * @param depth the depth (amplitude) of the vibrato effect.
     *        Must be a positive value.
     * @param speed the speed (frequency) of the vibrato effect in Hertz.
     *        Must be a positive value.
     * @param baseSynth the NoteSynthesizer to be decorated with vibrato effect.
     *        Cannot be null.
     * @throws IllegalArgumentException if depth or speed are not positive values,
     *         or if noteSynthesizer is null
     */
    public VibratoSynthesizer(double depth, double speed, NoteSynthesizer baseSynth) {
        super(baseSynth);
        if (depth <= 0 || speed <= 0) {
            throw new IllegalArgumentException("Depth and speed must be positive values");
        }
        if (baseSynth == null) {
            throw new IllegalArgumentException("NoteSynthesizer cannot be null");
        }
        this.depth = depth;
        this.speed = speed;
    }

    /**
     * Synthesizes audio samples for the given note with vibrato effect applied.
     *
     * <p>This method:
     * <ol>
     *   <li>Delegates to the decorated NoteSynthesizer to obtain the original audio samples</li>
     *   <li>Calculates vibrato values for each sample using the formula:
     *       ∇(t) = depth · sin(2π · speed · t)</li>
     *   <li>Combines the original samples with vibrato values:
     *       s′(t) = s(t) + ∇(t)</li>
     * </ol>
     *
     * <p>The resulting audio samples will exhibit the characteristic "vibrating"
     * quality of the vibrato effect.</p>
     *
     * @param note the note to synthesize
     * @param tempo the tempo in beats per minute (BPM)
     * @param volume the volume level between 0.0 and 1.0
     * @return an array of double values representing the audio samples
     *         with vibrato effect applied. The array has the same length as
     *         the original samples from the decorated synthesizer.
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double[] originalSamples = baseSynth.synthesize(note, tempo, volume);

        double[] vibratoSamples = new double[originalSamples.length];
        for (int i = 0; i < originalSamples.length; i++) {
            double t = (double) i / NoteSynthesizer.SAMPLE_RATE;

            double vibratoValue = depth * Math.sin(2 * Math.PI * speed * t);
            vibratoSamples[i] = originalSamples[i] + vibratoValue;
        }
        return vibratoSamples;
    }
}