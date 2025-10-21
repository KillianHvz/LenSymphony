package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DottedNoteTest {

    @Test
    void testDottedNoteDuration() {
        NotePitch pitch = NotePitch.of(PitchClass.C, 4);
        NoteValue value = NoteValue.QUARTER;
        Note baseNote = new MusicalNote(pitch, value);

        Note dotted = new DottedNote(baseNote);

        int tempo = 120;
        int expected = (int)(baseNote.getDuration(tempo) * 1.5);

        assertEquals(expected, dotted.getDuration(tempo),
                "DottedNote should last 1.5 times longer");
    }

    @Test
    void testDottedNoteFrequency() {
        NotePitch pitch = NotePitch.of(PitchClass.A, 4);
        NoteValue value = NoteValue.HALF;
        Note baseNote = new MusicalNote(pitch, value);
        Note dotted = new DottedNote(baseNote);

        assertEquals(baseNote.getFrequency(), dotted.getFrequency(), 0.0001,
                "DottedNote should have the same frequency as the original note");
    }
}
