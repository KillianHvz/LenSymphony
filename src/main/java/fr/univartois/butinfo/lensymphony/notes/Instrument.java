package fr.univartois.butinfo.lensymphony.notes;

import fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.PureNoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.HarmonicNoteSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.*;


/**
 * The type instrument
 *
 * @author enzo.lebas
 *
 * @version 0.1.0
 */
public enum Instrument {

    /**
     * Violin.
     * Modelled with:
     * - 10 harmonics
     * - ADSR (a=0.1, d=0.2, s=0.7, r=0.3)
     * - Vibrato (p=0.01, v=5)
     */

    VIOLIN(new VibratoSynthesizer(
            0.01, 5,
            new ADSRNoteSynthesizer(
                    new HarmonicsComplex(new SawtoothWaveSynthesizer(), 10),
                    0.1, 0.2, 0.7, 0.3
            )
    )),

    /**
     * Guitar
     * Modelled with:
     * - 8 complex harmonics
     * - h(i)=i, a(i,t)=1.5/i
     * - ADSR (a=0.008, d=0.05, s=0.2, r=2.5)
     * - Vibrato (p=0.02, v=3)
     */
    GUITAR(new VibratoSynthesizer(
            0.02, 3,
            new ADSRNoteSynthesizer(
                    new HarmonicsComplex(
                            new SawtoothWaveSynthesizer(),
                            8,
                            i -> i,
                            (i, t) -> 1.5 / i
                    ),
                    0.008, 0.05, 0.2, 2.5
            )
    )),

    /**
     * Piano
     * Modelled with:
     * - 10 complex harmonics
     * - h(i)=i, a(i,t)=exp(-2*i*t)/i
     * - ADSR (a=0.01, d=0.3, s=0.2, r=0.5)
     */
    PIANO(new ADSRNoteSynthesizer(
            new HarmonicsComplex(
                    new PureNoteSynthesizer(),
                    10,
                    i -> i,
                    (i, t) -> Math.exp(-2 * i * t) / i
            ),
            0.01, 0.3, 0.2, 0.5
    )),

    /**
     * Flute
     * Modelled with:
     * - 5 odd harmonics (h(i)=2*i−1)
     * - a(i,t)=1/(3*i−1)
     * - ADSR (a=0.09, d=0.0, s=1.0, r=0.3)
     * - Noise (b=0.003)
     * - Vibrato (p=0.01, v=5)
     */
    FLUTE(new VibratoSynthesizer(
            0.01, 5,
            new NoiseSynthesizer(
                    0.003,
                    new ADSRNoteSynthesizer(
                            new HarmonicsComplex(
                                    new TriangleWaveSynthesizer(),
                                    5,
                                    i -> 2 * i - 1,
                                    (i, t) -> 1.0 / (3 * i - 1)
                            ),
                            0.09, 0.0, 1.0, 0.3
                    )
            )
    )),

    TAMTAM(new NoiseSynthesizer(
            0.004,
            new ADSRNoteSynthesizer(
                    new HarmonicsComplex(
                            new PureNoteSynthesizer(),
                            18,
                            i -> i*i + i%4,
                            (i,t) ->Math.exp(-1.8*i*t)/Math.sqrt(i)
                    ),
                    0.05,0.2,0.5,5.5
            )
    )),

    MARACAS( new NoiseSynthesizer(
            0.002,
            new ADSRNoteSynthesizer(
                    new HarmonicsComplex(
                            new PureNoteSynthesizer(),
                            40,
                            i -> i,
                            (i,t) -> 1.0 / Math.sqrt(i) * Math.exp(-5 * t)
                    ),
                    0.002,0.2,0.0,0.4
            )
    )),

    /**
     * Xylophone
     * Bright percussive wooden sound composed of exponential harmonics.
     */
    XYLOPHONE(XylophoneSynthesizer.getInstance()),

    /**
     * Xylophone
     * Bright percussive wooden sound composed of exponential harmonics.
     */
    XYLOPHONE2(XylophoneSynthesizer.getInstance()),

    /**
     * Triangle
     * Bright, inharmonic metallic ringing sound.
     */
    TRIANGLE(TriangleSynthesizer.getInstance()),

    /**
     * Snare Drum
     * A short, noisy, crisp percussive sound.
     */
    SNARE(SnareDrumSynthesizer.getInstance()),

    /**
     * Bass Drum (Kick)
     * A deep percussive sound with exponential amplitude decay
     * and frequency drop (60 Hz → 40 Hz).
     */
    BASS_DRUM(BassDrumSynthesizer.getInstance()),

    /**
     * Cymbal
     * Metallic sound using noise and fast attack–decay envelope.
     */
    CYMBAL(new NoiseSynthesizer(
            0.003,
            CymbaleSynthesizer.getInstance()
    )),



    /**
     * Timpani
     * A resonant low drum sound whose frequency depends on the note played.
     */
    TIMPANI(TimpaniSynthesizer.getInstance()),

    /**
     * Organ
     */
    ORGAN(new HarmonicNoteSynthesizer(
            PureNoteSynthesizer.getInstance(),
            10
    ));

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
     * Returns the synthesiser associated with this instrument.
     *
     * @return The {@link NoteSynthesizer}.
     */
    public NoteSynthesizer getSynthesizer() {
        return synthesizer;
    }
}

