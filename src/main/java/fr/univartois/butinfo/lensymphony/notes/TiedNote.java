package fr.univartois.butinfo.lensymphony.notes;

import java.util.List;

/**
 * Represents a tied note in musical notation using the Composite pattern.
 * A tied note combines multiple notes of the same frequency into a single note
 * whose duration is the sum of the durations of all contained notes.
 * @author Léo Monsterleet
 */
public class TiedNote implements Note {

    /**
     * List of notes that are tied together.
     * All notes must have the same frequency.
     */
    private final List<Note> notes;

    /**
     * Constructs a tied note from a list of individual notes.
     *
     * @param notes the list of notes to be tied together
     * @throws IllegalArgumentException if the list is null, empty, or contains notes with different frequencies
     */
    public TiedNote(List<Note> notes) {
        if (notes == null || notes.isEmpty()) {
            throw new IllegalArgumentException("Cannot create a tied note without notes");
        }

        double freq = notes.getFirst().getFrequency();
        for (Note n : notes) {
            if (Double.compare(freq, n.getFrequency()) != 0) {
                throw new IllegalArgumentException("All tied notes must have the same frequency");
            }
        }

        this.notes = notes;
    }

    /**
     * Returns the frequency of the tied note.
     * Since all tied notes must have the same frequency, returns the frequency of the first note.
     *
     * @return the frequency in Hertz
     */
    @Override
    public double getFrequency() {
        return notes.getFirst().getFrequency();
    }

    /**
     * Calculates the total duration of the tied note by summing the durations of all contained notes.
     *
     * @param tempo the tempo to use for duration calculation
     * @return the total duration in milliseconds
     */
    @Override
    public int getDuration(int tempo) {
        int total = 0;
        for (Note n : notes) {
            total += n.getDuration(tempo);
        }
        return total;
    }
}