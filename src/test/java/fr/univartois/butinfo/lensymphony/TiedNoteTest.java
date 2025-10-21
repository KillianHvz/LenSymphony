package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.notes.TiedNote;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TiedNoteTest {

    // Simple implementation of Note for testing
    static class SimpleNote implements Note {
        private final double frequency;
        private final int duration;

        SimpleNote(double frequency, int duration) {
            this.frequency = frequency;
            this.duration = duration;
        }

        @Override
        public double getFrequency() {
            return frequency;
        }

        @Override
        public int getDuration(int tempo) {
            return duration; // Ignore tempo to simplify the test
        }
    }

    private Note noteA;
    private Note noteB;
    private Note noteC;

    @BeforeEach
    void setUp() {
        noteA = new SimpleNote(440.0, 500);
        noteB = new SimpleNote(440.0, 250);
        noteC = new SimpleNote(440.0, 750);
    }

    @Test
    void testTiedNoteCreationAndFrequency() {
        List<Note> notes = new ArrayList<>();
        notes.add(noteA);
        notes.add(noteB);
        notes.add(noteC);

        TiedNote tiedNote = new TiedNote(notes);

        // Check that the frequency is the same as the notes
        assertEquals(440.0, tiedNote.getFrequency(), 0.0001);
    }

    @Test
    void testTiedNoteTotalDuration() {
        List<Note> notes = List.of(noteA, noteB, noteC);
        TiedNote tiedNote = new TiedNote(notes);

        // Total duration = 500 + 250 + 750 = 1500
        assertEquals(1500, tiedNote.getDuration(120));
    }

    @Test
    void testTiedNoteWithDifferentFrequenciesThrowsException() {
        Note differentNote = new SimpleNote(880.0, 500);
        List<Note> notes = List.of(noteA, differentNote);

        assertThrows(IllegalArgumentException.class, () -> new TiedNote(notes));
    }

    @Test
    void testTiedNoteWithEmptyListThrowsException() {
        List<Note> emptyList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> new TiedNote(emptyList));
    }

    @Test
    void testTiedNoteWithNullListThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new TiedNote(null));
    }
}
