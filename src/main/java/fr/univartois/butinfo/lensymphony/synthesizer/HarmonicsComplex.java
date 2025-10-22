package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

import java.util.function.BiFunction;
import java.util.function.IntUnaryOperator;

/**
 * Note synthesiser decorator that allows complex harmonics to be added
 * to a sound already synthesised by another basic synthesiser.
 * <p>
 * Each harmonic is calculated according to an index function {@code hFunction}
 * that defines the order of the harmonics (e.g., skipping certain harmonics),
 * and an amplitude function {@code aFunction} that can vary
 * the amplitude of each harmonic over time.
 * </p>
 * <p>
 * The generic formula used is:
 * <pre>
 * s(t) = (V / n) * Σ[i=1..n] a(i, t) * sin(2π * h(i) * f * t)
 * </pre>
 * where:
 * <ul>
 *   <li>V: volume</li>
 *   <li>n: number of harmonics</li>
 *   <li>a(i, t): amplitude of harmonic i at time t</li>
 *   <li>h(i): index of harmonic i</li>
 *   <li>f: fundamental frequency</li>
 * </ul>
 * </p>
 * @author Lebas Enzo
 * @version 0.1.0
 */
public class HarmonicsComplex extends AbstractNoteSynthesizer {
    private final NoteSynthesizer baseSynthesizer;

    private final IntUnaryOperator hFunction;
    private final BiFunction<Integer, Double, Double> aFunction;

    /**
     * Creates a new HarmonicNoteSynthesizer that decorates another synthesizer.
     *
     * @param baseSynthesizer The base synthesizer to decorate.
     * @param harmonicsCount  The number of harmonics to add.
     */
    public HarmonicsComplex(NoteSynthesizer baseSynthesizer, int harmonicsCount, IntUnaryOperator hFunction, BiFunction<Integer, Double, Double> aFunction) {
        super(harmonicsCount);
        this.baseSynthesizer = baseSynthesizer;
        this.hFunction = hFunction;
        this.aFunction = aFunction;

    }
    /**
     * Default constructor with standard functions:
     * h(i) = i (consecutive harmonics),
     * a(i, t) = 1 / √i (decreasing amplitudes).
     *
     * @param baseSynthesizer The base synthesiser to be decorated.
     * @param harmonicsCount  The number of harmonics to add.
     */
    public HarmonicsComplex(NoteSynthesizer baseSynthesizer, int harmonicsCount) {
        this(
                baseSynthesizer,
                harmonicsCount,
                i -> i,
                (i, t) -> 1.0 / Math.sqrt(i)
        );
    }
    /**
     * Synthesises the audio signal for a given note by adding complex harmonics.
     *
     * @param note   The note to be synthesised, containing the frequency.
     * @param tempo  The tempo (not used here).
     * @param volume The overall volume of the sound.
     * @return An array of audio samples representing the synthesised signal with harmonics.
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        //call the basic synthesiser
        double[] signal = baseSynthesizer.synthesize(note, tempo, volume);
        //we directly return this basic signal
        if (this.harmonicsCount == 1) {
            return signal;
        }
        // the note is a rest
        if (note.getFrequency() == 0) {
            return signal;
        } else {
            for (int i = 0; i < signal.length; i++) {
                double time = (double) i / NoteSynthesizer.SAMPLE_RATE;
                double sample = 0.0;

                for (int hIndex = 1; hIndex <= harmonicsCount; hIndex++) {
                    int harmonic = hFunction.applyAsInt(hIndex);
                    double amplitude = aFunction.apply(hIndex, time);
                    sample += amplitude * Math.sin(2 * Math.PI * harmonic * note.getFrequency() * time);
                }
                signal[i] = (volume / harmonicsCount) * sample;
            }
            return signal;
        }
    }
}

