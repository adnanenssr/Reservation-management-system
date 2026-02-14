package com.resources.reservations.controller;

import com.resources.reservations.dto.ReservationDTO;
import com.resources.reservations.service.ReservationCrud;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/reservation")
public class ReservationController {
    ReservationCrud reservationCrud ;

    public ReservationController(ReservationCrud reservationCrud) {
        this.reservationCrud = reservationCrud;
    }

    @PostMapping
    public ResponseEntity<ReservationDTO> createReservation (@RequestBody ReservationDTO dto){
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(reservationCrud.createReservation(dto)) ;
    }

    @DeleteMapping("/{id}")
    public void deleteReservation (@PathVariable UUID id){
        System.out.println("we are here") ;
         reservationCrud.deleteReservation(id);
    }
}
