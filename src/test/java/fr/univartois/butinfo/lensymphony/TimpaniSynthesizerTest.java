package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.MusicalNote;
import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.notes.NotePitch;
import fr.univartois.butinfo.lensymphony.notes.NoteValue;
import fr.univartois.butinfo.lensymphony.notes.PitchClass;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.TimpaniSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link TimpaniSynthesizer}.
 * These tests ensure that the timpani sound synthesis behaves correctly:
 *     The generated sample count matches the note duration.
 *     The output amplitude remains in the valid range [-1, 1].
 *     The amplitude decays progressively over time.
 *     The sound frequency depends on the note played.
 *
 * @author Killian
 * @version 1.0
 */
public class TimpaniSynthesizerTest {

    private Note note;
    private int tempo;
    private double volume;
    private NoteSynthesizer synth;

    @BeforeEach
    void setUp() {
        // Create a low note to simulate a large timpani sound (A2)
        note = new MusicalNote(NotePitch.of(PitchClass.A, 2), NoteValue.QUARTER);
        tempo = 120;
        volume = 1.0;

        synth = TimpaniSynthesizer.getInstance();
    }

    /**
     * Ensures that the generated sample array is not null or empty.
     */
    @Test
    void testGeneratesNonEmptySamples() {
        double[] samples = synth.synthesize(note, tempo, volume);
        assertNotNull(samples, "Synthesized samples should not be null.");
        assertTrue(samples.length > 0, "Synthesized samples array should not be empty.");
    }

    /**
     * Ensures the number of generated samples corresponds to the note duration × sample rate.
     */
    @Test
    void testSampleCountMatchesDuration() {
        double durationMs = note.getDuration(tempo); // duration in ms
        double durationSec = durationMs / 1000.0;    // convert to seconds
        int expectedSamples = (int) (durationSec * TimpaniSynthesizer.SAMPLE_RATE);
        double[] samples = synth.synthesize(note, tempo, volume);

        assertEquals(expectedSamples, samples.length,
                "Sample count should match expected duration × sample rate.");
    }

    /**
     * Ensures all generated amplitudes remain within the valid range [-1, 1].
     */
    @Test
    void testAmplitudeWithinRange() {
        double[] samples = synth.synthesize(note, tempo, volume);
        for (double s : samples) {
            assertTrue(s >= -1.0 && s <= 1.0,
                    "All sample amplitudes must stay within [-1, 1].");
        }
    }

    /**
     * Checks that the amplitude of the signal decays progressively over time.
     */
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

    /**
     * Verifies that the generated sound depends on the note frequency.
     * The output should differ between two notes of different pitches.
     */
    @Test
    void testSoundDependsOnNoteFrequency() {
        Note lowNote = new MusicalNote(NotePitch.of(PitchClass.A, 2), NoteValue.QUARTER);
        Note highNote = new MusicalNote(NotePitch.of(PitchClass.A, 4), NoteValue.QUARTER);

        double[] lowSamples = synth.synthesize(lowNote, tempo, volume);
        double[] highSamples = synth.synthesize(highNote, tempo, volume);

        // Compare first few samples to ensure the sounds are not identical
        boolean different = false;
        for (int i = 0; i < 100 && i < Math.min(lowSamples.length, highSamples.length); i++) {
            if (Math.abs(lowSamples[i] - highSamples[i]) > 1e-6) {
                different = true;
                break;
            }
        }

        assertTrue(different, "Timpani sound must depend on the note frequency.");
    }
}
