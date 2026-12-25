package com.troyadev.foodguard.domain;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
public final class FoodTypes {
    private FoodTypes() {}
    public enum Category { FRUIT, VEGETABLE, MEAT, SEAFOOD, DAIRY, EGGS, GRAIN, BEVERAGE, OTHER }
    public enum Storage { REFRIGERATED, FROZEN, ROOM_TEMPERATURE }
    public enum Unit { PIECE, BOX, BAG, BOTTLE, GRAM, KILOGRAM, MILLILITER, LITER, PACK, OTHER }
    public enum Status { ACTIVE, CONSUMED, WASTED }
    public enum Expiry { VALID, SOON, TODAY, EXPIRED }
    public static long daysLeft(LocalDate expiry, LocalDate today) {return ChronoUnit.DAYS.between(today, expiry);}
    public static Expiry classify(long days) {
        if(days < 0) return Expiry.EXPIRED;
        if(days == 0) return Expiry.TODAY;
        return days <= 3 ? Expiry.SOON : Expiry.VALID;
    }
}
