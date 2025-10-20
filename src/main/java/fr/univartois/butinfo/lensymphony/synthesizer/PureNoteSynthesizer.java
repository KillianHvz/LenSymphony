package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * A pure tone synthesizer that generates sine wave audio samples.
 * This class implements the Singleton pattern to ensure only one instance exists.
 * It produces clean, pure tones by generating sinusoidal waveforms at specific frequencies.
 */
public class PureNoteSynthesizer implements NoteSynthesizer {

    /**
     * The single instance of the synthesizer (Singleton pattern).
     */
    private static PureNoteSynthesizer instance;

    /**
     * Private constructor to prevent external instantiation.
     * Use {@link #getInstance()} to obtain the synthesizer instance.
     */
    private PureNoteSynthesizer() {}

    /**
     * Returns the unique instance of the PureNoteSynthesizer.
     * Creates the instance if it doesn't exist yet (lazy initialization).
     *
     * @return the singleton instance of PureNoteSynthesizer
     */
    public static PureNoteSynthesizer getInstance() {
        if (instance == null) {
            instance = new PureNoteSynthesizer();
        }
        return instance;
    }

    /**
     * Synthesizes a musical note into an array of audio samples.
     * Generates a pure sine wave at the note's frequency for the specified duration.
     * If the note has a frequency of 0, generates silence instead.
     *
     * @param note the musical note to synthesize, containing frequency and duration information
     * @param tempo the tempo in beats per minute, used to calculate the note's duration
     * @param volume the volume level (amplitude) of the generated sound, typically between 0.0 and 1.0
     * @return an array of audio samples representing the synthesized note
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        // If it's a silent note (rest)
        if (note.getFrequency() == 0) {
            int silenceLength = (int) (SAMPLE_RATE * (note.getDuration(tempo) / 1000.0));
            return new double[silenceLength];
        }

        // Frequency of the note (in Hz)
        double frequency = note.getFrequency();

        // Duration in seconds (converted from milliseconds)
        double durationSeconds = note.getDuration(tempo) / 1000.0;

        // Number of samples to generate
        int numberOfSamples = (int) (SAMPLE_RATE * durationSeconds);

        // Output table
        double[] samples = new double[numberOfSamples];

        // Generation of the sine wave
        for (int i = 0; i < numberOfSamples; i++) {
            double t = i / (double) SAMPLE_RATE; // time in seconds
            samples[i] = volume * Math.sin(2 * Math.PI * frequency * t);
        }

        return samples;
    }
}