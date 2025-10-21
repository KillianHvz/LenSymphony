/**
 * Ce fichier fait partie du projet lensymphony-sae.
 *
 * (c) 2025 enzo.lebas
 * Tous droits réservés.
 */

package fr.univartois.butinfo.lensymphony.notes;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Le type Staff
 *
 * @author enzo.lebas
 *
 * @version 0.1.0
 */
public class Staff implements Iterable<Note>{
    /**
     * The instrument associated with this staff.
     */
    private final Instrument instrument;
    /**
     * The list of notes contained in this staff.
     */
    private final List<Note> notes;
    /**
     * Creates a new staff for the given instrument.
     *
     * @param instrument The instrument that plays this staff.
     */
    public Staff(Instrument instrument){
        this.instrument = instrument;
        this.notes = new ArrayList<>();
    }
    /**
     * Adds a note to the stave.
     *
     * @param note The note to be added.
     */
    private void addNote(Note note) {
        notes.add(note);
    }
    /**
     * Retourne l’instrument associé à cette portée.
     *
     * @return L’instrument utilisé pour jouer la portée.
     */
    private Instrument getInstrument() {
        return this.instrument;
    }
    /**
     * Returns an iterator that allows you to browse the notes
     * contained in this staff.
     *
     * @return A new iterator on the list of notes.
     */
    @Override
    public Iterator<Note> iterator() {
        return new StaffIterator();
    }

    /**
     * Internal class implementing the scope iterator.
     */
    private class StaffIterator implements Iterator<Note> {

        private int currentIndex = 0;

        @Override
        public boolean hasNext() {
            return currentIndex < notes.size();
        }

        @Override
        public Note next() {
            if (!hasNext()) {
                throw new NoSuchElementException("Aucune note suivante dans la portée.");
            }
            return notes.get(currentIndex++);
        }
    }
}

