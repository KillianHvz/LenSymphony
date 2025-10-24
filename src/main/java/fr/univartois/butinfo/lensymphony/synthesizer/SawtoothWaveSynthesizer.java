package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

public class SawtoothWaveSynthesizer implements NoteSynthesizer {
    private static final SawtoothWaveSynthesizer INSTANCE = new SawtoothWaveSynthesizer();
    public SawtoothWaveSynthesizer() {}
    /**
     * Returns the unique instance of this synthesizer.
     *
     * @return the singleton {@link SawtoothWaveSynthesizer} instance
     */
    public static SawtoothWaveSynthesizer getInstance() {
        return INSTANCE;
    }
    /**
     * Synthesizes a musical note as a sawtooth waveform.
     * <p>
     * The generated signal increases linearly over time before dropping sharply,
     * creating a strong, bright sound rich in harmonics.
     * </p>
     *
     * @param note   the note to synthesize (contains frequency and duration)
     * @param tempo  the tempo in beats per minute
     * @param volume the sound amplitude (0.0 to 1.0)
     * @return an array of audio samples representing the sawtooth wave
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double durationSeconds = note.getDuration(tempo) / 1000.0;
        int samplesCount = (int) (SAMPLE_RATE * durationSeconds);
        double[] samples = new double[samplesCount];

        if (note.getFrequency() == 0) return samples;

        double f = note.getFrequency();
        for (int i = 0; i < samplesCount; i++) {
            double t = i / (double) SAMPLE_RATE;
            samples[i] = volume * (2.0 * (t * f - Math.floor(0.5 + t * f)));
        }

        return samples;
    }
}

