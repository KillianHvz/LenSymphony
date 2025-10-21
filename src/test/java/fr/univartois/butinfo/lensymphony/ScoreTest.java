package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Instrument;
import fr.univartois.butinfo.lensymphony.notes.Score;
import fr.univartois.butinfo.lensymphony.notes.Staff;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Iterator;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Score} class.
 *
 * @author Killian
 * @version 0.1.0
 */
@DisplayName("Tests for Score class")
public class ScoreTest {

    @Test
    @DisplayName("Should correctly store the tempo value")
    void testGetTempo() {
        Score score = new Score(120);
        assertEquals(120, score.getTempo(), "Tempo should be correctly stored and returned");
    }

    @Test
    @DisplayName("Should add staves correctly")
    void testAddStaff() {
        Score score = new Score(100);
        Staff staff1 = new Staff(Instrument.PIANO);
        Staff staff2 = new Staff(Instrument.PIANO);

        score.addStaff(staff1);
        score.addStaff(staff2);

        assertEquals(2, score.getNumberOfStaves(), "Two staves should have been added");
    }

    @Test
    @DisplayName("Should be iterable over staves")
    void testIteratorOverStaves() {
        Score score = new Score(90);
        Staff staff1 = new Staff(Instrument.PIANO);
        Staff staff2 = new Staff(Instrument.PIANO);

        score.addStaff(staff1);
        score.addStaff(staff2);

        Iterator<Staff> iterator = score.iterator();

        assertTrue(iterator.hasNext(), "Iterator should have at least one element");
        assertEquals(staff1, iterator.next(), "First staff should be returned first");
        assertEquals(staff2, iterator.next(), "Second staff should be returned second");
        assertFalse(iterator.hasNext(), "Iterator should be empty after all elements are read");
    }

    @Test
    @DisplayName("Should return a meaningful toString() value")
    void testToString() {
        Score score = new Score(110);
        Staff staff = new Staff(Instrument.PIANO);
        score.addStaff(staff);

        String text = score.toString();
        assertTrue(text.contains("Score"), "toString should contain the word 'Score'");
        assertTrue(text.contains("110"), "toString should include the tempo");
        assertTrue(text.contains("1"), "toString should include the number of staves");
    }
}
