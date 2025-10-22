/**
 * Ce fichier fait partie du projet lensymphony-sae.
 *
 * (c) 2025 enzo.lebas
 * Tous droits réservés.
 */

package fr.univartois.butinfo.lensymphony.notes;

import fr.univartois.butinfo.lensymphony.synthesizer.HarmonicsComplex;
import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.PureNoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.HarmonicNoteSynthesizer;


/**
 * The type instrument
 *
 * @author enzo.lebas
 *
 * @version 0.1.0
 */
public enum Instrument {
    PIANO(PureNoteSynthesizer.getInstance()),

    ORGAN(new HarmonicNoteSynthesizer(PureNoteSynthesizer.getInstance(), 10));

    VIOLON(new HarmonicsComplex());
    GUITARE();
    FLUTE();
    /**
     * The synthesiser associated with this instrument.
     */
    private final NoteSynthesizer synthesizer;
    /**
     * Constructor for the enumeration.
     *
     * @param synthesizer The synthesiser associated with the instrument.
     */
    Instrument(NoteSynthesizer synthesizer) {
        this.synthesizer = synthesizer;
    }
    /**
     * Returns the synthesiser associated with the instrument.
     *
     * @return The {@link NoteSynthesizer}.
     */
    public NoteSynthesizer getSynthesizer() {
        return synthesizer;
    }
}

