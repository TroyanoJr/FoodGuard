package com.troyadev.foodguard.service;
import java.time.*;
import java.util.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import com.troyadev.foodguard.domain.FoodBatch;
import com.troyadev.foodguard.domain.FoodTypes;
import com.troyadev.foodguard.domain.FoodTypes.*;
import com.troyadev.foodguard.dto.FoodDtos.*;
import com.troyadev.foodguard.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @Transactional(readOnly=true)
public class FoodService {
    private final FoodBatchRepository foods;
    private final UserAccountRepository users;
    private final Clock clock;
    public FoodService(FoodBatchRepository foods,UserAccountRepository users,Clock clock){this.foods=foods;this.users=users;this.clock=clock;}
    private LocalDate today(){return LocalDate.now(clock);}
    private FoodBatch owned(long owner,long id){return foods.findByIdAndOwner_Id(id,owner)
        .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"FOOD_NOT_FOUND","Food batch not found"));}
    private void requireActive(FoodBatch f){if(f.getStatus()!=Status.ACTIVE)throw ApiException.conflict("BATCH_COMPLETED","Completed batches cannot be modified");}
    private void validate(FoodInput input,LocalDate today){
        if(input.name().strip().isEmpty())throw ApiException.bad("INVALID_NAME","Name is required");
        if(input.purchaseDate().isAfter(today))throw ApiException.bad("INVALID_DATES","Purchase date cannot be in the future");
        if(input.expirationDate().isBefore(input.purchaseDate()))throw ApiException.bad("INVALID_DATES","Expiration cannot precede purchase");
    }
    private FoodView view(FoodBatch f,LocalDate date){
        long days=FoodTypes.daysLeft(f.getExpirationDate(),date);
        return new FoodView(f.getId(),f.getName(),f.getCategory(),f.getStorageLocation(),f.getQuantity(),f.getUnit(),
            f.getPurchasePrice(),f.getPurchaseDate(),f.getExpirationDate(),f.getStatus(),f.getCompletedAt(),days,FoodTypes.classify(days));
    }
    private static final Comparator<FoodView> FEFO=Comparator.comparing((FoodView f)->f.expiryStatus()==Expiry.EXPIRED)
        .thenComparing(FoodView::expirationDate).thenComparing(FoodView::id);
    private List<FoodView> active(long owner,LocalDate date){return foods.findByOwner_IdAndStatus(owner,Status.ACTIVE).stream().map(f->view(f,date)).sorted(FEFO).toList();}
    public List<FoodView> inventory(long owner,String q,Category category,Storage storage,Expiry expiry){
        LocalDate date=today();String search=q==null?"":q.strip().toLowerCase(Locale.ROOT);
        return active(owner,date).stream().filter(f->f.name().toLowerCase(Locale.ROOT).contains(search))
            .filter(f->category==null||f.category()==category).filter(f->storage==null||f.storageLocation()==storage)
            .filter(f->expiry==null||f.expiryStatus()==expiry).toList();
    }
    public FoodView get(long owner,long id){return view(owned(owner,id),today());}
    @Transactional public FoodView create(long owner,FoodInput input){
        LocalDate date=today();validate(input,date);
        var user=users.findById(owner).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"UNAUTHORIZED","Account unavailable"));
        return view(foods.saveAndFlush(new FoodBatch(user,input)),date);
    }
    @Transactional public FoodView update(long owner,long id,FoodInput input){
        var f=owned(owner,id);requireActive(f);LocalDate date=today();validate(input,date);f.update(input);return view(foods.saveAndFlush(f),date);
    }
    @Transactional public void delete(long owner,long id){var f=owned(owner,id);requireActive(f);foods.delete(f);foods.flush();}
    @Transactional public FoodView complete(long owner,long id,Status next){
        var f=owned(owner,id);requireActive(f);
        if(next!=Status.CONSUMED&&next!=Status.WASTED)throw ApiException.bad("INVALID_STATUS","Choose CONSUMED or WASTED");
        Instant now=clock.instant();f.complete(next,now);return view(foods.saveAndFlush(f),LocalDate.ofInstant(now,clock.getZone()));
    }
    public List<FoodView> history(long owner,YearMonth month,Status status){
        if(status==Status.ACTIVE)throw ApiException.bad("INVALID_STATUS","History contains completed batches only");
        LocalDate date=today();
        return foods.findByOwner_IdAndStatusNotOrderByCompletedAtDescIdDesc(owner,Status.ACTIVE).stream()
            .filter(f->status==null||f.getStatus()==status)
            .filter(f->month==null||YearMonth.from(LocalDate.ofInstant(f.getCompletedAt(),clock.getZone())).equals(month))
            .map(f->view(f,date)).toList();
    }
    public Statistics statistics(long owner,YearMonth month){
        YearMonth selected=month==null?YearMonth.from(today()):month;
        Instant start=selected.atDay(1).atStartOfDay(clock.getZone()).toInstant();
        Instant end=selected.plusMonths(1).atDay(1).atStartOfDay(clock.getZone()).toInstant();
        var completed=foods.findByOwner_IdAndCompletedAtGreaterThanEqualAndCompletedAtLessThan(owner,start,end);
        return StatisticsCalculator.calculate(selected,completed,clock.getZone());
    }
    public Dashboard dashboard(long owner){
        LocalDate date=today();var list=active(owner,date);var monthly=statistics(owner,YearMonth.from(date));
        String username=users.findById(owner).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"UNAUTHORIZED","Account unavailable")).getUsername();
        return new Dashboard(username,date,list.size(),count(list,Expiry.VALID),count(list,Expiry.SOON),count(list,Expiry.TODAY),count(list,Expiry.EXPIRED),
            list.stream().filter(f->f.expiryStatus()!=Expiry.EXPIRED).limit(5).toList(),
            list.stream().filter(f->f.expiryStatus()==Expiry.EXPIRED).limit(5).toList(),monthly.consumedCount(),monthly.wastedCount(),monthly.utilizationRate());
    }
    private long count(List<FoodView> list,Expiry status){return list.stream().filter(f->f.expiryStatus()==status).count();}
}
