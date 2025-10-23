package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.CymbaleSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link CymbaleSynthesizer} class.
 *
 * These tests verify that the cymbal synthesizer generates
 * audio samples correctly according to duration, volume,
 * and expected signal amplitude.
 */
class CymbaleSynthesizerTest {

    private CymbaleSynthesizer synth;

    @BeforeEach
    void setUp() {
        synth = new CymbaleSynthesizer();
    }

    /**
     * A simple stub for {@link Note} used in tests.
     * It always returns the same duration and frequency.
     */
    private static class TestNote implements Note {
        private final int duration;

        public TestNote(int duration) {
            this.duration = duration;
        }

        @Override
        public double getFrequency() {
            return 440.0; // standard A note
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
    void testSynthesizeProducesExpectedSampleCount() {
        Note note = new TestNote(500); // 500 ms note
        double[] samples = synth.synthesize(note, 120, 0.8);

        int expected = (int) ((500 / 1000.0) * NoteSynthesizer.SAMPLE_RATE);
        assertEquals(expected, samples.length,
                "The generated sample count should match the expected duration.");
    }

    @Test
    void testSamplesStayWithinNormalizedAmplitudeRange() {
        Note note = new TestNote(300);
        double[] samples = synth.synthesize(note, 100, 1.0);

        for (double s : samples) {
            assertTrue(s >= -1.0 && s <= 1.0,
                    "Each sample should stay within the normalized amplitude range [-1, 1].");
        }
    }

    @Test
    void testHigherVolumeIncreasesAverageAmplitude() {
        Note note = new TestNote(300);
        double[] lowVolume = synth.synthesize(note, 120, 0.2);
        double[] highVolume = synth.synthesize(note, 120, 1.0);

        double avgLow = averageAbs(lowVolume);
        double avgHigh = averageAbs(highVolume);

        assertTrue(avgHigh > avgLow,
                "Higher volume should produce greater average amplitude.");
    }

    @Test
    void testVeryShortNoteStillProducesSamples() {
        Note note = new TestNote(50); // 50 ms note
        double[] samples = synth.synthesize(note, 120, 0.5);

        assertNotNull(samples, "The output array should not be null.");
        assertTrue(samples.length > 0,
                "Even a very short note should produce at least one sample.");
    }

    /**
     * Helper to compute the mean absolute value of an array.
     */
    private double averageAbs(double[] array) {
        double sum = 0;
        for (double v : array) {
            sum += Math.abs(v);
        }
        return sum / array.length;
    }
}
