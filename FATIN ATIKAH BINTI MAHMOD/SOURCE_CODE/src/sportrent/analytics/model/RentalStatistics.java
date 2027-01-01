package sportrent.analytics.model;

public class RentalStatistics {

    private int totalRentals;
    private int pendingRentals;
    private int approvedRentals;
    private int rejectedRentals;
    private int returnedRentals;
    private int overdueRentals;
    private double totalRentalFees;

    // Constructor
    public RentalStatistics(
            int totalRentals,
            int pendingRentals,
            int approvedRentals,
            int rejectedRentals,
            int returnedRentals,
            int overdueRentals,
            double totalRentalFees) {

        this.totalRentals = totalRentals;
        this.pendingRentals = pendingRentals;
        this.approvedRentals = approvedRentals;
        this.rejectedRentals = rejectedRentals;
        this.returnedRentals = returnedRentals;
        this.overdueRentals = overdueRentals;
        this.totalRentalFees = totalRentalFees;
    }

    // Getters
    public int getTotalRentals() {
        return totalRentals;
    }

    public int getPendingRentals() {
        return pendingRentals;
    }

    public int getApprovedRentals() {
        return approvedRentals;
    }

    public int getRejectedRentals() {
        return rejectedRentals;
    }

    public int getReturnedRentals() {
        return returnedRentals;
    }

    public int getOverdueRentals() {
        return overdueRentals;
    }

    public double getTotalRentalFees() {
        return totalRentalFees;
    }
}