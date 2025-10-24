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
 * Unit tests for the {@link Staff} class.
 *
 * @author enzo.lebas
 */
public class StaffTest {

    private Staff staff;

    @BeforeEach
    void setUp() {
        // Initialize a staff with the PIANO instrument
        staff = new Staff(Instrument.PIANO);

        // Add a few notes (here, rests for simplicity)
        // NoteValue should be an enum or a class with the method duration(tempo)
        staff.addNote(new RestNote(NoteValue.QUARTER));
        staff.addNote(new RestNote(NoteValue.HALF));
        staff.addNote(new RestNote(NoteValue.WHOLE));
    }

    @Test
    @DisplayName("The iterator should iterate over all notes in order")
    void testIteratorIteratesOverAllNotes() {
        Iterator<Note> it = staff.iterator();

        assertTrue(it.hasNext(), "The iterator should have a first note.");
        Note first = it.next();
        assertEquals(0, first.getFrequency(), "The first note is a rest.");

        assertTrue(it.hasNext(), "The iterator should have a second note.");
        Note second = it.next();
        assertNotNull(second, "The second note should not be null.");

        assertTrue(it.hasNext(), "The iterator should have a third note.");
        Note third = it.next();
        assertNotNull(third, "The third note should not be null.");

        assertFalse(it.hasNext(), "The iterator should have no more notes after the last one.");
    }

    @Test
    @DisplayName("Calling next() after the end should throw a NoSuchElementException")
    void testIteratorThrowsExceptionWhenEmpty() {
        Iterator<Note> it = staff.iterator();

        // Advance to the end
        while (it.hasNext()) {
            it.next();
        }

        assertThrows(NoSuchElementException.class, it::next,
                "Calling next() after the last note should throw an exception.");
    }

    @Test
    @DisplayName("The staff instrument should be correctly associated")
    void testInstrumentAssociation() {
        assertEquals(Instrument.PIANO, staff.getInstrument(),
                "The staff instrument should be the one passed to the constructor.");
    }
}
