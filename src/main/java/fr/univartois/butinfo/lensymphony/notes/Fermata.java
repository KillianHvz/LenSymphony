package fr.univartois.butinfo.lensymphony.notes;

public class Fermata implements Note{
    private Note note;
    public Fermata(Note note) {
        this.note = note;
    }

    @Override
    public double getFrequency() {
        return this.note.getFrequency();
    }

    @Override
    public int getDuration(int tempo) {
        return (int) (note.getDuration(tempo) * 1.7);
    }
}
