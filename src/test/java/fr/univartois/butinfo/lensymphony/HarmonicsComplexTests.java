package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.HarmonicsComplex;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Basic tests for the {@link HarmonicsComplex} class.
 * @author Lebas Enzo
 */
class HarmonicsComplexTest {

    /**
     * Minimal implementation of a basic synthesiser that generates a simple sine wave.
     */
    private static class SimpleBaseSynthesizer implements NoteSynthesizer {
        @Override
        public double[] synthesize(Note note, int tempo, double volume) {
            double frequency = note.getFrequency();
            double duration = 0.1; // 100 ms
            int length = (int) (duration * SAMPLE_RATE);
            double[] signal = new double[length];

            for (int i = 0; i < length; i++) {
                double time = i / (double) SAMPLE_RATE;
                signal[i] = volume * Math.sin(2 * Math.PI * frequency * time);
            }
            return signal;
        }
    }

    /**
     * Minimal implementation of a note for testing purposes.
     */
    private static class SimpleNote implements Note {
        private final double frequency;

        public SimpleNote(double frequency) {
            this.frequency = frequency;
        }

        @Override
        public double getFrequency() {
            return frequency;
        }

        // Minimal implementations to satisfy the Note interface        @Override
        public int getDuration(int tempo) {
            return 100; // for example 0.1 seconds
        }


        @Override
        public String toString() {
            return "SimpleNote(" + frequency + " Hz)";
        }
    }

    @Test
    void testSynthesizeWithSingleHarmonic_ReturnsBaseSignal() {
        Note note = new SimpleNote(440.0);
        NoteSynthesizer base = new SimpleBaseSynthesizer();
        HarmonicsComplex synth = new HarmonicsComplex(base, 1);

        double[] result = synth.synthesize(note, 120, 1.0);

        assertNotNull(result);
        assertEquals(4410, result.length, "Expected duration of approximately 100ms");
    }

    @Test
    void testSynthesizeWithMultipleHarmonics() {
        Note note = new SimpleNote(440.0);
        NoteSynthesizer base = new SimpleBaseSynthesizer();
        HarmonicsComplex synth = new HarmonicsComplex(base, 5);

        double[] result = synth.synthesize(note, 120, 1.0);

        assertNotNull(result);
        assertEquals(4410, result.length);
        assertTrue(result[100] != 0.0, "The signal must contain a non-zero value.");
    }

    @Test
    void testSynthesizeWithRestNote() {
        Note note = new SimpleNote(0.0); // rest
        NoteSynthesizer base = new SimpleBaseSynthesizer();
        HarmonicsComplex synth = new HarmonicsComplex(base, 3);

        double[] result = synth.synthesize(note, 120, 1.0);

        assertNotNull(result);
        assertEquals(4410, result.length);
    }
}
