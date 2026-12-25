package com.troyadev.foodguard;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import com.troyadev.foodguard.domain.*;
import com.troyadev.foodguard.domain.FoodTypes.*;
import com.troyadev.foodguard.dto.FoodDtos.FoodInput;
import com.troyadev.foodguard.service.StatisticsCalculator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class FoodRulesTest {
    private static final ZoneId ZONE=ZoneId.of("Asia/Shanghai");
    @Test void expiryBoundaries(){
        LocalDate today=LocalDate.of(2026,12,25);
        assertEquals(-1,FoodTypes.daysLeft(today.minusDays(1),today));
        assertEquals(Expiry.EXPIRED,FoodTypes.classify(-1));assertEquals(Expiry.TODAY,FoodTypes.classify(0));
        assertEquals(Expiry.SOON,FoodTypes.classify(1));assertEquals(Expiry.SOON,FoodTypes.classify(3));assertEquals(Expiry.VALID,FoodTypes.classify(4));
    }
    private FoodBatch batch(Category category,String price,Status status,LocalDate day){
        var f=new FoodBatch(new UserAccount("test","unused",Instant.EPOCH),new FoodInput("test",category,Storage.REFRIGERATED,BigDecimal.ONE,Unit.BOX,new BigDecimal(price),day.minusDays(2),day));
        if(status!=Status.ACTIVE)f.complete(status,day.atTime(12,0).atZone(ZONE).toInstant());return f;
    }
    @Test void monthlyStatisticsExactMoneyAndWholeMonth(){
        YearMonth m=YearMonth.of(2026,12);
        var result=StatisticsCalculator.calculate(m,List.of(batch(Category.DAIRY,"2.35",Status.CONSUMED,m.atDay(1)),batch(Category.FRUIT,"7.50",Status.WASTED,m.atDay(7)),batch(Category.FRUIT,"0.10",Status.WASTED,m.atDay(31)),batch(Category.MEAT,"100.00",Status.WASTED,m.minusMonths(1).atEndOfMonth()),batch(Category.MEAT,"50.00",Status.ACTIVE,m.atDay(1))),ZONE);
        assertEquals(1,result.consumedCount());assertEquals(2,result.wastedCount());assertEquals(new BigDecimal("7.60"),result.totalLoss());assertEquals(new BigDecimal("33.3"),result.utilizationRate());
        assertEquals(5,result.weeklyTrend().size());assertEquals(m.atEndOfMonth(),result.weeklyTrend().get(4).endDate());assertEquals(1,result.weeklyTrend().get(4).wastedCount());assertEquals(new BigDecimal("100.0"),result.wasteByCategory().get(0).percentage());
    }
    @Test void noDataDiffersFromZeroUtilizationAndZeroCost(){
        YearMonth m=YearMonth.of(2028,2);
        var empty=StatisticsCalculator.calculate(m,List.of(),ZONE);
        assertNull(empty.utilizationRate());assertEquals(new BigDecimal("0.00"),empty.totalLoss());assertEquals(m.atEndOfMonth(),empty.weeklyTrend().get(4).endDate());
        var zero=StatisticsCalculator.calculate(m,List.of(batch(Category.OTHER,"0.00",Status.WASTED,m.atDay(29))),ZONE);
        assertEquals(new BigDecimal("0.0"),zero.utilizationRate());assertNull(zero.wasteByCategory().get(0).percentage());
    }
}
