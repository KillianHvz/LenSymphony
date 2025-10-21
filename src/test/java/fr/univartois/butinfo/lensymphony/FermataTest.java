package fr.univartois.butinfo.lensymphony;

import fr.univartois.butinfo.lensymphony.notes.Fermata;
import fr.univartois.butinfo.lensymphony.notes.Note;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The FermataTest class provides basic unit tests for the Fermata decorator.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
class FermataTest {

    private Note mockNote;
    private Fermata fermata;

    @BeforeEach
    void setUp() {
        // Création d'une note mock simple pour les tests
        mockNote = new Note() {
            @Override
            public double getFrequency() {
                return 440.0; // La (A4)
            }

            @Override
            public int getDuration(int tempo) {
                return 60000 / tempo; // Durée d'une noire
            }
        };

        fermata = new Fermata(mockNote);
    }

    /**
     * Teste que la fréquence reste inchangée.
     */
    @Test
    void testGetFrequency() {
        assertEquals(440.0, fermata.getFrequency());
    }

    /**
     * Teste que la durée est multipliée par 1.7.
     */
    @Test
    void testGetDuration() {
        int tempo = 120;
        int originalDuration = mockNote.getDuration(tempo); // 500ms
        int fermataDuration = fermata.getDuration(tempo);

        assertEquals((int)(originalDuration * 1.7), fermataDuration);
        assertEquals(850, fermataDuration);
    }

    /**
     * Teste que la durée avec fermata est plus longue que l'originale.
     */
    @Test
    void testDurationIsLonger() {
        int tempo = 120;
        assertTrue(fermata.getDuration(tempo) > mockNote.getDuration(tempo));
    }
}
