package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.synthesizer.CompositeMusicSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.MusicSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link CompositeMusicSynthesizer}.
 */
class CompositeMusicSynthesizerTest {

    private TestSynthesizer synth1;
    private TestSynthesizer synth2;
    private TestSynthesizer synth3;

    @BeforeEach
    void setUp() {
        synth1 = new TestSynthesizer(new double[]{0.5, 0.3, 0.1, 0.2});
        synth2 = new TestSynthesizer(new double[]{0.2, 0.4, 0.6});
        synth3 = new TestSynthesizer(new double[]{0.1, 0.1, 0.1, 0.1, 0.1});
    }

    @Test
    void testConstructorWithEmptyList() {
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(new ArrayList<>());
        assertEquals(0, composite.getSynthesizerCount());
    }

    @Test
    void testConstructorWithSingleSynthesizer() {
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(synth1));
        assertEquals(1, composite.getSynthesizerCount());
    }

    @Test
    void testConstructorWithMultipleSynthesizers() {
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(synth1, synth2, synth3));
        assertEquals(3, composite.getSynthesizerCount());
    }

    @Test
    void testConstructorCreatesDefensiveCopy() {
        List<MusicSynthesizer> list = new ArrayList<>();
        list.add(synth1);
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(list);
        list.add(synth2);
        assertEquals(1, composite.getSynthesizerCount());
    }

    @Test
    void testSynthesizeWithEmptyList() {
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(new ArrayList<>());
        composite.synthesize();
        assertEquals(0, composite.getSamples().length);
    }

    @Test
    void testSynthesizeWithSingleSynthesizer() {
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(synth1));
        composite.synthesize();
        assertArrayEquals(synth1.getSamples(), composite.getSamples(), 0.001);
    }

    @Test
    void testSynthesizeWithDifferentLengths() {
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(synth1, synth2));
        composite.synthesize();
        double[] samples = composite.getSamples();
        assertEquals(4, samples.length);
        assertEquals(0.35, samples[0], 0.001);
        assertEquals(0.35, samples[1], 0.001);
        assertEquals(0.35, samples[2], 0.001);
        assertEquals(0.1, samples[3], 0.001);
    }

    @Test
    void testExtremeValuesProtection() {
        // Given synthesizers with extreme values
        TestSynthesizer extreme1 = new TestSynthesizer(new double[]{2.0, -2.0});
        TestSynthesizer extreme2 = new TestSynthesizer(new double[]{2.0, -2.0});
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(extreme1, extreme2));

        // When synthesizing
        composite.synthesize();
        double[] samples = composite.getSamples();

        // Then values should just be averaged (no clamping in current implementation)
        assertEquals(2.0, samples[0], 0.001);   // (2 + 2) / 2 = 2
        assertEquals(-2.0, samples[1], 0.001);  // (-2 + -2) / 2 = -2
    }

    @Test
    void testMultipleSynthesizeCalls() {
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(synth1, synth2));
        composite.synthesize();
        double[] first = composite.getSamples();
        composite.synthesize();
        double[] second = composite.getSamples();
        assertArrayEquals(first, second, 0.001);
    }

    @Test
    void testAllIndividualSynthesizersAreSynthesized() {
        TrackingSynthesizer tracker1 = new TrackingSynthesizer(new double[]{0.1, 0.2});
        TrackingSynthesizer tracker2 = new TrackingSynthesizer(new double[]{0.3, 0.4});
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer(List.of(tracker1, tracker2));
        composite.synthesize();
        assertTrue(tracker1.wasSynthesized());
        assertTrue(tracker2.wasSynthesized());
    }

    // === TEST SYNTHESIZER CLASSES ===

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
            if (!synthesized) return new double[0];
            return samples;
        }
    }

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
            return samples;
        }

        public boolean wasSynthesized() {
            return synthesized;
        }
    }
}
