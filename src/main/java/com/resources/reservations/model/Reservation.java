package com.resources.reservations.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id ;
    @ManyToOne
    private Resource resource ;
    @ManyToOne
    private Utilisateur utilisateur;
    private LocalDateTime startTime ;
    private LocalDateTime endTime ;

    public Reservation() {
    }

    public Reservation(Resource resource, Utilisateur utilisateur, LocalDateTime startTime, LocalDateTime endTime) {
        this.resource = resource;
        this.utilisateur = utilisateur;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Resource getResource() {
        return resource;
    }

    public void setResource(Resource resource) {
        this.resource = resource;
    }

    public Utilisateur getUser() {
        return utilisateur;
    }

    public void setUser(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
}
