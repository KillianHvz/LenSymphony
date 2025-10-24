package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.TriangleSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link TriangleSynthesizer}.
 */
public class TriangleSynthesizerTest {

    private TriangleSynthesizer synthesizer;
    private Note a4Note;
    private Note restNote;

    /**
     * Minimal {@link Note} implementation used for testing.
     */
    private static class SimpleNote implements Note {
        private final double frequency;
        private final int durationMs; // duration in milliseconds

        SimpleNote(double frequency, int durationMs) {
            this.frequency = frequency;
            this.durationMs = durationMs;
        }

        @Override
        public double getFrequency() {
            return frequency;
        }

        @Override
        public int getDuration(int tempo) {
            return durationMs;
        }

        @Override
        public String toString() {
            return "SimpleNote(freq=" + frequency + "Hz, dur=" + durationMs + "ms)";
        }
    }

    @BeforeEach
    void setUp() {
        synthesizer = TriangleSynthesizer.getInstance();
        a4Note = new SimpleNote(440.0, 500);
        restNote = new SimpleNote(0.0, 500);
    }

    @Test
    void testSynthesizeProducesNonEmptySignal() {
        double[] samples = synthesizer.synthesize(a4Note, 120, 0.8);

        assertNotNull(samples, "The returned array must not be null.");
        assertTrue(samples.length > 0, "The array must contain samples.");
    }

    @Test
    void testSignalLengthMatchesDuration() {
        int tempo = 120;
        int expectedLength = (int) (a4Note.getDuration(tempo) / 1000.0 * NoteSynthesizer.SAMPLE_RATE);

        double[] samples = synthesizer.synthesize(a4Note, tempo, 0.8);

        assertEquals(expectedLength, samples.length, 5,
                "The length (in samples) should match the note’s duration.");
    }

    @Test
    void testSignalContainsNonZeroValues() {
        double[] samples = synthesizer.synthesize(a4Note, 120, 0.8);

        boolean hasNonZero = false;
        for (double s : samples) {
            if (Math.abs(s) > 1e-9) {
                hasNonZero = true;
                break;
            }
        }
        assertTrue(hasNonZero, "The signal should contain non-zero values.");
    }

    @Test
    void testSynthesizeRestNoteProducesZeroSignal() {
        double[] samples = synthesizer.synthesize(restNote, 120, 0.8);

        assertNotNull(samples, "The array must not be null even for a rest.");
        assertTrue(samples.length > 0, "The rest signal should have a length matching its duration.");
        for (double sample : samples) {
            assertEquals(0.0, sample, 1e-12, "All samples of a rest must be zero.");
        }
    }
}
