package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.TriangleSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.VibratoSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link VibratoSynthesizer}.
 */
public class VibratoTest {

    private NoteSynthesizer baseSynth;
    private VibratoSynthesizer vibratoSynth;
    private Note testNote;

    /**
     * Minimal mock implementation of Note for testing.
     */
    private static class SimpleNote implements Note {
        private final double frequency;
        private final int durationMs;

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
        // Use a simple synthesizer as base (Triangle for example)
        baseSynth = TriangleSynthesizer.getInstance();
        vibratoSynth = new VibratoSynthesizer(0.01, 5.0, baseSynth);
        testNote = new SimpleNote(440.0, 500);
    }

    @Test
    @DisplayName("Constructor should throw exception for invalid parameters")
    void testInvalidConstructorArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> new VibratoSynthesizer(-0.1, 5.0, baseSynth),
                "Negative depth should throw an exception.");

        assertThrows(IllegalArgumentException.class,
                () -> new VibratoSynthesizer(0.1, 0.0, baseSynth),
                "Zero speed should throw an exception.");

        assertThrows(IllegalArgumentException.class,
                () -> new VibratoSynthesizer(0.1, 5.0, null),
                "Null base synthesizer should throw an exception.");
    }

    @Test
    @DisplayName("Synthesize should return a non-null and non-empty signal")
    void testSynthesizeReturnsNonEmptySignal() {
        double[] samples = vibratoSynth.synthesize(testNote, 120, 0.8);

        assertNotNull(samples, "Returned array must not be null.");
        assertTrue(samples.length > 0, "Returned array must contain samples.");
    }

    @Test
    @DisplayName("Vibrato samples should differ from the base synthesizer samples")
    void testVibratoEffectActuallyModifiesSignal() {
        double[] baseSamples = baseSynth.synthesize(testNote, 120, 0.8);
        double[] vibratoSamples = vibratoSynth.synthesize(testNote, 120, 0.8);

        assertEquals(baseSamples.length, vibratoSamples.length,
                "Vibrato and base signals must have the same length.");

        // Check that at least one sample differs
        boolean differs = false;
        for (int i = 0; i < baseSamples.length; i++) {
            if (Math.abs(baseSamples[i] - vibratoSamples[i]) > 1e-9) {
                differs = true;
                break;
            }
        }
        assertTrue(differs, "Vibrato signal should differ from the base synthesizer output.");
    }

    @Test
    @DisplayName("Synthesize rest note should return mostly zero signal (no vibrato effect on silence)")
    void testRestNoteProducesZeroSignal() {
        Note restNote = new SimpleNote(0.0, 500);

        double[] samples = vibratoSynth.synthesize(restNote, 120, 0.8);

        assertNotNull(samples, "Returned array must not be null.");
        assertTrue(samples.length > 0, "Even a rest note should produce a sample array.");

        // A rest note should remain (almost) zero — vibrato should not add audible variation
        for (double s : samples) {
            assertEquals(0.0, s, 1e-6, "Rest note samples should remain zero.");
        }
    }
}
