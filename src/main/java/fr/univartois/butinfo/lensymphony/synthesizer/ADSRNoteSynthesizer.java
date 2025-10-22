package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * The {@code ADSRNoteSynthesizer} class applies an amplitude envelope
 * (Attack, Decay, Sustain, Release) to another {@link NoteSynthesizer}.
 * It computes the envelope directly in the sample domain to avoid unit mismatches.
 *
 * @author Killian
 * @version 1.3
 */
public class ADSRNoteSynthesizer extends AbstractNoteSynthesizer {

    private final NoteSynthesizer baseSynth;

    private final double attack;   // proportion of note duration [0..1]
    private final double decay;    // proportion of note duration [0..1]
    private final double sustain;  // level [0..1]
    private final double release;  // proportion of note duration [0..1]

    public ADSRNoteSynthesizer(NoteSynthesizer baseSynth,
                               double attack,
                               double decay,
                               double sustain,
                               double release) {
        super(0); // ADSR does not add harmonics
        this.baseSynth  = baseSynth;
        this.attack     = attack;
        this.decay      = decay;
        this.sustain    = sustain;
        this.release    = release;
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        // Get base signal (fixed length)
        double[] samples = baseSynth.synthesize(note, tempo, volume);
        int total = samples.length;

        if (total == 0) {
            return samples;
        }

        // Convert ADSR proportions into SAMPLE COUNTS (no seconds/ms confusion)
        int attackN  = (int)Math.round(attack  * total);
        int decayN   = (int)Math.round(decay   * total);
        int releaseN = (int)Math.round(release * total);

        // Ensure ranges are consistent
        if (attackN < 0)  attackN = 0;
        if (decayN  < 0)  decayN  = 0;
        if (releaseN < 0) releaseN = 0;

        int sustainStart = Math.min(attackN + decayN, total);
        int releaseStart = Math.max(total - releaseN, sustainStart);

        for (int i = 0; i < total; i++) {
            double gain;

            if (attackN > 0 && i < attackN) {
                // Attack: 0 → 1
                gain = (double)i / attackN;

            } else if (decayN > 0 && i < sustainStart) {
                // Decay: 1 → sustain
                double dt = (double)(i - attackN) / decayN;
                gain = 1.0 - dt * (1.0 - sustain);

            } else if (i < releaseStart) {
                // Sustain: constant
                gain = sustain;

            } else if (releaseN > 0) {
                // Release: sustain → 0
                double rt = (double)(i - releaseStart) / releaseN;
                if (rt > 1.0) rt = 1.0;
                gain = sustain * (1.0 - rt);

            } else {
                // No release time: hold sustain
                gain = sustain;
            }

            // Clamp for safety
            if (gain < 0) gain = 0;
            else if (gain > 1) gain = 1;

            samples[i] *= gain;
        }

        return samples; // same array, same length
    }
}
