package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

import javax.sound.midi.Synthesizer;
/**
 * Synthesiser for the xylophone.
 * The sound is composed of several exponential harmonics whose
 * amplitude and duration decrease rapidly.
 * Formula used:
 * s(t) = V · exp(−3t) * (1/n) * Σ[i=0..n-1] sin(2π · 2^i · f · t) · exp(−2i + 1)
 *
 * @author Lebas Enzo
 * @version 0.1.0
 */
public final class XylophoneSynthesizer implements NoteSynthesizer {
    /**
     * The single instance of the synthesizer (Singleton).
     */
    private static final XylophoneSynthesizer INSTANCE = new  XylophoneSynthesizer() ;
    /**
     * Returns the single instance of the triangle synthesiser.
     *
     * @return The single instance of {@code TriangleSynthesizer}.
     */
    public static XylophoneSynthesizer getInstance() {

        return INSTANCE;
    }
    /**
     * Private constructor to prevent direct instantiation.
     * Use {@link #getInstance()} to retrieve the single instance.
     */
    private XylophoneSynthesizer() {

    }
    /**
     * Generates the sound signal corresponding to a note played by the triangle.
     * If the note is silent (zero frequency), an empty array is returned.
     *
     * @param note   The note to be synthesised.
     * @param tempo  The tempo in beats per minute (BPM).
     * @param volume The sound volume (between 0.0 and 1.0).
     * @return An array of values representing the audio samples of the triangle sound.
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        int numberS = (int) (note.getDuration(tempo) * SAMPLE_RATE / 1000.0);
        double[] si = new double[numberS];
        if (note.getFrequency() == 0) {
            return si;
        }
        int n = 5;
        double f = note.getFrequency();

        for (int i = 0; i < numberS; i++) {
            double t = i / (double) SAMPLE_RATE;

            double s = 0.0;
            double harmonicFreq = f; // starts at the fundamental frequency

            // Sum of exponential harmonics
            for (int k = 0; k < n; k++) {
                double amplitude = Math.exp(-2 * k + 1);
                s += Math.sin(2 * Math.PI * harmonicFreq * t) * amplitude;
                harmonicFreq *= 2; // doubles the frequency at each harmonic
            }

            // Application of time decay and normalisation
            s *= Math.exp(-3 * t);
            si[i] = (volume * s) / n;
        }

        return si;
    }
}

