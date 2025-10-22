package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;


public abstract class AbstractNoteSynthesizer implements NoteSynthesizer {

    /**
     * Nombre d'harmoniques à ajouter au signal de base.
     */
    protected final int harmonicsCount;

    /**
     * Constructeur de la classe abstraite {@code AbstractNoteSynthesizer}.
     *
     * @param harmonicsCount Le nombre d'harmoniques à utiliser.
     */
    protected AbstractNoteSynthesizer(int harmonicsCount) {
        this.harmonicsCount = harmonicsCount;
    }

    /**
     * Méthode abstraite que les sous-classes doivent implémenter pour
     * générer le signal audio correspondant à une note.
     *
     * @param note   La note à synthétiser.
     * @param tempo  Le tempo en battements par minute (BPM).
     * @param volume Le volume (compris entre 0.0 et 1.0).
     * @return Un tableau de doubles représentant les échantillons audio.
     */
    @Override
    public abstract double[] synthesize(Note note, int tempo, double volume);
}
