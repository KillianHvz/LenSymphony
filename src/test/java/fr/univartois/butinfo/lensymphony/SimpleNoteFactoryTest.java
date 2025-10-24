package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link SimpleNoteFactory} class.
 *
 * @author Killian
 * @version 0.2.0
 */
@DisplayName("Tests for SimpleNoteFactory")
class SimpleNoteFactoryTest {

    private SimpleNoteFactory factory;

    @BeforeEach
    void setUp() {
        factory = SimpleNoteFactory.getInstance();
    }

    @Test
    @DisplayName("getInstance should always return the same instance (Singleton)")
    void testSingletonInstance() {
        SimpleNoteFactory instance1 = SimpleNoteFactory.getInstance();
        SimpleNoteFactory instance2 = SimpleNoteFactory.getInstance();

        assertSame(instance1, instance2, "SimpleNoteFactory should follow the Singleton pattern");
    }

    @Test
    @DisplayName("createNote should create a valid MusicalNote")
    void testCreateMusicalNote() {
        NotePitch pitch = NotePitch.of(PitchClass.C, 4);
        NoteValue value = NoteValue.QUARTER;

        Note note = factory.createNote(pitch, value);

        assertNotNull(note, "createNote should not return null");
        assertInstanceOf(MusicalNote.class, note, "createNote should return a MusicalNote instance");
        assertEquals(pitch.frequency(), note.getFrequency(), 0.001, "Frequency should match pitch");
        assertEquals(value.duration(120), note.getDuration(120), "Duration should match value");
    }

    @Test
    @DisplayName("createRest should create a valid RestNote")
    void testCreateRestNote() {
        NoteValue value = NoteValue.EIGHTH;

        Note note = factory.createRest(value);

        assertNotNull(note, "createRest should not return null");
        assertInstanceOf(RestNote.class, note, "createRest should return a RestNote instance");
        assertEquals(0.0, note.getFrequency(), 0.0001, "RestNote should have a frequency of 0");
        assertEquals(value.duration(120), note.getDuration(120), "RestNote should have correct duration");
    }

    @Test
    @DisplayName("Should create a DottedNote that lasts 1.5 times longer")
    void testCreateDottedNote() {
        NotePitch pitch = NotePitch.of(PitchClass.C, 4);
        NoteValue value = NoteValue.QUARTER;

        Note baseNote = factory.createNote(pitch, value);
        Note dottedNote = factory.createDottedNote(baseNote);

        assertTrue(dottedNote instanceof DottedNote, "createDottedNote should return a DottedNote");

        int baseDuration = baseNote.getDuration(120);
        int dottedDuration = dottedNote.getDuration(120);

        assertEquals(baseDuration * 1.5, dottedDuration, 1.0,
                "A dotted note should last 1.5 times longer than the base note");
    }

    @Test
    @DisplayName("createFermataOn should create a Fermata note")
    void testCreateFermataOnReturnsFermata() {
        NotePitch pitch = NotePitch.of(PitchClass.D, 5);
        NoteValue value = NoteValue.WHOLE;
        Note note = new MusicalNote(pitch, value);

        Note fermataNote = factory.createFermataOn(note);

        assertNotNull(fermataNote, "createFermataOn should not return null");
        assertInstanceOf(Fermata.class, fermataNote, "createFermataOn should return a Fermata instance");
    }

    @Test
    @DisplayName("createTiedNotes should create a TiedNote instance")
    void testCreateTiedNotesReturnsTiedNote() {
        Note n1 = new MusicalNote(NotePitch.of(PitchClass.F, 4), NoteValue.QUARTER);
        Note n2 = new MusicalNote(NotePitch.of(PitchClass.F, 4), NoteValue.QUARTER);

        Note tied = factory.createTiedNotes(List.of(n1, n2));

        assertNotNull(tied, "createTiedNotes should not return null");
        assertInstanceOf(TiedNote.class, tied, "createTiedNotes should return a TiedNote instance");
    }
}
