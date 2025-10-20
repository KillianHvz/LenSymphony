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
     * Retourne la fréquence associée à cette note.
     *
     * Comme il s’agit d’une note de silence, la fréquence est toujours égale à 0 Hz.
     * 
     *
     * @return {@code 0.0}, car une note de silence ne produit aucun son.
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


