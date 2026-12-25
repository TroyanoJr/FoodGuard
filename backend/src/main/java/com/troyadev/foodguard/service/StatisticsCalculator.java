package com.troyadev.foodguard.service;
import java.math.*;
import java.time.*;
import java.util.*;
import com.troyadev.foodguard.domain.FoodBatch;
import com.troyadev.foodguard.domain.FoodTypes.*;
import com.troyadev.foodguard.dto.FoodDtos.*;

public final class StatisticsCalculator {
    private StatisticsCalculator(){}
    private static BigDecimal money(BigDecimal value){return value.setScale(2,RoundingMode.UNNECESSARY);}
    public static BigDecimal percent(BigDecimal part,BigDecimal total){return total.signum()==0?null:part.multiply(BigDecimal.valueOf(100)).divide(total,1,RoundingMode.HALF_UP);}
    public static Statistics calculate(YearMonth month,List<FoodBatch> input,ZoneId zone){
        var list=input.stream().filter(f->f.getStatus()!=Status.ACTIVE&&f.getCompletedAt()!=null)
            .filter(f->YearMonth.from(LocalDate.ofInstant(f.getCompletedAt(),zone)).equals(month)).toList();
        long consumed=list.stream().filter(f->f.getStatus()==Status.CONSUMED).count();
        long wasted=list.stream().filter(f->f.getStatus()==Status.WASTED).count();
        BigDecimal loss=money(list.stream().filter(f->f.getStatus()==Status.WASTED).map(FoodBatch::getPurchasePrice).reduce(BigDecimal.ZERO,BigDecimal::add));
        List<Week> weeks=new ArrayList<>();
        for(int first=1,number=1;first<=month.lengthOfMonth();first+=7,number++){
            LocalDate start=month.atDay(first),end=month.atDay(Math.min(first+6,month.lengthOfMonth()));
            var inWeek=list.stream().filter(f->{LocalDate d=LocalDate.ofInstant(f.getCompletedAt(),zone);return !d.isBefore(start)&&!d.isAfter(end);}).toList();
            weeks.add(new Week(number,start,end,inWeek.stream().filter(f->f.getStatus()==Status.CONSUMED).count(),inWeek.stream().filter(f->f.getStatus()==Status.WASTED).count()));
        }
        List<CategoryWaste> categories=new ArrayList<>();
        for(Category category:Category.values()){
            var group=list.stream().filter(f->f.getStatus()==Status.WASTED&&f.getCategory()==category).toList();
            if(group.isEmpty())continue;
            BigDecimal amount=money(group.stream().map(FoodBatch::getPurchasePrice).reduce(BigDecimal.ZERO,BigDecimal::add));
            categories.add(new CategoryWaste(category,group.size(),amount,percent(amount,loss)));
        }
        categories.sort(Comparator.comparing(CategoryWaste::loss).reversed().thenComparing(c->c.category().name()));
        return new Statistics(month.toString(),consumed,wasted,percent(BigDecimal.valueOf(consumed),BigDecimal.valueOf(consumed+wasted)),loss,List.copyOf(weeks),List.copyOf(categories));
    }
}
