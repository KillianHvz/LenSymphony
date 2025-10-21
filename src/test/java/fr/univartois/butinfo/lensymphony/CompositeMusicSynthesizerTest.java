package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.synthesizer.CompositeMusicSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.MusicSynthesizer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.ArrayList;

/**
 * Unit tests for {@link CompositeMusicSynthesizer}.
 */

class CompositeMusicSynthesizerTest {

    private TestSynthesizer synth1;
    private TestSynthesizer synth2;
    private TestSynthesizer synth3;

    @BeforeEach
    void setUp() {
        // Create test synthesizers with different sample data
        synth1 = new TestSynthesizer(new double[]{0.5, 0.3, 0.1, 0.2});
        synth2 = new TestSynthesizer(new double[]{0.2, 0.4, 0.6});
        synth3 = new TestSynthesizer(new double[]{0.1, 0.1, 0.1, 0.1, 0.1});
    }

    /**
     * Tests that constructor handles empty list correctly.
     */
    @Test
    void testConstructorWithEmptyList() {
        // Given an empty list
        List<MusicSynthesizer> emptyList = new ArrayList<>();

        // When creating composite
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(emptyList);

        // Then
        assertEquals(0, composite.getSynthesizerCount());
    }

    /**
     * Tests that constructor handles single synthesizer correctly.
     */
    @Test
    void testConstructorWithSingleSynthesizer() {
        // Given a list with one synthesizer
        List<MusicSynthesizer> singleList = List.of(synth1);

        // When creating composite
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(singleList);

        // Then
        assertEquals(1, composite.getSynthesizerCount());
    }

    /**
     * Tests that constructor handles multiple synthesizers correctly.
     */
    @Test
    void testConstructorWithMultipleSynthesizers() {
        // Given a list with multiple synthesizers
        List<MusicSynthesizer> multipleList = List.of(synth1, synth2, synth3);

        // When creating composite
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(multipleList);

        // Then
        assertEquals(3, composite.getSynthesizerCount());
    }

    /**
     * Tests that constructor creates a defensive copy of the input list.
     */
    @Test
    void testConstructorCreatesDefensiveCopy() {
        // Given a mutable list
        List<MusicSynthesizer> originalList = new ArrayList<>();
        originalList.add(synth1);

        // When creating composite
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(originalList);

        // And modifying the original list
        originalList.add(synth2);

        // Then composite should not be affected
        assertEquals(1, composite.getSynthesizerCount());
    }

    /**
     * Tests synthesis with empty synthesizer list.
     */
    @Test
    void testSynthesizeWithEmptyList() {
        // Given composite with empty list
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(new ArrayList<>());

        // When synthesizing
        composite.synthesize();

        // Then
        double[] samples = composite.getSamples();
        assertNotNull(samples);
        assertEquals(0, samples.length);
    }

    /**
     * Tests synthesis with single synthesizer.
     */
    @Test
    void testSynthesizeWithSingleSynthesizer() {
        // Given composite with one synthesizer
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(synth1));

        // When synthesizing
        composite.synthesize();

        // Then result should be the same as the single synthesizer
        double[] samples = composite.getSamples();
        assertArrayEquals(synth1.getSamples(), samples, 0.001);
    }

    /**
     * Tests synthesis with two synthesizers of same length.
     */
    @Test
    void testSynthesizeWithTwoSynthesizersSameLength() {
        // Given two synthesizers with same length
        TestSynthesizer synthA = new TestSynthesizer(new double[]{0.5, 0.3, 0.1});
        TestSynthesizer synthB = new TestSynthesizer(new double[]{0.2, 0.4, 0.6});
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(synthA, synthB));

        // When synthesizing
        composite.synthesize();

        // Then samples should be averaged
        double[] samples = composite.getSamples();
        assertEquals(3, samples.length);
        assertEquals(0.35, samples[0], 0.001); // (0.5 + 0.2) / 2 = 0.35
        assertEquals(0.35, samples[1], 0.001); // (0.3 + 0.4) / 2 = 0.35
        assertEquals(0.35, samples[2], 0.001); // (0.1 + 0.6) / 2 = 0.35
    }

    /**
     * Tests synthesis with synthesizers of different lengths.
     */
    @Test
    void testSynthesizeWithDifferentLengths() {
        // Given synthesizers with different lengths
        // synth1: [0.5, 0.3, 0.1, 0.2] (length=4)
        // synth2: [0.2, 0.4, 0.6]       (length=3)
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(synth1, synth2));

        // When synthesizing
        composite.synthesize();

        // Then result length should be maximum length (4)
        double[] samples = composite.getSamples();
        assertEquals(4, samples.length);

        // First 3 samples averaged
        assertEquals(0.35, samples[0], 0.001); // (0.5 + 0.2) / 2
        assertEquals(0.35, samples[1], 0.001); // (0.3 + 0.4) / 2
        assertEquals(0.35, samples[2], 0.001); // (0.1 + 0.6) / 2

        // Last sample from synth1 only (divided by 2)
        assertEquals(0.1, samples[3], 0.001); // (0.2 + 0.0) / 2
    }

    /**
     * Tests that synthesis prevents audio clipping.
     */
    @Test
    void testSynthesizePreventsClipping() {
        // Given synthesizers that would clip without averaging
        TestSynthesizer loudSynth1 = new TestSynthesizer(new double[]{0.8, 0.9, 1.0});
        TestSynthesizer loudSynth2 = new TestSynthesizer(new double[]{0.7, 0.8, 0.9});
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(loudSynth1, loudSynth2));

        // When synthesizing
        composite.synthesize();

        // Then all samples should be within [-1, 1] range
        double[] samples = composite.getSamples();
        for (double sample : samples) {
            assertTrue(sample >= -1.0 && sample <= 1.0,
                    "Sample should be in [-1, 1] range but was: " + sample);
        }

        // And values should be averaged
        assertEquals(0.75, samples[0], 0.001); // (0.8 + 0.7) / 2
        assertEquals(0.85, samples[1], 0.001); // (0.9 + 0.8) / 2
        assertEquals(0.95, samples[2], 0.001); // (1.0 + 0.9) / 2
    }

    /**
     * Tests synthesis with negative audio samples.
     */
    @Test
    void testSynthesizeWithNegativeSamples() {
        // Given synthesizers with negative samples
        TestSynthesizer negSynth1 = new TestSynthesizer(new double[]{-0.5, -0.3, 0.1});
        TestSynthesizer negSynth2 = new TestSynthesizer(new double[]{-0.2, 0.4, -0.6});
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(negSynth1, negSynth2));

        // When synthesizing
        composite.synthesize();

        // Then samples should be correctly averaged
        double[] samples = composite.getSamples();
        assertEquals(-0.35, samples[0], 0.001); // (-0.5 + -0.2) / 2
        assertEquals(0.05, samples[1], 0.001);  // (-0.3 + 0.4) / 2
        assertEquals(-0.25, samples[2], 0.001); // (0.1 + -0.6) / 2
    }

    /**
     * Tests that getSamples returns empty array before synthesis.
     */
    @Test
    void testGetSamplesBeforeSynthesize() {
        // Given composite that hasn't been synthesized
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(synth1, synth2));

        // When getting samples before synthesize
        double[] samples = composite.getSamples();

        // Then should return empty array
        assertNotNull(samples);
        assertEquals(0, samples.length);
    }

    /**
     * Tests that getSamples returns mixed samples after synthesis.
     */
    @Test
    void testGetSamplesAfterSynthesize() {
        // Given composite
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(synth1, synth2));

        // When synthesizing and then getting samples
        composite.synthesize();
        double[] samples = composite.getSamples();

        // Then should return mixed samples
        assertNotNull(samples);
        assertTrue(samples.length > 0);
    }

    /**
     * Tests multiple synthesize calls produce consistent results.
     */
    @Test
    void testMultipleSynthesizeCalls() {
        // Given composite
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(synth1, synth2));

        // When calling synthesize multiple times
        composite.synthesize();
        double[] firstResult = composite.getSamples();

        composite.synthesize();
        double[] secondResult = composite.getSamples();

        // Then results should be consistent
        assertArrayEquals(firstResult, secondResult, 0.001);
    }

    /**
     * Tests averaging with three synthesizers.
     */
    @Test
    void testThreeSynthesizersAveraging() {
        // Given three synthesizers
        TestSynthesizer synthA = new TestSynthesizer(new double[]{0.3, 0.6});
        TestSynthesizer synthB = new TestSynthesizer(new double[]{0.4, 0.2});
        TestSynthesizer synthC = new TestSynthesizer(new double[]{0.2, 0.1});
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(synthA, synthB, synthC));

        // When synthesizing
        composite.synthesize();

        // Then samples should be divided by 3
        double[] samples = composite.getSamples();
        assertEquals(0.3, samples[0], 0.001); // (0.3 + 0.4 + 0.2) / 3
        assertEquals(0.3, samples[1], 0.001); // (0.6 + 0.2 + 0.1) / 3
    }

    /**
     * Tests clamping of extreme values.
     */
    @Test
    void testExtremeValuesProtection() {
        // Given synthesizers with extreme values that would exceed limits even after averaging
        TestSynthesizer extreme1 = new TestSynthesizer(new double[]{2.0, -2.0});
        TestSynthesizer extreme2 = new TestSynthesizer(new double[]{2.0, -2.0});
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(extreme1, extreme2));

        // When synthesizing
        composite.synthesize();

        // Then values should be clamped to [-1, 1]
        double[] samples = composite.getSamples();
        assertEquals(1.0, samples[0], 0.001);  // (2.0 + 2.0) / 2 = 2.0 → clamped to 1.0
        assertEquals(-1.0, samples[1], 0.001); // (-2.0 + -2.0) / 2 = -2.0 → clamped to -1.0
    }

    /**
     * Tests synthesizer count returns correct values.
     */
    @Test
    void testSynthesizerCountAfterConstruction() {
        // Given different numbers of synthesizers
        CompositeMusicSynthesizer empty = new CompositeMusicSynthesizer(new ArrayList<>());
        CompositeMusicSynthesizer single = new CompositeMusicSynthesizer(List.of(synth1));
        CompositeMusicSynthesizer multiple = new CompositeMusicSynthesizer(List.of(synth1, synth2, synth3));

        // Then counts should be correct
        assertEquals(0, empty.getSynthesizerCount());
        assertEquals(1, single.getSynthesizerCount());
        assertEquals(3, multiple.getSynthesizerCount());
    }

    /**
     * Tests that all individual synthesizers are synthesized.
     */
    @Test
    void testAllIndividualSynthesizersAreSynthesized() {
        // Given synthesizers that track if they were synthesized
        TrackingSynthesizer tracker1 = new TrackingSynthesizer(new double[]{0.1, 0.2});
        TrackingSynthesizer tracker2 = new TrackingSynthesizer(new double[]{0.3, 0.4});
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(tracker1, tracker2));

        // When synthesizing composite
        composite.synthesize();

        // Then all individual synthesizers should be synthesized
        assertTrue(tracker1.wasSynthesized());
        assertTrue(tracker2.wasSynthesized());
    }

    /**
     * Test implementation of MusicSynthesizer for testing purposes.
     */
    private static class TestSynthesizer implements MusicSynthesizer {
        private final double[] samples;
        private boolean synthesized = false;

        public TestSynthesizer(double[] samples) {
            this.samples = samples;
        }

        @Override
        public void synthesize() {
            synthesized = true;
        }

        @Override
        public double[] getSamples() {
            if (!synthesized) {
                return new double[0];
            }
            return samples;
        }
    }

    /**
     * Tracking synthesizer that records if synthesize was called.
     */
    private static class TrackingSynthesizer implements MusicSynthesizer {
        private final double[] samples;
        private boolean synthesized = false;

        public TrackingSynthesizer(double[] samples) {
            this.samples = samples;
        }

        @Override
        public void synthesize() {
            synthesized = true;
        }

        @Override
        public double[] getSamples() {
            if (!synthesized) {
                return new double[0];
            }
            return samples;
        }

        public boolean wasSynthesized() {
            return synthesized;
        }
    }
}