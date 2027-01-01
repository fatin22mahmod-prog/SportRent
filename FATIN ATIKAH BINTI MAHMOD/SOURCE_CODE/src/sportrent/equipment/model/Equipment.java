package sportrent.equipment.model;

public class Equipment {

    // ==========================================
    // ATTRIBUTES
    // ==========================================

    private String equipmentId;
    private String equipmentName;
    private String category;
    private String description;

    private double rentalRate;

    private int totalQuantity;
    private int availableQuantity;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public Equipment(

            String equipmentId,
            String equipmentName,
            String category,
            String description,
            double rentalRate,
            int totalQuantity,
            int availableQuantity) {

        this.equipmentId = equipmentId;
        this.equipmentName = equipmentName;
        this.category = category;
        this.description = description;
        this.rentalRate = rentalRate;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
    }

    // ==========================================
    // GETTER METHODS
    // ==========================================

    public String getEquipmentId() {

        return equipmentId;
    }

    public String getEquipmentName() {

        return equipmentName;
    }

    public String getCategory() {

        return category;
    }

    public String getDescription() {

        return description;
    }

    public double getRentalRate() {

        return rentalRate;
    }

    public int getTotalQuantity() {

        return totalQuantity;
    }

    public int getAvailableQuantity() {

        return availableQuantity;
    }

    // ==========================================
    // SETTER METHODS
    // ==========================================

    public void setEquipmentName(
            String equipmentName) {

        this.equipmentName = equipmentName;
    }

    public void setCategory(String category) {

        this.category = category;
    }

    public void setDescription(String description) {

        this.description = description;
    }

    public void setRentalRate(double rentalRate) {

        this.rentalRate = rentalRate;
    }

    public void setTotalQuantity(int totalQuantity) {

        this.totalQuantity = totalQuantity;
    }

    public void setAvailableQuantity(
            int availableQuantity) {

        this.availableQuantity = availableQuantity;
    }

    // ==========================================
    // CALCULATE RENTED QUANTITY
    // ==========================================

    public int getRentedQuantity() {

        return totalQuantity - availableQuantity;
    }

    // ==========================================
    // CHECK EQUIPMENT AVAILABILITY
    // ==========================================

    public boolean isAvailable() {

        return availableQuantity > 0;
    }

    // ==========================================
    // EQUIPMENT AVAILABILITY STATUS
    // ==========================================

    public String getAvailabilityStatus() {

        if (isAvailable()) {

            return "Available";

        } else {

            return "Out of Stock";
        }
    }

    // ==========================================
    // EQUIPMENT DISPLAY NAME
    // ==========================================

    @Override
    public String toString() {

        return equipmentId + " - " + equipmentName;
    }
}