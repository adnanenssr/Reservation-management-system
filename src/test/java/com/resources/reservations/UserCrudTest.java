package com.resources.reservations;

import com.resources.reservations.dto.UserDTO;
import com.resources.reservations.model.Utilisateur;
import com.resources.reservations.repository.UserRepo;
import com.resources.reservations.service.UserCrud;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserCrudTest {

    @Mock
    private UserRepo userRepo;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private UserCrud userCrud;

    private UserDTO userDTO;
    private Utilisateur utilisateur;
    private Utilisateur savedUtilisateur;

    @BeforeEach
    void setUp() {
        userDTO = new UserDTO();
        userDTO.setFirstname("John");
        userDTO.setLastname("Doe");

        utilisateur = new Utilisateur();
        utilisateur.setFirstname("John");
        utilisateur.setLastname("Doe");

        savedUtilisateur = new Utilisateur();
        savedUtilisateur.setId(UUID.randomUUID());
        savedUtilisateur.setFirstname("John");
        savedUtilisateur.setLastname("Doe");
    }

    @Test
    void createUser_ShouldSaveAndReturnDTO() {
        // Given
        when(modelMapper.map(userDTO, Utilisateur.class)).thenReturn(utilisateur);
        when(userRepo.save(utilisateur)).thenReturn(savedUtilisateur);
        when(modelMapper.map(savedUtilisateur, UserDTO.class)).thenReturn(userDTO);

        // When
        UserDTO result = userCrud.createUser(userDTO);

        // Then
        assertNotNull(result);
        assertEquals("John", result.getFirstname());
        assertEquals("Doe", result.getLastname());

        verify(modelMapper).map(userDTO, Utilisateur.class);
        verify(userRepo).save(utilisateur);
        verify(modelMapper).map(savedUtilisateur, UserDTO.class);
    }

    @Test
    void createUser_ShouldMapDTOToEntityBeforeSaving() {
        // Given
        when(modelMapper.map(userDTO, Utilisateur.class)).thenReturn(utilisateur);
        when(userRepo.save(utilisateur)).thenReturn(savedUtilisateur);
        when(modelMapper.map(savedUtilisateur, UserDTO.class)).thenReturn(userDTO);

        // When
        userCrud.createUser(userDTO);

        // Then - verify order
        var inOrder = inOrder(modelMapper, userRepo);
        inOrder.verify(modelMapper).map(userDTO, Utilisateur.class);
        inOrder.verify(userRepo).save(utilisateur);
        inOrder.verify(modelMapper).map(savedUtilisateur, UserDTO.class);
    }

    @Test
    void createUser_ShouldCallRepositorySaveOnce() {
        // Given
        when(modelMapper.map(userDTO, Utilisateur.class)).thenReturn(utilisateur);
        when(userRepo.save(utilisateur)).thenReturn(savedUtilisateur);
        when(modelMapper.map(savedUtilisateur, UserDTO.class)).thenReturn(userDTO);

        // When
        userCrud.createUser(userDTO);

        // Then
        verify(userRepo, times(1)).save(utilisateur);
    }
}