package fr.univartois.butinfo.lensymphony.notes;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 *
 * Represents a complete musical score containing one or more staves.
 *
 * @author Killian Havez
 * @version 0.1.0
 */
public class Score implements Iterable<Staff> {

    private final List<Staff> staves = new ArrayList<>();
    private final int tempo;

    public Score(int tempo) {
        this.tempo = tempo;
    }

    public int getTempo() {
        return tempo;
    }

    public void addStaff(Staff staff) {
        staves.add(staff);
    }

    public int getNumberOfStaves() {
        return staves.size();
    }

    @Override
    public Iterator<Staff> iterator() {
        return staves.iterator();
    }

    @Override
    public String toString() {
        return "Score with " + staves.size() + " staff(es) at " + tempo + " BPM";
    }
}
