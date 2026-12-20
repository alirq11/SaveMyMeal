package ma.emsi.savemymeal;

public class Offer {

    private int id;
    private String description;
    private String restaurant;
    private String meal;
    private int oldPrice;
    private int newPrice;
    private int stock;
    private String category;
    private boolean isFavorite;
    private float averageRating;

    public Offer(int id, String description) {
        this.id = id;
        this.description = description;
    }

    public Offer(int id, String restaurant, String meal, int oldPrice, int newPrice, int stock, String category) {
        this.id = id;
        this.restaurant = restaurant;
        this.meal = meal;
        this.oldPrice = oldPrice;
        this.newPrice = newPrice;
        this.stock = stock;
        this.category = category;
        this.description = (restaurant != null ? restaurant : "") + " — " + (meal != null ? meal : "") + " — " +
                oldPrice + " DH → " + newPrice + " DH" +
                "\nStock disponible : " + stock +
                (category != null && !category.isEmpty() ? " | Catégorie : " + category : "");
    }

    public int getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public String getRestaurant() {
        return restaurant;
    }

    public String getMeal() {
        return meal;
    }

    public int getOldPrice() {
        return oldPrice;
    }

    public int getNewPrice() {
        return newPrice;
    }

    public int getStock() {
        return stock;
    }

    public String getCategory() {
        return category;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    public float getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(float averageRating) {
        this.averageRating = averageRating;
    }

    @Override
    public String toString() {
        return description;
    }
}
