package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

public class PureNoteSynthesizer implements NoteSynthesizer {

    private static PureNoteSynthesizer instance;

    private PureNoteSynthesizer() {}

    public static PureNoteSynthesizer getInstance() {
        if (instance == null) {
            instance = new PureNoteSynthesizer();
        }
        return instance;
    }


    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        // Si c’est une note silencieuse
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

