package viewmodel;

/** Item generik untuk JComboBox: id database + label yang ditampilkan. */
public record Item(int id, String label) {

    @Override
    public String toString() {
        return label;
    }
}
