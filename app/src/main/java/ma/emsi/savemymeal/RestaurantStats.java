package ma.emsi.savemymeal;

public class RestaurantStats {
    private int totalOrders;
    private int pendingCount;
    private int acceptedCount;
    private int refusedCount;
    private int recoveredCount;
    private double estimatedRevenue;

    public RestaurantStats(int totalOrders, int pendingCount, int acceptedCount, int refusedCount, int recoveredCount, double estimatedRevenue) {
        this.totalOrders = totalOrders;
        this.pendingCount = pendingCount;
        this.acceptedCount = acceptedCount;
        this.refusedCount = refusedCount;
        this.recoveredCount = recoveredCount;
        this.estimatedRevenue = estimatedRevenue;
    }

    public int getTotalOrders() {
        return totalOrders;
    }

    public int getPendingCount() {
        return pendingCount;
    }

    public int getAcceptedCount() {
        return acceptedCount;
    }

    public int getRefusedCount() {
        return refusedCount;
    }

    public int getRecoveredCount() {
        return recoveredCount;
    }

    public double getEstimatedRevenue() {
        return estimatedRevenue;
    }
}
