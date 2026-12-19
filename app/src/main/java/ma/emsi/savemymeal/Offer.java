package ma.emsi.savemymeal;

public class Offer {

    private int id;
    private String description;

    public Offer(int id, String description) {
        this.id = id;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return description;
    }
}