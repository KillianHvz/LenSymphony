package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.*;
import fr.univartois.butinfo.lensymphony.synthesizer.HarmonicNoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.PureNoteSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link HarmonicNoteSynthesizer}.
 *
 * @author Killian Havez
 * @version 0.1.0
 */
public class HarmonicNoteSynthesizerTest {

    private Note note;
    private int tempo;
    private double volume;
    private NoteSynthesizer baseSynth;
    private HarmonicNoteSynthesizer harmonicSynth;

    @BeforeEach
    void setUp() {
        note = new MusicalNote(NotePitch.of(PitchClass.A, 4), NoteValue.QUARTER);
        tempo = 120; // 120 BPM
        volume = 1.0;

        baseSynth = PureNoteSynthesizer.getInstance();
        harmonicSynth = new HarmonicNoteSynthesizer(baseSynth, 10);
    }

    @Test
    void testSampleCountIsCorrect() {
        double[] samples = harmonicSynth.synthesize(note, tempo, volume);
        int expectedLength = (int) (NoteSynthesizer.SAMPLE_RATE * note.getDuration(tempo));

        assertEquals(expectedLength, samples.length,
                "The harmonic synthesizer should generate the correct number of samples");
    }

    @Test
    void testGeneratedSoundIsNotSilent() {
        double[] samples = harmonicSynth.synthesize(note, tempo, volume);

        boolean hasNonZero = false;
        for (double s : samples) {
            if (Math.abs(s) > 1e-6) {
                hasNonZero = true;
                break;
            }
        }

        assertTrue(hasNonZero, "Generated sound should not be silent");
    }

    @Test
    void testHarmonicAddsComplexity() {
        double[] pureSamples = baseSynth.synthesize(note, tempo, volume);
        double[] harmonicSamples = harmonicSynth.synthesize(note, tempo, volume);

        double pureEnergy = computeSignalEnergy(pureSamples);
        double harmonicEnergy = computeSignalEnergy(harmonicSamples);

        assertNotEquals(pureEnergy, harmonicEnergy, 1e-6,
                "Harmonic synthesizer should produce a different (richer) sound");
    }

    /**
     * Calculates the average energy of a signal (sum of the squares of the samples).
     */
    private double computeSignalEnergy(double[] samples) {
        double sum = 0.0;
        for (double s : samples) {
            sum += s * s;
        }
        return sum / samples.length;
    }
}
