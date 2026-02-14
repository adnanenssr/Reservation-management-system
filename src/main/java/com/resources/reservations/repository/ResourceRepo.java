package com.resources.reservations.repository;

import com.resources.reservations.model.Resource;
import io.micrometer.common.lang.NonNull;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface ResourceRepo extends JpaRepository<Resource , UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Resource AS r WHERE r.id = :id")
    Optional<Resource> findWithLock (@Param("id") @NonNull UUID id) ;

    List<Resource> findByActiveTrueAndIdNotIn(List<UUID> ids);
    List<Resource> findByActiveTrue() ;
}
