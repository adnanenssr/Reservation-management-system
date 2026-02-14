package com.resources.reservations.service;

import com.resources.reservations.dto.UserDTO;
import com.resources.reservations.model.Utilisateur;
import com.resources.reservations.repository.UserRepo;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
public class UserCrud {
    private final UserRepo userRepo ;
    private final ModelMapper modelMapper ;


    public UserCrud(UserRepo userRepo , ModelMapper modelMapper) {
        this.userRepo = userRepo;
        this.modelMapper = modelMapper ;
    }

    public UserDTO createUser(UserDTO dto){

        Utilisateur utilisateur = modelMapper.map(dto , Utilisateur.class) ;
            Utilisateur user =  userRepo.save(utilisateur) ;
            return modelMapper.map(user , UserDTO.class) ;
    }
}
