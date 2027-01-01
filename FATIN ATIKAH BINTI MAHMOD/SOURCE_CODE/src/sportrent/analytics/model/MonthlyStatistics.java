package sportrent.analytics.model;

public class MonthlyStatistics {

    private String month;
    private int totalRentals;
    private double totalRentalFees;

    // Constructor
    public MonthlyStatistics(
            String month,
            int totalRentals,
            double totalRentalFees) {

        this.month = month;
        this.totalRentals = totalRentals;
        this.totalRentalFees = totalRentalFees;
    }

    // Getters
    public String getMonth() {
        return month;
    }

    public int getTotalRentals() {
        return totalRentals;
    }

    public double getTotalRentalFees() {
        return totalRentalFees;
    }
}