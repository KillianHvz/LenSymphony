package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.VibratoSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the VibratoSynthesizer class.
 */
class VibratoTest {

    private NoteSynthesizer mockSynthesizer;
    private Note note;

    @BeforeEach
    void setUp() {
        // Simple mock synthesizer that returns predictable values
        mockSynthesizer = (n, tempo, volume) -> {
            double[] samples = new double[100];
            for (int i = 0; i < samples.length; i++) {
                samples[i] = i * 0.01; // predictable values for testing
            }
            return samples;
        };
    }

    // ---------------------------------------------------
    // CONSTRUCTOR TESTS
    // ---------------------------------------------------

    @Test
    void testConstructorValid() {
        VibratoSynthesizer synth = new VibratoSynthesizer(0.5, 5.0, mockSynthesizer);
        assertNotNull(synth);
    }

    @Test
    void testConstructorWithInvalidDepth() {
        assertThrows(IllegalArgumentException.class, () ->
                new VibratoSynthesizer(0, 5.0, mockSynthesizer));
    }

    @Test
    void testConstructorWithInvalidSpeed() {
        assertThrows(IllegalArgumentException.class, () ->
                new VibratoSynthesizer(0.5, -2.0, mockSynthesizer));
    }

    @Test
    void testConstructorWithNullSynthesizer() {
        assertThrows(IllegalArgumentException.class, () ->
                new VibratoSynthesizer(0.5, 5.0, null));
    }

    @Test
    void testSynthesizeReturnsArrayOfSameLength() {
        VibratoSynthesizer synth = new VibratoSynthesizer(0.5, 5.0, mockSynthesizer);
        double[] result = synth.synthesize(note, 120, 1.0);
        assertEquals(100, result.length);
    }

    @Test
    void testSynthesizeAppliesVibratoEffect() {
        VibratoSynthesizer synth = new VibratoSynthesizer(0.5, 5.0, mockSynthesizer);
        double[] original = mockSynthesizer.synthesize(note, 120, 1.0);
        double[] result = synth.synthesize(note, 120, 1.0);

        boolean differenceFound = false;
        for (int i = 0; i < original.length; i++) {
            if (original[i] != result[i]) {
                differenceFound = true;
                break;
            }
        }
        assertTrue(differenceFound, "The vibrato effect should modify at least one sample");
    }

    @Test
    void testSynthesizeValuesRemainReasonable() {
        VibratoSynthesizer synth = new VibratoSynthesizer(0.5, 5.0, mockSynthesizer);
        double[] result = synth.synthesize(note, 120, 1.0);

        for (double sample : result) {
            assertTrue(sample < 2 && sample > -1,
                    "Sample values should remain within a reasonable range");
        }
    }
}
