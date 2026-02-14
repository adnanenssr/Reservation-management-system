package com.resources.reservations.service;

import com.resources.reservations.dto.ResourceDTO;
import com.resources.reservations.model.Resource;
import com.resources.reservations.repository.ReservationRepo;
import com.resources.reservations.repository.ResourceRepo;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ResourceCrud {
    ResourceRepo resourceRepo ;
    ModelMapper modelMapper ;
    ReservationRepo reservationRepo ;


    public ResourceCrud(ReservationRepo reservationRepo ,ResourceRepo resourceRepo, ModelMapper modelMapper) {
        this.resourceRepo = resourceRepo;
        this.modelMapper = modelMapper;
        this.reservationRepo = reservationRepo ;
    }

    public ResourceDTO createResource(ResourceDTO dto){
        Resource resource = modelMapper.map(dto , Resource.class) ;
        Resource res = resourceRepo.save(resource) ;
        return modelMapper.map(res , ResourceDTO.class) ;
    }

    public List<UUID> getAvailableResources(LocalDateTime startTime , LocalDateTime endTime){
        System.out.println(startTime + " -- " + endTime);
        List<UUID> reservedIds = reservationRepo.availableResources(startTime , endTime).stream().map(Resource::getId).toList() ;
        if(reservedIds.isEmpty()) return resourceRepo.findByActiveTrue().stream().map(Resource::getId).toList() ;
        for(UUID id : reservedIds) System.out.println(id);
        return resourceRepo.findByActiveTrueAndIdNotIn(reservedIds).stream().map(Resource::getId).toList() ;
    }

}
