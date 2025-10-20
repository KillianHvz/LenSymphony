package fr.univartois.butinfo.lensymphony;

import org.junit.jupiter.api.Test;

import fr.univartois.butinfo.lensymphony.notes.NoteValue;
import fr.univartois.butinfo.lensymphony.notes.RestNote;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for {@link RestNote}.
 *
 * @author enzo.lebas
 * @version 0.1.0
 */
public class TestRestNote {

    /**
     * Vérifie que la fréquence d'une RestNote est toujours égale à 0.
     */
    @Test
    public void testGetFrequencyShouldReturnZero() {
        RestNote rest = new RestNote(NoteValue.QUARTER);
        assertEquals(0.0, rest.getFrequency(),
                "La fréquence d'une note de silence doit toujours être 0.0");
    }

    /**
     * Vérifie que la durée d'une RestNote est calculée correctement
     * en fonction du tempo et de la valeur de la note.
     */
    @Test
    public void testGetDurationReturnsExpectedValue() {
        int tempo = 120;
        NoteValue value = NoteValue.QUARTER;
        RestNote rest = new RestNote(value);

        int expectedDuration = value.duration(tempo);
        assertEquals(expectedDuration, rest.getDuration(tempo),
                "La durée retournée doit correspondre à celle calculée par NoteValue");
    }

    /**
     * Vérifie que la valeur de la note utilisée pour créer la RestNote
     * est bien celle stockée en interne.
     */
    @Test
    public void testRestNoteStoresCorrectValue() {
        RestNote rest = new RestNote(NoteValue.HALF);
        assertEquals(NoteValue.HALF.duration(100), rest.getDuration(100),
                "La RestNote doit conserver la bonne valeur de note");
    }
}

