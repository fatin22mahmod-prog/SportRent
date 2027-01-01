package sportrent.rental.model;

import java.time.LocalDate;

public class ReturnRecord {

    private String returnId;
    private String rentalId;
    private LocalDate returnDate;
    private int overdueDays;
    private double lateFee;

    // Constructor
    public ReturnRecord(String returnId, String rentalId,
                        LocalDate returnDate, int overdueDays,
                        double lateFee) {

        this.returnId = returnId;
        this.rentalId = rentalId;
        this.returnDate = returnDate;
        this.overdueDays = overdueDays;
        this.lateFee = lateFee;
    }

    // Getters
    public String getReturnId() {
        return returnId;
    }

    public String getRentalId() {
        return rentalId;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public int getOverdueDays() {
        return overdueDays;
    }

    public double getLateFee() {
        return lateFee;
    }

    // Setters
    public void setReturnId(String returnId) {
        this.returnId = returnId;
    }

    public void setRentalId(String rentalId) {
        this.rentalId = rentalId;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public void setOverdueDays(int overdueDays) {
        this.overdueDays = overdueDays;
    }

    public void setLateFee(double lateFee) {
        this.lateFee = lateFee;
    }
}