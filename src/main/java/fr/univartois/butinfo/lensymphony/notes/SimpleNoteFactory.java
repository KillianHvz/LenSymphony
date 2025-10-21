package fr.univartois.butinfo.lensymphony.notes;

import java.util.List;

/**
 * SimpleNoteFactory is a concrete implementation of {@link AbstractNoteFactory}.
 * It is responsible for creating basic musical notes ({@link MusicalNote})
 * and rests ({@link RestNote}).
 *
 *
 * @author Killian, Enzo, Léo
 * @version 0.1.0
 */
public final class SimpleNoteFactory implements AbstractNoteFactory {

    /**
     * The unique instance of this factory (Singleton).
     */
    private static SimpleNoteFactory instance;

    /**
     * Private constructor to prevent instantiation.
     */
    private SimpleNoteFactory() {}

    /**
     * Returns the unique instance of {@code SimpleNoteFactory}.
     *
     * @return The single instance of the factory.
     */
    public static SimpleNoteFactory getInstance() {
        if (instance == null) {
            instance = new SimpleNoteFactory();
        }
        return instance;
    }

    /**
     * Creates a new {@link MusicalNote} from the given pitch and value.
     *
     * @param pitch The pitch of the note.
     * @param value The rhythmic value of the note.
     * @return A new {@link MusicalNote}.
     */
    @Override
    public Note createNote(NotePitch pitch, NoteValue value) {
        return new MusicalNote(pitch, value);
    }

    /**
     * Creates a new {@link RestNote} (silence) with the given value.
     *
     * @param value The rhythmic value of the rest.
     * @return A {@link RestNote} instance.
     */
    @Override
    public Note createRest(NoteValue value) {
        return new RestNote(value);
    }

    /**
     * Creates a dotted note from the given note.
     * (Not yet implemented in this sprint.)
     */
    @Override
    public Note createDottedNote(Note note) {
        return null;
    }

    /**
     * Creates a fermata note from the given note.
     * (Not yet implemented in this sprint.)
     */
    @Override
    public Note createFermataOn(Note note) {
        return null;
    }

    /**
     * Creates a tied note from the given list of notes.
     * (Not yet implemented in this sprint.)
     */
    @Override
    public Note createTiedNotes(List<Note> notes) {
        return new TiedNote(notes);
    }

}
