package com.troyadev.foodguard.dto;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import jakarta.validation.constraints.*;
import com.troyadev.foodguard.domain.FoodTypes.*;
public final class FoodDtos {
    private FoodDtos() {}
    public record FoodInput(@NotBlank @Size(max=100) String name, @NotNull Category category,
        @NotNull Storage storageLocation, @NotNull @DecimalMin("0.001") @Digits(integer=9,fraction=3) BigDecimal quantity,
        @NotNull Unit unit, @NotNull @DecimalMin("0.00") @Digits(integer=9,fraction=2) BigDecimal purchasePrice,
        @NotNull LocalDate purchaseDate, @NotNull LocalDate expirationDate) {}
    public record StatusInput(@NotNull Status status) {}
    public record FoodView(Long id,String name,Category category,Storage storageLocation,BigDecimal quantity,Unit unit,
        BigDecimal purchasePrice,LocalDate purchaseDate,LocalDate expirationDate,Status status,
        Instant completedAt,long daysLeft,Expiry expiryStatus) {}
    public record Week(int week,LocalDate startDate,LocalDate endDate,long consumedCount,long wastedCount) {}
    public record CategoryWaste(Category category,long wastedCount,BigDecimal loss,BigDecimal percentage) {}
    public record Statistics(String month,long consumedCount,long wastedCount,BigDecimal utilizationRate,
        BigDecimal totalLoss,List<Week> weeklyTrend,List<CategoryWaste> wasteByCategory) {}
    public record Dashboard(String username,LocalDate today,long activeCount,long validCount,long soonCount,long todayCount,long expiredCount,
        List<FoodView> recommendations,List<FoodView> expiredFoods,long consumedCount,long wastedCount,BigDecimal utilizationRate) {}
}
