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

