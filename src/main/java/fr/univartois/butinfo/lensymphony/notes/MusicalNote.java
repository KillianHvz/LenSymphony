package fr.univartois.butinfo.lensymphony.notes;

/**
 * Represents a simple musical note
 * A note has a pitch (frequency) and a rhythmic value (duration)
 *
 * @author Killian Havez
 *
 * @version 0.1.0
 */

public class MusicalNote implements Note {

    private final NotePitch pitch;

    private final NoteValue value;

    public MusicalNote(NotePitch pitch, NoteValue value) {
        this.pitch = pitch;
        this.value = value;
    }

    /**
     * Returns the pitch of this note.
     */
    public NotePitch getPitch() {
        return pitch;
    }

    /**
     * Returns the value of this note.
     */
    public NoteValue getValue() {
        return value;
    }

    /**
     * Returns the frequency of this note in Hertz (Hz).
     */
    @Override
    public double getFrequency() {
        return pitch.frequency();
    }

    /**
     * Returns the duration of this note in milliseconds,
     * based on the given tempo (in BPM).
     */
    @Override
    public int getDuration(int tempo) {
        return value.duration(tempo);
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", pitch, value);
    }
}