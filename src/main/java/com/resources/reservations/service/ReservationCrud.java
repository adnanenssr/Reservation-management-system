package com.resources.reservations.service;

import com.resources.reservations.dto.ReservationDTO;
import com.resources.reservations.model.Reservation;
import com.resources.reservations.model.Resource;
import com.resources.reservations.model.Utilisateur;
import com.resources.reservations.repository.ReservationRepo;
import com.resources.reservations.repository.ResourceRepo;
import com.resources.reservations.repository.UserRepo;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ReservationCrud {
    ReservationRepo reservationRepo ;
    ModelMapper modelMapper ;
    ResourceRepo resourceRepo ;
    UserRepo userRepo ;

    public ReservationCrud(ResourceRepo resourceRepo , UserRepo userRepo ,ReservationRepo reservationRepo, ModelMapper modelMapper) {
        this.reservationRepo = reservationRepo;
        this.modelMapper = modelMapper;
        this.resourceRepo = resourceRepo ;
        this.userRepo = userRepo ;
    }

    public boolean verifyTime(LocalDateTime startTime , LocalDateTime endTime){
        return startTime.isBefore(endTime) ;
    }

    public boolean verifyResourceExist(UUID resourceId){
        return resourceRepo.existsById(resourceId) ;
    }


    @Transactional
    public ReservationDTO createReservation(ReservationDTO dto){

        Utilisateur utilisateur = userRepo.findById(dto.getUser()).orElseThrow(() -> new RuntimeException("this user does not exist")) ;
        if(!verifyTime(dto.getStartTime() , dto.getEndTime())) throw new RuntimeException("please choose a valid time range") ;
        Resource resource = resourceRepo.findWithLock(dto.getResource()).orElseThrow(() -> new RuntimeException("this resources does not exist"));
        if(reservationRepo.existOverlappingReservation(dto.getResource() , dto.getStartTime() , dto.getEndTime())) throw new RuntimeException("sorry , this resource is already reserved") ;

        Reservation reservation = new Reservation(resource , utilisateur, dto.getStartTime() , dto.getEndTime()) ;
        reservationRepo.save(reservation) ;

        return dto ;

    }


    public void deleteReservation(UUID id){

        reservationRepo.deleteById(id);

    }
}
