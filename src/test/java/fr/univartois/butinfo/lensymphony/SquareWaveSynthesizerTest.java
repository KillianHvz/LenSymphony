package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.SquareWaveSynthesizer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SquareWaveSynthesizer}.
 * Teste uniquement le comportement général, sans dépendre des hauteurs musicales.
 */
class SquareWaveSynthesizerTest {

    /**
     * Implémentation minimale de Note pour les tests.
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
        // Arrange
        SquareWaveSynthesizer synth = SquareWaveSynthesizer.getInstance();
        Note note = new FakeNote(440.0, 500); // Fréquence 440 Hz, durée 500 ms

        // Act
        double[] signal = synth.synthesize(note, 120, 0.8);

        // Assert
        assertNotNull(signal, "The generated signal should not be null.");
        assertTrue(signal.length > 0, "The signal should contain samples.");
        assertTrue(signal[0] <= 0.8 && signal[0] >= -0.8, "Amplitude should respect the volume limit.");
    }

    @Test
    void testSynthesizesSilenceForRestNote() {
        // Arrange
        SquareWaveSynthesizer synth = SquareWaveSynthesizer.getInstance();
        Note rest = new FakeNote(0.0, 500); // 0 Hz → silence

        // Act
        double[] signal = synth.synthesize(rest, 120, 0.8);

        // Assert
        assertNotNull(signal, "Signal for rest note should not be null.");
        assertTrue(signal.length > 0, "Signal array should be allocated.");
        for (double sample : signal) {
            assertEquals(0.0, sample, 1e-9, "All samples should be zero for silence.");
        }
    }

    @Test
    void testSingletonInstance() {
        SquareWaveSynthesizer s1 = SquareWaveSynthesizer.getInstance();
        SquareWaveSynthesizer s2 = SquareWaveSynthesizer.getInstance();
        assertSame(s1, s2, "The synthesizer should follow the Singleton pattern.");
    }
}
