package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * The ADSRNoteSynthesizer class applies an amplitude envelope (Attack, Decay,
 * Sustain, Release) to another {@link NoteSynthesizer}.
 *
 * This decorator makes the sound more realistic by controlling its volume evolution
 * over time.
 *
 * @author Killian
 * @version 1.0
 */
public class ADSRNoteSynthesizer implements NoteSynthesizer {

    /**
     * The base synthesizer being decorated.
     */
    private final NoteSynthesizer baseSynth;

    /**
     * Attack duration (as a proportion of the note duration, between 0 and 1).
     */
    private final double attack;

    /**
     * Decay duration (as a proportion of the note duration, between 0 and 1).
     */
    private final double decay;

    /**
     * Sustain level (value between 0 and 1).
     */
    private final double sustain;

    /**
     * Release duration (as a proportion of the note duration, between 0 and 1).
     */
    private final double release;

    /**
     * Creates a new ADSR decorator for a given synthesizer.
     *
     * @param baseSynth The synthesizer to decorate.
     * @param attack Attack phase duration (as a proportion of the note).
     * @param decay Decay phase duration (as a proportion of the note).
     * @param sustain Sustain level (0–1).
     * @param release Release phase duration (as a proportion of the note).
     */
    public ADSRNoteSynthesizer(NoteSynthesizer baseSynth,
                               double attack,
                               double decay,
                               double sustain,
                               double release) {
        this.baseSynth = baseSynth;
        this.attack = attack;
        this.decay = decay;
        this.sustain = sustain;
        this.release = release;
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        // Generate base samples
        double[] samples = baseSynth.synthesize(note, tempo, volume);
        double duration = note.getDuration(tempo);
        int totalSamples = samples.length;

        // Convert proportions to absolute times (in seconds)
        double attackTime = attack * duration;
        double decayTime = decay * duration;
        double releaseTime = release * duration;
        double sustainStart = attackTime + decayTime;
        double releaseStart = duration - releaseTime;

        // Apply the ADSR envelope
        for (int i = 0; i < totalSamples; i++) {
            double t = (double) i / SAMPLE_RATE;
            double gain;

            if (t < attackTime) {
                // Attack phase: rises from 0 to 1
                gain = t / attackTime;
            } else if (t < sustainStart) {
                // Decay phase: decreases from 1 to sustain
                double dt = (t - attackTime) / decayTime;
                gain = 1 - dt * (1 - sustain);
            } else if (t < releaseStart) {
                // Sustain phase: constant level
                gain = sustain;
            } else {
                // Release phase: fades to 0
                double rt = (t - releaseStart) / releaseTime;
                gain = sustain * (1 - rt);
            }

            // Apply the gain to the current sample
            samples[i] *= gain;
        }

        return samples;
    }
}
