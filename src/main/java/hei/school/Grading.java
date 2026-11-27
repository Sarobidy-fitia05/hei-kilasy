package hei.school;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Seul endroit où la note sur 20 est calculée, pénalité de retard comprise.
 * Utilisé par la correction, le relevé de notes et l'export CSV.
 *
 * Pénalité : -10 % par jour de retard entamé, plafonnée à -50 %.
 * Une soumission est à l'heure jusqu'à la fin du jour d'échéance.
 */
public final class Grading {

    static final int PENALTY_PERCENT_PER_DAY = 10;
    static final int MAX_PENALTY_PERCENT = 50;

    private static final BigDecimal TWENTY = new BigDecimal("20");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private Grading() {
    }

    /** En retard si rendue après le jour d'échéance (règle déjà existante). */
    public static boolean isLate(LocalDate deadline, LocalDateTime submittedAt) {
                return deadline != null && submittedAt.toLocalDate().isAfter(deadline);
    }

    /** Nombre de jours de retard entamés, comptés depuis minuit à la fin du jour d'échéance. */
    public static long daysLate(LocalDate deadline, LocalDateTime submittedAt) {
        if (!isLate(deadline, submittedAt)) {
            return 0;
        }
        LocalDateTime endOfDeadline = deadline.plusDays(1).atStartOfDay();
        return Duration.between(endOfDeadline, submittedAt).toDays() + 1;
    }

    public static int penaltyPercent(LocalDate deadline, LocalDateTime submittedAt) {
        long days = daysLate(deadline, submittedAt);
        return (int) Math.min(days * PENALTY_PERCENT_PER_DAY, MAX_PENALTY_PERCENT);
    }

    /** Note sur 20, pénalité appliquée, arrondie au dixième, jamais négative. */
    public static BigDecimal grade(BigDecimal rawPoints, BigDecimal maxPoints, LocalDate deadline, LocalDateTime submittedAt) {
        BigDecimal remaining = HUNDRED.subtract(BigDecimal.valueOf(penaltyPercent(deadline, submittedAt)));
        BigDecimal grade = rawPoints.multiply(TWENTY).multiply(remaining)
                .divide(maxPoints.multiply(HUNDRED), 1, RoundingMode.HALF_UP);
        return grade.signum() < 0 ? BigDecimal.ZERO.setScale(1) : grade;
    }

    public static BigDecimal grade(double rawPoints, double maxPoints, LocalDate deadline, LocalDateTime submittedAt) {
        return grade(BigDecimal.valueOf(rawPoints), BigDecimal.valueOf(maxPoints), deadline, submittedAt);
    }
}