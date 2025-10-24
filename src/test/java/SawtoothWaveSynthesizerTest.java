package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.SawtoothWaveSynthesizer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SawtoothWaveSynthesizer}.
 * Tests ensure correct synthesis and singleton behavior.
 */
class SawtoothWaveSynthesizerTest {

    /**
     * Minimal fake Note implementation for isolated testing.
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
        SawtoothWaveSynthesizer synth = SawtoothWaveSynthesizer.getInstance();
        Note note = new FakeNote(440.0, 500);

        double[] signal = synth.synthesize(note, 120, 0.8);

        assertNotNull(signal, "Signal should not be null.");
        assertTrue(signal.length > 0, "Signal should contain samples.");
        assertTrue(signal[0] <= 0.8 && signal[0] >= -0.8, "Amplitude should respect volume limit.");
    }

    @Test
    void testSynthesizesSilenceForRestNote() {
        SawtoothWaveSynthesizer synth = SawtoothWaveSynthesizer.getInstance();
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
        SawtoothWaveSynthesizer s1 = SawtoothWaveSynthesizer.getInstance();
        SawtoothWaveSynthesizer s2 = SawtoothWaveSynthesizer.getInstance();
        assertSame(s1, s2, "SawtoothWaveSynthesizer should follow Singleton pattern.");
    }
}
