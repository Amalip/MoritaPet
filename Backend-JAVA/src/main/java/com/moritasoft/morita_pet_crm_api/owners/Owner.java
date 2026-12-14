package com.moritasoft.morita_pet_crm_api.owners;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "owners")
public class Owner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "phone_number", nullable = false, length = 30)
    private String phoneNumber;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "last_visited")
    private Instant lastVisited;

    protected Owner() {
        // Constructor vacío obligatorio para que Hibernate pueda instanciar la clase
    }

    public Owner(String fullName, String phoneNumber, String email, String notes, Instant lastVisited) {
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.notes = notes;
        this.lastVisited = lastVisited;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }

    public static Owner fromWhatsApp(String fullName, String phoneNumber) {
        return new Owner(fullName, phoneNumber, null, null, null);
    }

    public static Owner fromClinicVisit(String fullName, String phoneNumber, String email, String notes) {
        return new Owner(fullName, phoneNumber, email, notes, Instant.now());
    }

    public void markVisited(Instant visitDate) {
        this.lastVisited = visitDate;
    }

    public void update(String fullName, String phoneNumber, String email, String notes) {
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.notes = notes;
        this.lastVisited = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getNotes() {
        return notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getLastVisited() {
        return lastVisited;
    }

}
