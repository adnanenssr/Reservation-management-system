package com.resources.reservations.controller;

import com.resources.reservations.dto.UserDTO;
import com.resources.reservations.service.UserCrud;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserCrud userCrud ;

    public UserController(UserCrud userCrud) {
        this.userCrud = userCrud;
    }

    public ResponseEntity<UserDTO> createUser(@RequestBody UserDTO dto){
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userCrud.createUser(dto));
    }

}
