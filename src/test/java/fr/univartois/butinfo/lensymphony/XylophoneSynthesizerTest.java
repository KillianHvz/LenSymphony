package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.XylophoneSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Basic tests for {@link XylophoneSynthesizer}.
 * @author Lebas Enzo
 * @version 0.2.0
 */
public class XylophoneSynthesizerTest {

    private XylophoneSynthesizer synth;

    @BeforeEach
    void setUp() {
        synth = XylophoneSynthesizer.getInstance();
    }

    /**
     * Checks that the synthesis of a normal note returns a non-empty array.
     */
    @Test
    void testSynthesizeNormalNote() {
        Note note = new Note() {
            @Override
            public double getFrequency() {
                return 440.0; // Frequency of a ‘standard’ note
            }

            @Override
            public int getDuration(int tempo) {
                return 500; // Duration 500 ms
            }
        };

        double[] samples = synth.synthesize(note, 120, 1.0);

        assertNotNull(samples);
        assertTrue(samples.length > 0, "Le signal doit contenir des échantillons");
    }

    /**
     * Checks that a zero-frequency note (silence) returns only zeros.
     */
    @Test
    void testSynthesizeSilence() {
        Note silence = new Note() {
            @Override
            public double getFrequency() {
                return 0; // Silence
            }

            @Override
            public int getDuration(int tempo) {
                return 500;
            }
        };

        double[] samples = synth.synthesize(silence, 120, 1.0);

        assertNotNull(samples, "Le tableau ne doit pas être null pour un silence");
        assertTrue(samples.length > 0, "Le signal de silence doit avoir une longueur correspondant à la durée");

        for (double sample : samples) {
            assertEquals(0.0, sample, 1e-12, "Les échantillons d'un silence doivent être nuls");
        }
    }

    /**
     * Checks that the volume affects the amplitude of the generated signal.
     */
    @Test
    void testVolumeInfluence() {
        Note note = new Note() {
            @Override
            public double getFrequency() {
                return 440.0;
            }

            @Override
            public int getDuration(int tempo) {
                return 500;
            }
        };

        double[] lowVol = synth.synthesize(note, 120, 0.2);
        double[] highVol = synth.synthesize(note, 120, 1.0);

        double maxLow = getMaxAmplitude(lowVol);
        double maxHigh = getMaxAmplitude(highVol);

        assertTrue(maxHigh > maxLow, "Le volume doit influencer l'amplitude du son");
    }

    /**
     * Returns the maximum amplitude of the signal.
     */
    private double getMaxAmplitude(double[] samples) {
        double max = 0;
        for (double s : samples) {
            max = Math.max(max, Math.abs(s));
        }
        return max;
    }
}
