package sportrent.rental.model;

import java.time.LocalDate;

public class Rental {

    private String rentalId;
    private String studentId;
    private String equipmentId;
    private int duration;
    private LocalDate rentalDate;
    private LocalDate dueDate;
    private double rentalFee;
    private String status;

    // Constructor
    public Rental(String rentalId, String studentId,
                  String equipmentId, int duration,
                  LocalDate rentalDate, LocalDate dueDate,
                  double rentalFee, String status) {

        this.rentalId = rentalId;
        this.studentId = studentId;
        this.equipmentId = equipmentId;
        this.duration = duration;
        this.rentalDate = rentalDate;
        this.dueDate = dueDate;
        this.rentalFee = rentalFee;
        this.status = status;
    }

    // Getters
    public String getRentalId() {
        return rentalId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public int getDuration() {
        return duration;
    }

    public LocalDate getRentalDate() {
        return rentalDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public double getRentalFee() {
        return rentalFee;
    }

    public String getStatus() {
        return status;
    }

    // Setters
    public void setRentalId(String rentalId) {
        this.rentalId = rentalId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public void setEquipmentId(String equipmentId) {
        this.equipmentId = equipmentId;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void setRentalDate(LocalDate rentalDate) {
        this.rentalDate = rentalDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public void setRentalFee(double rentalFee) {
        this.rentalFee = rentalFee;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}