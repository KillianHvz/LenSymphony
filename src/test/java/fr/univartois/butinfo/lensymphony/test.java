package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.PureNoteSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link PureNoteSynthesizer} class.
 *
 * @author Léo
 * @version 0.1.0
 */
@DisplayName("Tests for PureNoteSynthesizer")
class PureNoteSynthesizerTest {

    private PureNoteSynthesizer synthesizer;
    private static final int SAMPLE_RATE = 44100;
    private static final double DELTA = 1e-6;

    @BeforeEach
    void setUp() {
        synthesizer = PureNoteSynthesizer.getInstance();
    }

    @Test
    @DisplayName("getInstance should always return the same instance (Singleton)")
    void testSingletonInstance() {
        PureNoteSynthesizer instance1 = PureNoteSynthesizer.getInstance();
        PureNoteSynthesizer instance2 = PureNoteSynthesizer.getInstance();

        assertSame(instance1, instance2, "getInstance() should return the same instance");
    }

    @Test
    @DisplayName("synthesize should generate silence (frequency = 0)")
    void testSynthesizeSilence() {
        Note silenceNote = createNote(0.0, 1.0);

        double[] samples = synthesizer.synthesize(silenceNote, 120, 1.0);

        assertEquals(SAMPLE_RATE, samples.length, "Silence duration should be 1 second (44100 samples)");
        for (double s : samples) {
            assertEquals(0.0, s, DELTA, "All samples should be 0 for silence");
        }
    }

    @Test
    @DisplayName("synthesize should generate the correct number of samples")
    void testSynthesizeSampleCount() {
        Note note = createNote(440.0, 0.5); // 0.5 s duration

        double[] samples = synthesizer.synthesize(note, 120, 1.0);

        assertEquals((int)(SAMPLE_RATE * 0.5), samples.length, "Should generate correct number of samples");
    }

    @Test
    @DisplayName("synthesize should generate a sine wave of correct frequency")
    void testSynthesizeSineWave() {
        double frequency = 440.0;
        Note note = createNote(frequency, 0.01); // short note (0.01 s)

        double[] samples = synthesizer.synthesize(note, 120, 1.0);

        for (int i = 0; i < Math.min(samples.length, 100); i++) {
            double t = i / (double) SAMPLE_RATE;
            double expected = Math.sin(2 * Math.PI * frequency * t);
            assertEquals(expected, samples[i], 0.001,
                    "Sample " + i + " should match sin(2πft)");
        }
    }

    @Test
    @DisplayName("synthesize should apply volume correctly")
    void testVolumeApplication() {
        double frequency = 440.0;
        double volume = 0.5;
        Note note = createNote(frequency, 0.01);

        double[] samples = synthesizer.synthesize(note, 120, volume);

        for (int i = 0; i < Math.min(samples.length, 100); i++) {
            double t = i / (double) SAMPLE_RATE;
            double expected = volume * Math.sin(2 * Math.PI * frequency * t);
            assertEquals(expected, samples[i], 0.001, "Volume should be applied properly");
        }
    }

    @Test
    @DisplayName("synthesize should produce values within [-volume, +volume]")
    void testAmplitudeRange() {
        double volume = 0.7;
        Note note = createNote(440.0, 0.1);

        double[] samples = synthesizer.synthesize(note, 120, volume);

        for (double sample : samples) {
            assertTrue(sample >= -volume && sample <= volume,
                    "Samples should be within -" + volume + " and +" + volume);
        }
    }

    /**
     * Helper method to create a simple note for testing.
     * @param frequency Frequency of the note (Hz)
     * @param duration Duration in seconds
     * @return A Note instance with those properties
     */
    private Note createNote(double frequency, double duration) {
        return new Note() {
            @Override
            public double getFrequency() {
                return frequency;
            }

            @Override
            public int getDuration(int tempo) {
                return (int) (duration * 1000); // Convert seconds to milliseconds
            }
        };
    }
}
