package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;


public abstract class AbstractNoteSynthesizer implements NoteSynthesizer {

    /**
     * Number of harmonics to add to the base signal.
     */
    protected final int harmonicsCount;

    /**
     * Constructor for the abstract class {@code AbstractNoteSynthesizer}.
     *
     * @param harmonicsCount The number of harmonics to use.
     */
    protected AbstractNoteSynthesizer(int harmonicsCount) {
        this.harmonicsCount = harmonicsCount;
    }

    /**
     * Abstract method that subclasses must implement to
     * generate the audio signal corresponding to a note.
     *
     * @param note   The note to be synthesised.
     * @param tempo  The tempo in beats per minute (BPM).
     * @param volume The volume (between 0.0 and 1.0).
     * @return An array of doubles representing the audio samples.
     */
    @Override
    public abstract double[] synthesize(Note note, int tempo, double volume);
}
