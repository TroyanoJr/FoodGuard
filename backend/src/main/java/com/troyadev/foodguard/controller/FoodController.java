package com.troyadev.foodguard.controller;
import java.time.YearMonth;
import java.util.List;
import com.troyadev.foodguard.domain.FoodTypes.*;
import com.troyadev.foodguard.dto.FoodDtos.*;
import com.troyadev.foodguard.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api")
public class FoodController {
    private final FoodService service;
    public FoodController(FoodService service){this.service=service;}
    private long owner(Jwt jwt){
        try {long id=Long.parseLong(jwt.getSubject());if(id<=0)throw new NumberFormatException();return id;}
        catch(RuntimeException e){throw new ApiException(HttpStatus.UNAUTHORIZED,"UNAUTHORIZED","Invalid token subject");}
    }
    private YearMonth month(String value){
        if(value==null)return null;
        try {if(!value.matches("[0-9]{4}-(0[1-9]|1[0-2])"))throw new IllegalArgumentException();var m=YearMonth.parse(value);if(m.getYear()<1900||m.getYear()>9999)throw new IllegalArgumentException();return m;}
        catch(RuntimeException e){throw ApiException.bad("INVALID_MONTH","Use yyyy-MM");}
    }
    @GetMapping("/foods") public List<FoodView> list(@AuthenticationPrincipal Jwt jwt,
        @RequestParam(required=false) String q,@RequestParam(required=false) Category category,
        @RequestParam(required=false) Storage storageLocation,@RequestParam(required=false) Expiry expiryStatus){
        return service.inventory(owner(jwt),q,category,storageLocation,expiryStatus);
    }
    @PostMapping("/foods") @ResponseStatus(HttpStatus.CREATED)
    public FoodView create(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody FoodInput input){return service.create(owner(jwt),input);}
    @GetMapping("/foods/{id}") public FoodView get(@AuthenticationPrincipal Jwt jwt,@PathVariable long id){return service.get(owner(jwt),id);}
    @PutMapping("/foods/{id}") public FoodView update(@AuthenticationPrincipal Jwt jwt,@PathVariable long id,@Valid @RequestBody FoodInput input){return service.update(owner(jwt),id,input);}
    @DeleteMapping("/foods/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt,@PathVariable long id){service.delete(owner(jwt),id);}
    @PatchMapping("/foods/{id}/status") public FoodView complete(@AuthenticationPrincipal Jwt jwt,@PathVariable long id,@Valid @RequestBody StatusInput input){return service.complete(owner(jwt),id,input.status());}
    @GetMapping("/dashboard") public Dashboard dashboard(@AuthenticationPrincipal Jwt jwt){return service.dashboard(owner(jwt));}
    @GetMapping("/history") public List<FoodView> history(@AuthenticationPrincipal Jwt jwt,@RequestParam(required=false) String month,@RequestParam(required=false) Status status){return service.history(owner(jwt),month(month),status);}
    @GetMapping("/statistics") public Statistics statistics(@AuthenticationPrincipal Jwt jwt,@RequestParam(required=false) String month){return service.statistics(owner(jwt),month(month));}
}
