package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.SnareDrumSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link SnareDrumSynthesizer} class.
 *
 * These tests verify that the snare drum synthesizer generates
 * a percussive noise-based sound with correct sample count,
 * amplitude, and volume response.
 */
class SnareDrumSynthesizerTest {

    private SnareDrumSynthesizer synth;

    @BeforeEach
    void setUp() {
        synth = SnareDrumSynthesizer.getInstance();
    }

    /**
     * Simple stub implementation of {@link Note} for testing purposes.
     * It only provides duration and frequency.
     */
    private static class TestNote implements Note {
        private final int duration;

        public TestNote(int duration) {
            this.duration = duration;
        }

        @Override
        public double getFrequency() {
            return 440.0; // irrelevant for snare, but required
        }

        @Override
        public int getDuration(int tempo) {
            return duration;
        }

        @Override
        public String toString() {
            return "TestNote(" + duration + "ms)";
        }
    }

    @Test
    void testSingletonInstanceIsAlwaysSame() {
        SnareDrumSynthesizer instance1 = SnareDrumSynthesizer.getInstance();
        SnareDrumSynthesizer instance2 = SnareDrumSynthesizer.getInstance();

        assertSame(instance1, instance2,
                "getInstance() should always return the same singleton instance.");
    }

    @Test
    void testSynthesizeGeneratesExpectedSampleCount() {
        Note note = new TestNote(400); // 400 ms
        double[] samples = synth.synthesize(note, 120, 0.8);

        int expected = (int) ((400 / 1000.0) * NoteSynthesizer.SAMPLE_RATE);
        assertEquals(expected, samples.length,
                "Generated sample count should match expected duration.");
    }

    @Test
    void testSamplesStayWithinValidAmplitudeRange() {
        Note note = new TestNote(300);
        double[] samples = synth.synthesize(note, 120, 1.0);

        for (double s : samples) {
            assertTrue(s >= -1.0 && s <= 1.0,
                    "Each sample should stay within normalized amplitude range [-1, 1].");
        }
    }

    @Test
    void testHigherVolumeProducesHigherAverageAmplitude() {
        Note note = new TestNote(300);
        double[] lowVol = synth.synthesize(note, 120, 0.2);
        double[] highVol = synth.synthesize(note, 120, 1.0);

        double avgLow = averageAbs(lowVol);
        double avgHigh = averageAbs(highVol);

        assertTrue(avgHigh > avgLow,
                "Higher volume should produce higher average amplitude.");
    }

    @Test
    void testVeryShortNoteStillProducesSamples() {
        Note note = new TestNote(50); // 50 ms note
        double[] samples = synth.synthesize(note, 120, 0.5);

        assertNotNull(samples, "Synthesized samples should not be null.");
        assertTrue(samples.length > 0,
                "Even a very short note should produce at least one sample.");
    }

    /**
     * Helper method to compute the mean absolute amplitude of a waveform.
     */
    private double averageAbs(double[] array) {
        double sum = 0;
        for (double v : array) {
            sum += Math.abs(v);
        }
        return sum / array.length;
    }
}
