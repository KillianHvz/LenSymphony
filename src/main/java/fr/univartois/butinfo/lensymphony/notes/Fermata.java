package fr.univartois.butinfo.lensymphony.notes;
/**
 * Représente une note prolongée par une fermata.
 * <p>
 * Une fermata prolonge la durée de la note originale d'environ 70%,
 * sans modifier sa fréquence.
 * </p>
 *  * @author Lebas Enzo
 *  * @version 0.1.0
 */
public class Fermata implements Note{
    /**
     * The original note to which the fermata is applied.
     */
    private Note note;
    /**
     * Creates a new instance of {@code Fermata}.
     *
     * @param note the note to be extended with a fermata
     */
    public Fermata(Note note) {
        this.note = note;
    }
    /**
     * Returns the frequency of the note.
     *
     * As the fermata does not affect the pitch of the sound,
     * this method simply returns the frequency of the original note.
     *
     * @return the frequency of the note
     */
    @Override
    public double getFrequency() {
        return this.note.getFrequency();
    }
    /**
     * Returns the duration of the note, taking into account the tempo.
     *
     * The fermata extends the note duration by approximately 70%,
     * or a multiplier factor of 1.7.
     *
     * @param tempo the tempo of the piece (in beats per minute)
     * @return the extended note duration (in milliseconds or tempo units)
     */
    @Override
    public int getDuration(int tempo) {
        return (int) (note.getDuration(tempo) * 1.7);
    }
}
