package com.resources.reservations;

import com.resources.reservations.dto.ReservationDTO;
import com.resources.reservations.model.Reservation;
import com.resources.reservations.model.Resource;
import com.resources.reservations.model.Utilisateur;
import com.resources.reservations.repository.ReservationRepo;
import com.resources.reservations.repository.ResourceRepo;
import com.resources.reservations.repository.UserRepo;
import com.resources.reservations.service.ReservationCrud;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReservationCrudTest {

    @Mock
    private ReservationRepo reservationRepo;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private ResourceRepo resourceRepo;

    @Mock
    private UserRepo userRepo;

    @InjectMocks
    private ReservationCrud reservationCrud;

    private UUID resourceId;
    private UUID userId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private ReservationDTO reservationDTO;
    private Resource resource;
    private Utilisateur utilisateur;

    @BeforeEach
    void setUp() {
        resourceId = UUID.randomUUID();
        userId = UUID.randomUUID();
        startTime = LocalDateTime.now().plusHours(1);
        endTime = LocalDateTime.now().plusHours(3);

        reservationDTO = new ReservationDTO();
        reservationDTO.setResource(resourceId);
        reservationDTO.setUser(userId);
        reservationDTO.setStartTime(startTime);
        reservationDTO.setEndTime(endTime);

        resource = new Resource();
        resource.setId(resourceId);
        resource.setActive(true);

        utilisateur = new Utilisateur();
        utilisateur.setId(userId);
    }




    @Test
    void createReservation_Success() {
        // Given
        when(userRepo.findById(userId)).thenReturn(Optional.of(utilisateur));
        when(resourceRepo.findWithLock(resourceId)).thenReturn(Optional.of(resource));
        when(reservationRepo.existOverlappingReservation(resourceId, startTime, endTime))
                .thenReturn(false);

        // When
        ReservationDTO result = reservationCrud.createReservation(reservationDTO);

        // Then
        assertNotNull(result);
        verify(reservationRepo).save(any(Reservation.class));
    }



    @Test
    void createReservation_UserNotFound_ThrowsException() {
        when(userRepo.findById(userId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                reservationCrud.createReservation(reservationDTO)
        );
        verify(reservationRepo, never()).save(any());
    }

    @Test
    void createReservation_InvalidTimeRange_ThrowsException() {
        reservationDTO.setStartTime(endTime);
        reservationDTO.setEndTime(startTime);
        when(userRepo.findById(userId)).thenReturn(Optional.of(utilisateur));

        assertThrows(RuntimeException.class, () ->
                reservationCrud.createReservation(reservationDTO)
        );
    }

    @Test
    void createReservation_ResourceNotFound_ThrowsException() {
        when(userRepo.findById(userId)).thenReturn(Optional.of(utilisateur));
        when(resourceRepo.findWithLock(resourceId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                reservationCrud.createReservation(reservationDTO)
        );
    }

    @Test
    void createReservation_ResourceAlreadyReserved_ThrowsException() {
        when(userRepo.findById(userId)).thenReturn(Optional.of(utilisateur));
        when(resourceRepo.findWithLock(resourceId)).thenReturn(Optional.of(resource));
        when(reservationRepo.existOverlappingReservation(resourceId, startTime, endTime))
                .thenReturn(true);

        assertThrows(RuntimeException.class, () ->
                reservationCrud.createReservation(reservationDTO)
        );
    }


    @Test
    void deleteReservation_Success() {
        UUID id = UUID.randomUUID();

        reservationCrud.deleteReservation(id);

        verify(reservationRepo).deleteById(id);
    }
}