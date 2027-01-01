package sportrent.reward.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public class RewardTransaction {

    // ==========================================
    // ATTRIBUTES
    // ==========================================

    private final String transactionId;
    private final String studentId;
    private final String studentName;
    private final String rentalId;
    private final String equipmentName;

    private final String transactionType;

    private final int points;

    private final BigDecimal discountAmount;

    private final String description;

    private final LocalDateTime transactionDate;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public RewardTransaction(

            String transactionId,
            String studentId,
            String studentName,
            String rentalId,
            String equipmentName,
            String transactionType,
            int points,
            BigDecimal discountAmount,
            String description,
            LocalDateTime transactionDate) {

        this.transactionId = transactionId;

        this.studentId = studentId;

        this.studentName = studentName;

        this.rentalId = rentalId;

        this.equipmentName = equipmentName;

        this.transactionType = transactionType;

        this.points = points;

        this.discountAmount =

                discountAmount == null

                ? BigDecimal.ZERO.setScale(2)

                : discountAmount.setScale(
                        2, RoundingMode.HALF_UP);

        this.description = description;

        this.transactionDate = transactionDate;
    }

    // ==========================================
    // GETTERS
    // ==========================================

    public String getTransactionId() {

        return transactionId;
    }

    public String getStudentId() {

        return studentId;
    }

    public String getStudentName() {

        return studentName;
    }

    public String getRentalId() {

        return rentalId;
    }

    public String getEquipmentName() {

        return equipmentName;
    }

    public String getTransactionType() {

        return transactionType;
    }

    public int getPoints() {

        return points;
    }

    public BigDecimal getDiscountAmount() {

        return discountAmount;
    }

    public String getDescription() {

        return description;
    }

    public LocalDateTime getTransactionDate() {

        return transactionDate;
    }

    // ==========================================
    // CHECK EARNED TRANSACTION
    // ==========================================

    public boolean isEarned() {

        return "Earned".equals(transactionType);
    }

    // ==========================================
    // CHECK REDEEMED TRANSACTION
    // ==========================================

    public boolean isRedeemed() {

        return "Redeemed".equals(transactionType);
    }

    // ==========================================
    // GET EARNED POINTS
    // ==========================================

    public int getEarnedPoints() {

        return isEarned() ? points : 0;
    }

    // ==========================================
    // GET REDEEMED POINTS
    // ==========================================

    public int getRedeemedPoints() {

        return isRedeemed()
                ? Math.abs(points)
                : 0;
    }

    // ==========================================
    // DISPLAY POINTS
    // ==========================================

    public String getFormattedPoints() {

        if (points > 0) {

            return "+" + points;
        }

        return String.valueOf(points);
    }

    // ==========================================
    // DISPLAY DISCOUNT
    // ==========================================

    public String getFormattedDiscount() {

        return "RM " + discountAmount.toPlainString();
    }

    // ==========================================
    // STRING REPRESENTATION
    // ==========================================

    @Override
    public String toString() {

        return transactionId

                + " | "

                + transactionType

                + " | "

                + getFormattedPoints()

                + " points";
    }
}