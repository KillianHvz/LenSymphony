package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.TriangleSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour TriangleSynthesizer.
 */
public class TriangleSynthesizerTest {

    private TriangleSynthesizer synthesizer;
    private Note a4Note;
    private Note restNote;

    /**
     * Implémentation minimale de Note pour les tests.
     */
    private static class SimpleNote implements Note {
        private final double frequency;
        private final int durationMs; // durée en millisecondes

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

        assertNotNull(samples, "Le tableau renvoyé ne doit pas être null.");
        assertTrue(samples.length > 0, "Le tableau doit contenir des échantillons.");
    }

    @Test
    void testSignalLengthMatchesDuration() {
        int tempo = 120;
        int expectedLength = (int) (a4Note.getDuration(tempo) / 1000.0 * NoteSynthesizer.SAMPLE_RATE);

        double[] samples = synthesizer.synthesize(a4Note, tempo, 0.8);

        assertEquals(expectedLength, samples.length, 5,
                "La longueur (en échantillons) doit correspondre à la durée de la note.");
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
        assertTrue(hasNonZero, "Le signal doit contenir des valeurs non nulles.");
    }

    @Test
    void testSynthesizeRestNoteProducesZeroSignal() {
        double[] samples = synthesizer.synthesize(restNote, 120, 0.8);

        assertNotNull(samples, "Le tableau ne doit pas être null même pour un silence.");
        assertTrue(samples.length > 0, "Le signal de silence doit avoir une longueur correspondant à la durée.");
        for (double sample : samples) {
            assertEquals(0.0, sample, 1e-12, "Les échantillons d'un silence doivent être nuls.");
        }
    }
}
