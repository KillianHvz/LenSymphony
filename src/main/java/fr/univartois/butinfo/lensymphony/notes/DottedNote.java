package fr.univartois.butinfo.lensymphony.notes;

/**
 * Represents a dotted note (decorator pattern).
 * It extends the duration of the wrapped note by half of its original duration.
 *
 * @author Killian Havez
 * @version 0.1.0
 */

public class DottedNote implements Note {

    private final Note decoratedNote;

    /**
     * Creates a new dotted note decorating another note.
     *
     * @param decoratedNote The note to decorate.
     */
    public DottedNote(Note decoratedNote) {
        this.decoratedNote = decoratedNote;
    }

    @Override
    public double getFrequency() {
        // same pitch as the decorated note
        return decoratedNote.getFrequency();
    }

    @Override
    public int getDuration(int tempo) {
        // 1.5 × the original duration
        return (int) (decoratedNote.getDuration(tempo) * 1.5);
    }

    @Override
    public String toString() {
        return decoratedNote.toString() + " (dotted)";
    }
}
