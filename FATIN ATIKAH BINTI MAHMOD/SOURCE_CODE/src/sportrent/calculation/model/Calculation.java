package sportrent.calculation.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class Calculation {

    // ==========================================
    // ATTRIBUTES
    // ==========================================

    private final String rentalId;
    private final String studentId;
    private final String studentName;
    private final String equipmentName;

    private final int duration;

    private final LocalDate rentalDate;
    private final LocalDate dueDate;
    private final LocalDate returnDate;

    private final BigDecimal rentalFee;

    private final int overdueDays;

    private final BigDecimal lateFee;
    private final BigDecimal rewardDiscount;

    private final String status;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public Calculation(

            String rentalId,
            String studentId,
            String studentName,
            String equipmentName,
            int duration,
            LocalDate rentalDate,
            LocalDate dueDate,
            LocalDate returnDate,
            BigDecimal rentalFee,
            int overdueDays,
            BigDecimal lateFee,
            BigDecimal rewardDiscount,
            String status) {

        this.rentalId = rentalId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.equipmentName = equipmentName;

        this.duration = duration;

        this.rentalDate = rentalDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;

        this.rentalFee = normalizeMoney(rentalFee);

        this.overdueDays = Math.max(0, overdueDays);

        this.lateFee = normalizeMoney(lateFee);

        this.rewardDiscount =
                normalizeMoney(rewardDiscount);

        this.status = status;
    }

    // ==========================================
    // MONEY FORMATTING
    // ==========================================

    private BigDecimal normalizeMoney(
            BigDecimal amount) {

        if (amount == null) {

            return BigDecimal.ZERO.setScale(2);
        }

        return amount.setScale(
                2, RoundingMode.HALF_UP);
    }

    // ==========================================
    // GETTERS
    // ==========================================

    public String getRentalId() {

        return rentalId;
    }

    public String getStudentId() {

        return studentId;
    }

    public String getStudentName() {

        return studentName;
    }

    public String getEquipmentName() {

        return equipmentName;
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

    public LocalDate getReturnDate() {

        return returnDate;
    }

    public BigDecimal getRentalFee() {

        return rentalFee;
    }

    public int getOverdueDays() {

        return overdueDays;
    }

    public BigDecimal getLateFee() {

        return lateFee;
    }

    public BigDecimal getRewardDiscount() {

        return rewardDiscount;
    }

    public String getStatus() {

        return status;
    }

    // ==========================================
    // CALCULATE SUBTOTAL
    // ==========================================

    public BigDecimal getSubtotal() {

        return rentalFee.add(lateFee)
                .setScale(2, RoundingMode.HALF_UP);
    }

    // ==========================================
    // CALCULATE TOTAL PAYABLE
    // ==========================================

    public BigDecimal getTotalPayable() {

        if ("Rejected".equals(status)) {

            return BigDecimal.ZERO.setScale(2);
        }

        BigDecimal total = getSubtotal()
                .subtract(rewardDiscount);

        return total.max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
    }

    // ==========================================
    // CHECK OVERDUE STATUS
    // ==========================================

    public boolean isOverdue() {

        return "Approved".equals(status)
                && overdueDays > 0;
    }

    // ==========================================
    // CHECK FINAL CALCULATION
    // ==========================================

    public boolean isFinalized() {

        return "Returned".equals(status);
    }

    // ==========================================
    // CALCULATION STATUS
    // ==========================================

    public String getCalculationStatus() {

        if ("Rejected".equals(status)) {

            return "Not Applicable";
        }

        if ("Pending".equals(status)) {

            return "Estimated";
        }

        if ("Returned".equals(status)) {

            return "Finalized";
        }

        if (isOverdue()) {

            return "Overdue - Estimated";
        }

        if ("Approved".equals(status)) {

            return "Estimated";
        }

        return status;
    }
}