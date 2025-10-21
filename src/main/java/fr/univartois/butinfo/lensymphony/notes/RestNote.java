<<<<<<< HEAD
/**
 * Ce fichier fait partie du projet lensymphony-sae.
 *
 * (c) 2025 enzo.lebas
 * Tous droits réservés.
 */

package fr.univartois.butinfo.lensymphony.notes;


/**
 * The type SilenceNote
 *
 * @author enzo.lebas
 *
 * @version 0.1.0
 */
public class RestNote implements Note{
        private final NoteValue value;
        private static RestNote instance;
        
        /**
         * Private constructor for the singleton.
         *
         * @param value The value of the note (duration of the silence)
         */
        public RestNote(NoteValue value) {
            this.value = value;
        }
        /**
         * Returns the frequency associated with this note.
         * 
         * As this is a rest note, the frequency is always equal to 0 Hz.
         * 
         *
         * @return 0.0, as a rest note produces no sound.
         */
        @Override
        public double getFrequency() {
           return 0;
       }
        /**
         * Calculates the duration of the silence
         * based on the tempo provided.
         *
         * @param tempo The tempo of the composition.
         * @return The duration of the silence, calculated from the note value.
         */
       @Override
       public int getDuration(int tempo) {
           return value.duration(tempo);
       }
       

}

=======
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


>>>>>>> 6eb1d1541bcc26ff53ca328ed1c46583873b3c6c
