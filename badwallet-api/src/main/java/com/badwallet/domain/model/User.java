package com.badwallet.domain.model;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(
            name = "phone_number",
            nullable = false,
            unique = true
    )
    private String phoneNumber;

    @Column(name = "profile_picture_url")
    private String profilePictureUrl;

    protected User() {
        // Constructeur obligatoire pour JPA
    }

    public User(
            Long id,
            String email,
            String phoneNumber,
            String profilePictureUrl
    ) {
        this.id = id;
        this.email = requireText(
                email,
                "L'email est obligatoire."
        );
        this.phoneNumber = requireText(
                phoneNumber,
                "Le numéro de téléphone est obligatoire."
        );
        this.profilePictureUrl = profilePictureUrl;
    }

    public static User create(
            String email,
            String phoneNumber
    ) {
        return new User(
                null,
                email,
                phoneNumber,
                null
        );
    }

    public void updateProfilePicture(String profilePictureUrl) {
        this.profilePictureUrl = requireText(
                profilePictureUrl,
                "L'URL de la photo est obligatoire."
        );
    }

    private static String requireText(
            String value,
            String message
    ) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }

        return value.trim();
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof User other)) {
            return false;
        }

        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}