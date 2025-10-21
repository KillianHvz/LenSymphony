package fr.univartois.butinfo.lensymphony;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Iterator;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import fr.univartois.butinfo.lensymphony.notes.Instrument;
import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.notes.NoteValue;
import fr.univartois.butinfo.lensymphony.notes.RestNote;
import fr.univartois.butinfo.lensymphony.notes.Staff;

/**
 * Tests unitaires de la classe {@link Staff}.
 *
 * @author enzo.lebas
 */
public class StaffTest {

    private Staff staff;

    @BeforeEach
    void setUp() {
        // On initialise une portée avec l'instrument PIANO
        staff = new Staff(Instrument.PIANO);

        // Ajout de quelques notes (ici, des silences pour simplifier)
        // NoteValue doit être un enum ou une classe avec la méthode duration(tempo)
        staff.addNote(new RestNote(NoteValue.QUARTER));
        staff.addNote(new RestNote(NoteValue.HALF));
        staff.addNote(new RestNote(NoteValue.WHOLE));
    }

    @Test
    @DisplayName("L’itérateur doit parcourir toutes les notes dans l’ordre")
    void testIteratorIteratesOverAllNotes() {
        Iterator<Note> it = staff.iterator();

        assertTrue(it.hasNext(), "L’itérateur devrait avoir une première note.");
        Note first = it.next();
        assertEquals(0, first.getFrequency(), "La première note est un silence.");

        assertTrue(it.hasNext(), "L’itérateur devrait avoir une deuxième note.");
        Note second = it.next();
        assertNotNull(second, "La deuxième note ne doit pas être nulle.");

        assertTrue(it.hasNext(), "L’itérateur devrait avoir une troisième note.");
        Note third = it.next();
        assertNotNull(third, "La troisième note ne doit pas être nulle.");

        assertFalse(it.hasNext(), "L’itérateur ne devrait plus avoir de note après la dernière.");
    }

    @Test
    @DisplayName("next() après la fin doit lever une NoSuchElementException")
    void testIteratorThrowsExceptionWhenEmpty() {
        Iterator<Note> it = staff.iterator();

        // On avance jusqu'à la fin
        while (it.hasNext()) {
            it.next();
        }

        assertThrows(NoSuchElementException.class, it::next,
                "L’appel à next() après la dernière note doit lever une exception.");
    }

    @Test
    @DisplayName("L’instrument de la portée doit être correctement associé")
    void testInstrumentAssociation() {
        assertEquals(Instrument.PIANO, staff.getInstrument(),
                "L’instrument de la portée doit être celui passé au constructeur.");
    }
}
