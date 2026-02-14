package com.resources.reservations.repository;

import com.resources.reservations.model.Reservation;
import com.resources.reservations.model.Resource;
import io.micrometer.common.lang.NonNull;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface ReservationRepo extends JpaRepository<Reservation , UUID> {

    @Query("""
        SELECT COUNT(r) > 0 FROM Reservation r
        WHERE r.resource.id = :resourceId
        AND r.startTime < :endTime
        AND r.endTime > :startTime
    """)
    boolean existOverlappingReservation (@Param("resourceId")@NonNull UUID resourceId ,@Param("startTime") @NonNull LocalDateTime startTime ,@Param("endTime") @NonNull LocalDateTime endTime) ;

    @Query("""
            SELECT r.resource FROM Reservation AS r
            WHERE r.startTime < :endTime
            AND r.endTime > :startTime
            """)
    List<Resource> availableResources(
            @Param("startTime") @NonNull LocalDateTime startTime ,
            @Param("endTime") @NonNull LocalDateTime endTime
    ) ;


    }
