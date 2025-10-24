package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.TriangleWaveSynthesizer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link TriangleWaveSynthesizer}.
 * Tests ensure correct synthesis behavior without musical dependencies.
 */
class TriangleWaveSynthesizerTest {

    /**
     * Minimal fake implementation of a Note for testing purposes.
     */
    private static class FakeNote implements Note {
        private final double frequency;
        private final int duration;

        FakeNote(double frequency, int duration) {
            this.frequency = frequency;
            this.duration = duration;
        }

        @Override
        public double getFrequency() {
            return frequency;
        }

        @Override
        public int getDuration(int tempo) {
            return duration;
        }
    }

    @Test
    void testSynthesizesNonEmptySignalForNote() {
        TriangleWaveSynthesizer synth = TriangleWaveSynthesizer.getInstance();
        Note note = new FakeNote(440.0, 500);

        double[] signal = synth.synthesize(note, 120, 0.8);

        assertNotNull(signal, "Signal should not be null.");
        assertTrue(signal.length > 0, "Signal should contain samples.");
        assertTrue(signal[0] <= 0.8 && signal[0] >= -0.8, "Amplitude should respect volume limit.");
    }

    @Test
    void testSynthesizesSilenceForRestNote() {
        TriangleWaveSynthesizer synth = TriangleWaveSynthesizer.getInstance();
        Note rest = new FakeNote(0.0, 500);

        double[] signal = synth.synthesize(rest, 120, 0.8);

        assertNotNull(signal, "Signal should not be null.");
        assertTrue(signal.length > 0, "Signal array should exist.");
        for (double sample : signal) {
            assertEquals(0.0, sample, 1e-9, "All samples should be zero for silence.");
        }
    }

    @Test
    void testSingletonInstance() {
        TriangleWaveSynthesizer s1 = TriangleWaveSynthesizer.getInstance();
        TriangleWaveSynthesizer s2 = TriangleWaveSynthesizer.getInstance();
        assertSame(s1, s2, "TriangleWaveSynthesizer should follow Singleton pattern.");
    }
}
