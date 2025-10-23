package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * The {@code AbstractNoteSynthesizer} class provides a common base
 * for all note synthesizers that generate sound signals.
 *
 * It defines shared attributes (such as the number of harmonics)
 * and enforces a common interface for subclasses to implement
 * their own sound synthesis logic.
 *
 * @author Killian
 * @version 1.0
 */
public abstract class AbstractNoteSynthesizer implements NoteSynthesizer {

    /**
     * Number of harmonics to add to the base signal.
     */
    protected final NoteSynthesizer baseSynth;

    /**
     * Constructs an {@code AbstractNoteSynthesizer}.
     *
     * @param baseSynth The number of harmonics to use.
     */
    protected AbstractNoteSynthesizer(NoteSynthesizer baseSynth) {
        this.baseSynth = baseSynth;
    }

    /**
     * Abstract method that subclasses must implement to generate
     * the audio signal corresponding to a note.
     *
     * @param note   The note to synthesize.
     * @param tempo  The tempo in beats per minute (BPM).
     * @param volume The volume (between 0.0 and 1.0).
     * @return A {@code double[]} array representing the audio samples.
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume){
        return this.baseSynth.synthesize(note, tempo, volume);
    }
}
