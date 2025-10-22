package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.MusicalNote;
import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.notes.NotePitch;
import fr.univartois.butinfo.lensymphony.notes.NoteValue;
import fr.univartois.butinfo.lensymphony.notes.PitchClass;
import fr.univartois.butinfo.lensymphony.synthesizer.HarmonicNoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.PureNoteSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the {@link HarmonicNoteSynthesizer} class.
 *
 * @author Killian
 */
public class HarmonicNoteSynthesizerTest {

    private Note note;
    private NoteSynthesizer baseSynthesizer;
    private HarmonicNoteSynthesizer harmonicSynthesizer;

    @BeforeEach
    void setUp() {
        // Une note de La4 (440 Hz), durée noire
        note = new MusicalNote(NotePitch.of(PitchClass.A, 4), NoteValue.QUARTER);

        baseSynthesizer = PureNoteSynthesizer.getInstance();
        harmonicSynthesizer = new HarmonicNoteSynthesizer(baseSynthesizer, 5);
    }

    @Test
    void testHarmonicSynthesizeNotNull() {
        double[] result = harmonicSynthesizer.synthesize(note, 120, 1.0);
        assertNotNull(result, "The result should not be null");
        assertTrue(result.length > 0, "The synthesized signal should have samples");
    }

    @Test
    void testHarmonicHasSameLengthAsBase() {
        double[] base = baseSynthesizer.synthesize(note, 120, 1.0);
        double[] harmonic = harmonicSynthesizer.synthesize(note, 120, 1.0);
        assertEquals(base.length, harmonic.length, "Harmonic and base signals must have the same length");
    }

    @Test
    void testHarmonicAddsEnergy() {
        double[] base = baseSynthesizer.synthesize(note, 120, 1.0);
        double[] harmonic = harmonicSynthesizer.synthesize(note, 120, 1.0);

        double baseEnergy = 0.0;
        double harmonicEnergy = 0.0;

        for (int i = 0; i < base.length; i++) {
            baseEnergy += Math.abs(base[i]);
            harmonicEnergy += Math.abs(harmonic[i]);
        }

        // Le signal harmonique doit être plus "riche"
        assertTrue(harmonicEnergy > baseEnergy,
                "Harmonic synthesizer should produce a more complex (energetic) sound");
    }
}
