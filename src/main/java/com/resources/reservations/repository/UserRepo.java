package com.resources.reservations.repository;

import com.resources.reservations.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface UserRepo extends JpaRepository<Utilisateur, UUID> {

}
