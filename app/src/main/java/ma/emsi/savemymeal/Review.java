package ma.emsi.savemymeal;

public class Review {
    private int id;
    private int offerId;
    private String clientEmail;
    private int orderId;
    private float rating;
    private String comment;
    private String dateAvis;

    public Review(int id, int offerId, String clientEmail, int orderId, float rating, String comment, String dateAvis) {
        this.id = id;
        this.offerId = offerId;
        this.clientEmail = clientEmail;
        this.orderId = orderId;
        this.rating = rating;
        this.comment = comment;
        this.dateAvis = dateAvis;
    }

    public int getId() {
        return id;
    }

    public int getOfferId() {
        return offerId;
    }

    public String getClientEmail() {
        return clientEmail;
    }

    public int getOrderId() {
        return orderId;
    }

    public float getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public String getDateAvis() {
        return dateAvis;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Note : ").append(rating).append("/5");
        if (clientEmail != null && !clientEmail.isEmpty()) {
            sb.append(" par ").append(clientEmail);
        }
        if (dateAvis != null && !dateAvis.isEmpty()) {
            sb.append(" (").append(dateAvis).append(")");
        }
        if (comment != null && !comment.trim().isEmpty()) {
            sb.append("\n\"").append(comment).append("\"");
        }
        return sb.toString();
    }
}
