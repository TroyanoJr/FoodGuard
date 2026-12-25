package com.troyadev.foodguard.repository;
import java.util.List;
import java.util.Optional;
import java.time.Instant;
import com.troyadev.foodguard.domain.FoodBatch;
import com.troyadev.foodguard.domain.FoodTypes.Status;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FoodBatchRepository extends JpaRepository<FoodBatch,Long> {
    Optional<FoodBatch> findByIdAndOwner_Id(Long id, Long ownerId);
    List<FoodBatch> findByOwner_IdAndStatus(Long ownerId, Status status);
    List<FoodBatch> findByOwner_IdAndStatusNotOrderByCompletedAtDescIdDesc(Long ownerId, Status status);
    List<FoodBatch> findByOwner_IdAndCompletedAtGreaterThanEqualAndCompletedAtLessThan(Long ownerId, Instant start, Instant end);
}
