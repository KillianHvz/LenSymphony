package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.VibratoSynthesizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires pour la classe VibratoSynthesizer.
 */
class VibratoSynthesizerTest {

    private NoteSynthesizer mockSynthesizer;
    private Note note;

    @BeforeEach
    void setUp() {
        // Mock simple : renvoie un tableau de 100 échantillons croissants
        mockSynthesizer = (n, tempo, volume) -> {
            double[] samples = new double[100];
            for (int i = 0; i < samples.length; i++) {
                samples[i] = i * 0.01; // valeurs simples et prévisibles
            }
            return samples;
        };
    }

    // ---------------------------------------------------
    // TESTS DU CONSTRUCTEUR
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

    // ---------------------------------------------------
    // TESTS DE LA MÉTHODE SYNTHESIZE
    // ---------------------------------------------------

    @Test
    void testSynthesizeSameLength() {
        VibratoSynthesizer synth = new VibratoSynthesizer(0.5, 5.0, mockSynthesizer);
        double[] result = synth.synthesize(note, 120, 1.0);
        assertEquals(100, result.length);
    }

    @Test
    void testSynthesizeAddsVibratoEffect() {
        VibratoSynthesizer synth = new VibratoSynthesizer(0.5, 5.0, mockSynthesizer);
        double[] original = mockSynthesizer.synthesize(note, 120, 1.0);
        double[] result = synth.synthesize(note, 120, 1.0);

        // Au moins une valeur doit différer à cause du vibrato
        boolean differentFound = false;
        for (int i = 0; i < original.length; i++) {
            if (original[i] != result[i]) {
                differentFound = true;
                break;
            }
        }
        assertTrue(differentFound, "Le vibrato doit modifier au moins un échantillon");
    }

    @Test
    void testSynthesizeValuesWithinExpectedRange() {
        VibratoSynthesizer synth = new VibratoSynthesizer(0.5, 5.0, mockSynthesizer);
        double[] result = synth.synthesize(note, 120, 1.0);

        for (double sample : result) {
            // On vérifie qu’il n’y a pas de valeurs extrêmes anormales
            assertTrue(sample < 2 && sample > -1,
                    "Les valeurs du vibrato doivent rester dans une plage raisonnable");
        }
    }
}
