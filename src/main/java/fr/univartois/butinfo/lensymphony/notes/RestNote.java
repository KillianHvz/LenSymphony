
package fr.univartois.butinfo.lensymphony.notes;

/**
 * The type RestNote
 *
 * @author enzo.lebas
 * @version 0.1.1
 */
public class RestNote implements Note {
    /**
     * The note value, representing the duration of the rest
     * (e.g., quarter note, half note, eighth note, etc.).
     */
    private final NoteValue value;
    
    public RestNote(NoteValue value) {
        this.value = value;
    }
    /**
     * Returns the frequency associated with this note.
     *
     * As this is a rest note, the frequency is always equal to 0 Hz.
     * 
     *
     * @return {@code 0.0}, as a rest note does not produce any sound.
     */
    @Override
    public double getFrequency() {
        return 0;
    }
    /**
     * Calculates the duration  of this rest note
     * based on the tempo provided.
     *
     * @param tempo The tempo of the composition
     * @return The duration of the rest, calculated from the note value.
     */
    @Override
    public int getDuration(int tempo) {
        return value.duration(tempo);
    }
}



