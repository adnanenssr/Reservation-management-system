package com.resources.reservations;

import com.resources.reservations.dto.ResourceDTO;
import com.resources.reservations.model.Resource;
import com.resources.reservations.repository.ReservationRepo;
import com.resources.reservations.repository.ResourceRepo;
import com.resources.reservations.service.ResourceCrud;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResourceCrudTest {

    @Mock
    private ResourceRepo resourceRepo;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private ReservationRepo reservationRepo;

    @InjectMocks
    private ResourceCrud resourceCrud;

    private ResourceDTO resourceDTO;
    private Resource resource;
    private Resource savedResource;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @BeforeEach
    void setUp() {
        startTime = LocalDateTime.now().plusHours(1);
        endTime = LocalDateTime.now().plusHours(3);

        resourceDTO = new ResourceDTO();
        resourceDTO.setName("Conference Room");
        resourceDTO.setActive(true);

        resource = new Resource();
        resource.setName("Conference Room");

        savedResource = new Resource();
        savedResource.setId(UUID.randomUUID());
        savedResource.setName("Conference Room");
    }

    // ========== createResource() ==========

    @Test
    void createResource_ShouldSaveAndReturnDTO() {
        when(modelMapper.map(resourceDTO, Resource.class)).thenReturn(resource);
        when(resourceRepo.save(resource)).thenReturn(savedResource);
        when(modelMapper.map(savedResource, ResourceDTO.class)).thenReturn(resourceDTO);

        ResourceDTO result = resourceCrud.createResource(resourceDTO);

        assertNotNull(result);
        verify(resourceRepo).save(resource);
    }

    // ========== getAvailableResources() ==========

    @Test
    void getAvailableResources_WhenNoReservations_ShouldReturnAllActive() {
        Resource res1 = createResource(UUID.randomUUID());
        Resource res2 = createResource(UUID.randomUUID());

        when(reservationRepo.availableResources(startTime, endTime))
                .thenReturn(Collections.emptyList());
        when(resourceRepo.findByActiveTrue())
                .thenReturn(Arrays.asList(res1, res2));

        List<UUID> result = resourceCrud.getAvailableResources(startTime, endTime);

        assertEquals(2, result.size());
        verify(resourceRepo).findByActiveTrue();
    }

    @Test
    void getAvailableResources_WhenSomeReserved_ShouldExcludeThem() {
        UUID reservedId = UUID.randomUUID();
        UUID availableId = UUID.randomUUID();

        Resource reserved = createResource(reservedId);
        Resource available = createResource(availableId);

        when(reservationRepo.availableResources(startTime, endTime))
                .thenReturn(Arrays.asList(reserved));
        when(resourceRepo.findByActiveTrueAndIdNotIn(Arrays.asList(reservedId)))
                .thenReturn(Arrays.asList(available));

        List<UUID> result = resourceCrud.getAvailableResources(startTime, endTime);

        assertEquals(1, result.size());
        assertEquals(availableId, result.get(0));
        verify(resourceRepo).findByActiveTrueAndIdNotIn(Arrays.asList(reservedId));
    }

    private Resource createResource(UUID id) {
        Resource res = new Resource();
        res.setId(id);
        res.setActive(true);
        return res;
    }
}