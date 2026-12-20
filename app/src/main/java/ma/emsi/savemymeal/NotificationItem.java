package ma.emsi.savemymeal;

public class NotificationItem {
    private int id;
    private String userEmail;
    private String title;
    private String message;
    private String createdAt;
    private boolean isRead;

    public NotificationItem(int id, String userEmail, String title, String message, String createdAt, boolean isRead) {
        this.id = id;
        this.userEmail = userEmail;
        this.title = title;
        this.message = message;
        this.createdAt = createdAt;
        this.isRead = isRead;
    }

    public int getId() {
        return id;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public boolean isRead() {
        return isRead;
    }

    @Override
    public String toString() {
        String statusPrefix = isRead ? "✓ " : "🔵 [Nouveau] ";
        StringBuilder sb = new StringBuilder();
        sb.append(statusPrefix).append(title).append("\n");
        sb.append(message);
        if (createdAt != null && !createdAt.isEmpty()) {
            sb.append("\n").append(createdAt);
        }
        return sb.toString();
    }
}
