package sportrent.analytics.model;

public class EquipmentStatistics {

    private String equipmentId;
    private String equipmentName;
    private int totalRentals;
    private double totalRentalFees;

    // Constructor
    public EquipmentStatistics(
            String equipmentId,
            String equipmentName,
            int totalRentals,
            double totalRentalFees) {

        this.equipmentId = equipmentId;
        this.equipmentName = equipmentName;
        this.totalRentals = totalRentals;
        this.totalRentalFees = totalRentalFees;
    }

    // Getters
    public String getEquipmentId() {
        return equipmentId;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public int getTotalRentals() {
        return totalRentals;
    }

    public double getTotalRentalFees() {
        return totalRentalFees;
    }
}