package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
/**
 * Synthesizer for the Triangle instrument.
 * Produces a set of very high, inharmonic frequencies,
 * with exponential decay.
 * @author Lebas Enzo
 * @version 0.1.0
 */
public final class TriangleSynthesizer implements NoteSynthesizer {
    /**
     * The single instance of the synthesizer (Singleton).
     */
    private static final TriangleSynthesizer INSTANCE = new  TriangleSynthesizer() ;
    /**
     * Retourne l’instance unique du synthétiseur du triangle.
     *
     * @return L’unique instance de {@code TriangleSynthesizer}.
     */
    public static TriangleSynthesizer getInstance() {
        return INSTANCE;
    }
    /**
     * Constructeur privé pour empêcher l’instanciation directe.
     * Utilise {@link #getInstance()} pour récupérer l’unique instance.
     */
    private TriangleSynthesizer() {

    }
    /**
     * Génère le signal sonore correspondant à une note jouée par le triangle.
     * Si la note est un silence (fréquence nulle), un tableau vide est retourné
     *
     * @param note   La note à synthétiser.
     * @param tempo  Le tempo en battements par minute (BPM).
     * @param volume Le volume du son (compris entre 0.0 et 1.0).
     * @return Un tableau de valeurs représentant les échantillons audio du son du triangle.
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        int numberS = (int) (note.getDuration(tempo) * SAMPLE_RATE / 1000.0);
        double[] si = new double[numberS];
        if (note.getFrequency() == 0) {
            return si;
        }
        int n = 7;

        for (int i = 0; i < numberS; i++) {
            double t = i / (double) SAMPLE_RATE;
            double f = 0.0;
            for (int k = 1; k <= n; k++) {
                f += Math.exp(-5 * (0.5 + 0.3 * k)) * Math.sin(4 * Math.PI * (2000 + 800 * k) * t);
            }
            si[i] = volume * f;
        }
        return si;

    }
}
