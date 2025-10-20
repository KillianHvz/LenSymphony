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

        // Fréquence de la note (en Hz)
        double frequency = note.getFrequency();

        // Durée en secondes (convertie depuis les millisecondes)
        double durationSeconds = note.getDuration(tempo) / 1000.0;

        // Nombre d’échantillons à générer
        int numberOfSamples = (int) (SAMPLE_RATE * durationSeconds);

        // Tableau de sortie
        double[] samples = new double[numberOfSamples];

        // Génération de l’onde sinusoïdale
        for (int i = 0; i < numberOfSamples; i++) {
            double t = i / (double) SAMPLE_RATE; // temps en secondes
            samples[i] = volume * Math.sin(2 * Math.PI * frequency * t);
        }

        return samples;
    }
}

