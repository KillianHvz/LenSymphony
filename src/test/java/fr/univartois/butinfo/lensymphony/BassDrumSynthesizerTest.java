package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.MusicalNote;
import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.notes.NotePitch;
import fr.univartois.butinfo.lensymphony.notes.NoteValue;
import fr.univartois.butinfo.lensymphony.notes.PitchClass;
import fr.univartois.butinfo.lensymphony.synthesizer.BassDrumSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link BassDrumSynthesizer}.
 * <p>
 * These tests ensure that the bass drum sound synthesis
 * produces a realistic signal with correct duration and amplitude behavior.
 * </p>
 *
 * @author Killian
 * @version 1.0
 */
public class BassDrumSynthesizerTest {

    private Note note;
    private int tempo;
    private double volume;
    private NoteSynthesizer synth;

    @BeforeEach
    void setUp() {
        // A simple note (pitch is irrelevant for percussion instruments)
        note = new MusicalNote(NotePitch.of(PitchClass.A, 2), NoteValue.QUARTER);
        tempo = 120;
        volume = 1.0;

        synth = BassDrumSynthesizer.getInstance();
    }

    @Test
    void testGeneratesNonEmptySamples() {
        double[] samples = synth.synthesize(note, tempo, volume);
        assertNotNull(samples, "Synthesized samples should not be null.");
        assertTrue(samples.length > 0, "Synthesized samples array should not be empty.");
    }

    @Test
    void testSampleCountMatchesDuration() {
        double durationMs = note.getDuration(tempo); // in milliseconds
        double durationSec = durationMs / 1000.0;    // convert to seconds (to match synthesize)
        int expectedSamples = (int) (durationSec * BassDrumSynthesizer.SAMPLE_RATE);
        double[] samples = synth.synthesize(note, tempo, volume);

        assertEquals(expectedSamples, samples.length,
                "Sample count should match expected duration × sample rate.");
    }


    @Test
    void testAmplitudeWithinRange() {
        double[] samples = synth.synthesize(note, tempo, volume);
        for (double s : samples) {
            assertTrue(s >= -1.0 && s <= 1.0,
                    "All sample amplitudes must stay within [-1, 1].");
        }
    }

    @Test
    void testAmplitudeDecreasesOverTime() {
        double[] samples = synth.synthesize(note, tempo, volume);
        int total = samples.length;
        int window = total / 10;

        // Compute average absolute amplitude at start and end
        double avgStart = 0.0;
        for (int i = 0; i < window; i++) {
            avgStart += Math.abs(samples[i]);
        }
        avgStart /= window;

        double avgEnd = 0.0;
        for (int i = total - window; i < total; i++) {
            avgEnd += Math.abs(samples[i]);
        }
        avgEnd /= window;

        assertTrue(avgEnd < avgStart,
                String.format("Amplitude should decay over time (start=%.5f, end=%.5f)", avgStart, avgEnd));
    }
}
