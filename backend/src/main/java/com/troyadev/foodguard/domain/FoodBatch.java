package com.troyadev.foodguard.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import com.troyadev.foodguard.domain.FoodTypes.*;
import com.troyadev.foodguard.dto.FoodDtos.FoodInput;

@Entity @Table(name="food_batches", indexes={@Index(name="idx_food_owner_status",columnList="user_id,status"), @Index(name="idx_food_owner_completed",columnList="user_id,completed_at")})
public class FoodBatch {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Version private Long version;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="user_id",nullable=false) private UserAccount owner;
    @Column(nullable=false,length=100) private String name;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=24) private Category category;
    @Enumerated(EnumType.STRING) @Column(name="storage_location",nullable=false,length=24) private Storage storageLocation;
    @Column(nullable=false,precision=12,scale=3) private BigDecimal quantity;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=24) private Unit unit;
    @Column(name="purchase_price",nullable=false,precision=11,scale=2) private BigDecimal purchasePrice;
    @Column(name="purchase_date",nullable=false) private LocalDate purchaseDate;
    @Column(name="expiration_date",nullable=false) private LocalDate expirationDate;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=16) private Status status=Status.ACTIVE;
    @Column(name="completed_at") private Instant completedAt;
    protected FoodBatch() {}
    public FoodBatch(UserAccount owner, FoodInput input) {this.owner=owner; update(input);}
    public void update(FoodInput input) {
        name=input.name().strip();category=input.category();storageLocation=input.storageLocation();quantity=input.quantity();
        unit=input.unit();purchasePrice=input.purchasePrice();purchaseDate=input.purchaseDate();expirationDate=input.expirationDate();
    }
    public void complete(Status next, Instant at) {status=next;completedAt=at;}
    public Long getId(){return id;}
    public String getName(){return name;}
    public Category getCategory(){return category;}
    public Storage getStorageLocation(){return storageLocation;}
    public BigDecimal getQuantity(){return quantity;}
    public Unit getUnit(){return unit;}
    public BigDecimal getPurchasePrice(){return purchasePrice;}
    public LocalDate getPurchaseDate(){return purchaseDate;}
    public LocalDate getExpirationDate(){return expirationDate;}
    public Status getStatus(){return status;}
    public Instant getCompletedAt(){return completedAt;}
}
