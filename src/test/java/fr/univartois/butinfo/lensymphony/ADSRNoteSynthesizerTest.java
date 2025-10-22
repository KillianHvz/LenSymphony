package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.MusicalNote;
import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.notes.NotePitch;
import fr.univartois.butinfo.lensymphony.notes.NoteValue;
import fr.univartois.butinfo.lensymphony.notes.PitchClass;
import fr.univartois.butinfo.lensymphony.synthesizer.ADSRNoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.PureNoteSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link ADSRNoteSynthesizer}.
 *
 * These tests verify that the ADSR envelope correctly affects the amplitude
 * of the synthesized audio samples.
 *
 * @author Killian
 * @version 1.0
 */
public class ADSRNoteSynthesizerTest {

    private Note note;
    private int tempo;
    private double volume;
    private NoteSynthesizer baseSynth;
    private ADSRNoteSynthesizer adsrSynth;

    @BeforeEach
    void setUp() {
        // Create a test note: A4 quarter note at 120 BPM
        note = new MusicalNote(NotePitch.of(PitchClass.A, 4), NoteValue.QUARTER);
        tempo = 120;
        volume = 1.0;

        // Base synthesizer (pure sine wave)
        baseSynth = PureNoteSynthesizer.getInstance();

        // Decorate it with an ADSR envelope
        adsrSynth = new ADSRNoteSynthesizer(baseSynth,
                0.1, // attack = 10% of duration
                0.1, // decay = 10%
                0.7, // sustain level = 70%
                0.2  // release = 20%
        );
    }

    @Test
    void testSameSampleCountAsBase() {
        double[] baseSamples = baseSynth.synthesize(note, tempo, volume);
        double[] adsrSamples = adsrSynth.synthesize(note, tempo, volume);

        assertEquals(baseSamples.length, adsrSamples.length,
                "ADSR synthesizer must produce the same number of samples as the base synthesizer.");
    }

    @Test
    void testSamplesAreModified() {
        double[] baseSamples = baseSynth.synthesize(note, tempo, volume);
        double[] adsrSamples = adsrSynth.synthesize(note, tempo, volume);

        // Expect different amplitude values due to envelope
        boolean different = false;
        for (int i = 0; i < baseSamples.length; i++) {
            if (Math.abs(baseSamples[i] - adsrSamples[i]) > 1e-6) {
                different = true;
                break;
            }
        }

        assertTrue(different, "ADSR should modify the amplitude of the generated samples.");
    }

    @Test
    void testEnvelopeRespectsAmplitudeLimits() {
        double[] adsrSamples = adsrSynth.synthesize(note, tempo, volume);

        for (double s : adsrSamples) {
            assertTrue(s <= 1.0 && s >= -1.0,
                    "All ADSR samples must stay within the valid amplitude range [-1, 1].");
        }
    }

    @Test
    void testAttackPhaseIncreasesAmplitude() {
        double[] adsrSamples = adsrSynth.synthesize(note, tempo, volume);

        // Attack should gradually increase amplitude at the start
        double first = Math.abs(adsrSamples[0]);
        double midAttack = Math.abs(adsrSamples[adsrSamples.length / 20]); // ~5%
        assertTrue(midAttack >= first,
                "During the attack phase, the amplitude should increase.");
    }

    @Test
    void testReleasePhaseFadesOut() {
        double[] adsrSamples = adsrSynth.synthesize(note, tempo, volume);
        int totalSamples = adsrSamples.length;

        int releaseStart = (int) (totalSamples * 0.8); // Release starts at ~80% of total duration
        int windowSize = totalSamples / 50; // Small window (~2%)

        double avgBefore = 0.0;
        for (int i = releaseStart - windowSize; i < releaseStart; i++) {
            avgBefore += Math.abs(adsrSamples[i]);
        }
        avgBefore /= windowSize;

        double avgAfter = 0.0;
        for (int i = totalSamples - windowSize; i < totalSamples; i++) {
            avgAfter += Math.abs(adsrSamples[i]);
        }
        avgAfter /= windowSize;

        assertTrue(avgAfter < avgBefore,
                String.format("During the release phase, average amplitude should decrease (before=%.5f, after=%.5f)", avgBefore, avgAfter));
    }

}
