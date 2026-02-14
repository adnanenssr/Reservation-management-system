package com.resources.reservations.controller;

import com.resources.reservations.dto.ResourceDTO;
import com.resources.reservations.service.ResourceCrud;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/resource")
public class ResourceController {
    ResourceCrud resourceCrud ;

    public ResourceController(ResourceCrud resourceCrud) {
        this.resourceCrud = resourceCrud;
    }

    @PostMapping
    public ResponseEntity<ResourceDTO> createResource(@RequestBody ResourceDTO dto){
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resourceCrud.createResource(dto)) ;
    }

    @GetMapping
    public ResponseEntity<List<UUID>> getAvailableResources (@RequestParam("startTime")LocalDateTime startTime, @RequestParam("endTime") LocalDateTime endTime){
        return ResponseEntity.ok(resourceCrud.getAvailableResources(startTime , endTime)) ;
    }

}
