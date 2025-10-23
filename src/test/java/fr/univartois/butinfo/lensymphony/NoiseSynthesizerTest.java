package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.NoiseSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the NoiseSynthesizer class.
 */
class NoiseSynthesizerTest {

    private NoteSynthesizer mockSynthesizer;
    private Note note;

    @BeforeEach
    void setUp() {
        // Simple mock synthesizer with deterministic output
        mockSynthesizer = (n, tempo, volume) -> {
            double[] samples = new double[100];
            for (int i = 0; i < samples.length; i++) {
                samples[i] = i * 0.01;
            }
            return samples;
        };
    }
    
    @Test
    void testConstructorValid() {
        NoiseSynthesizer synth = new NoiseSynthesizer(0.5, mockSynthesizer);
        assertNotNull(synth);
    }

    @Test
    void testConstructorWithZeroIntensity() {
        assertThrows(IllegalArgumentException.class, () ->
                new NoiseSynthesizer(0, mockSynthesizer));
    }

    @Test
    void testConstructorWithNegativeIntensity() {
        assertThrows(IllegalArgumentException.class, () ->
                new NoiseSynthesizer(-1, mockSynthesizer));
    }

    @Test
    void testConstructorWithNullSynthesizer() {
        assertThrows(IllegalArgumentException.class, () ->
                new NoiseSynthesizer(0.5, null));
    }

    @Test
    void testSynthesizeReturnsArrayOfSameLength() {
        NoiseSynthesizer synth = new NoiseSynthesizer(0.5, mockSynthesizer);
        double[] result = synth.synthesize(note, 120, 1.0);
        assertEquals(100, result.length);
    }

    @Test
    void testSynthesizeAppliesNoiseEffect() {
        NoiseSynthesizer synth = new NoiseSynthesizer(0.5, mockSynthesizer);
        double[] original = mockSynthesizer.synthesize(note, 120, 1.0);
        double[] result = synth.synthesize(note, 120, 1.0);

        boolean differenceFound = false;
        for (int i = 0; i < original.length; i++) {
            if (original[i] != result[i]) {
                differenceFound = true;
                break;
            }
        }
        assertTrue(differenceFound, "White noise should modify at least one sample");
    }

    @Test
    void testNoiseWithinExpectedRange() {
        double intensity = 0.5;
        NoiseSynthesizer synth = new NoiseSynthesizer(intensity, mockSynthesizer);
        double[] original = mockSynthesizer.synthesize(note, 120, 1.0);
        double[] result = synth.synthesize(note, 120, 1.0);

        for (int i = 0; i < result.length; i++) {
            double diff = Math.abs(result[i] - original[i]);
            assertTrue(diff <= intensity,
                    "Noise should stay within the range [-intensity, +intensity]");
        }
    }

    @Test
    void testRandomnessProducesDifferentResultsEachCall() {
        NoiseSynthesizer synth = new NoiseSynthesizer(0.5, mockSynthesizer);
        double[] first = synth.synthesize(note, 120, 1.0);
        double[] second = synth.synthesize(note, 120, 1.0);

        boolean differenceFound = false;
        for (int i = 0; i < first.length; i++) {
            if (first[i] != second[i]) {
                differenceFound = true;
                break;
            }
        }
        assertTrue(differenceFound,
                "Two successive syntheses should differ due to random noise");
    }
}
