package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.MusicalNote;
import fr.univartois.butinfo.lensymphony.notes.NotePitch;
import fr.univartois.butinfo.lensymphony.notes.NoteValue;
import fr.univartois.butinfo.lensymphony.notes.PitchClass;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link MusicalNote} class.
 *
 * @author Killian Havez
 * @version 0.1.0
 */
class MusicalNoteTest {

    @Test
    @DisplayName("Test getter methods")
    void testGetters() {
        NotePitch pitch = NotePitch.of(PitchClass.A, 4); // A4 = 440 Hz
        NoteValue value = NoteValue.QUARTER;

        MusicalNote note = new MusicalNote(pitch, value);

        assertEquals(pitch, note.getPitch(), "Pitch getter should return the correct value");
        assertEquals(value, note.getValue(), "Value getter should return the correct value");
    }

    @Test
    @DisplayName("Test frequency value")
    void testGetFrequency() {
        NotePitch pitch = NotePitch.of(PitchClass.A, 4); // A4 = 440 Hz
        NoteValue value = NoteValue.HALF;

        MusicalNote note = new MusicalNote(pitch, value);

        assertEquals(440.0, note.getFrequency(), 0.001, "Frequency should match A4 (440 Hz)");
    }

    @Test
    @DisplayName("Test duration calculation for tempo")
    void testGetDuration() {
        NotePitch pitch = NotePitch.of(PitchClass.C, 4);
        NoteValue value = NoteValue.QUARTER;
        MusicalNote note = new MusicalNote(pitch, value);

        int tempo = 120; // BPM
        int duration = note.getDuration(tempo);

        assertTrue(duration > 0, "Duration should be positive");
        assertEquals(value.duration(tempo), duration, "Duration should match NoteValue.duration()");
    }

    @Test
    @DisplayName("Test toString output")
    void testToString() {
        NotePitch pitch = NotePitch.of(PitchClass.C, 4);
        NoteValue value = NoteValue.WHOLE;

        MusicalNote note = new MusicalNote(pitch, value);

        String result = note.toString();

        assertTrue(result.contains("C"), "toString() should contain pitch name");
        assertTrue(result.contains("WHOLE"), "toString() should contain value name");
    }
}
