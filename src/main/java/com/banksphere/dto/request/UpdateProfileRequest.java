package com.banksphere.dto.request;

import com.banksphere.entity.embeddable.Address;
import com.banksphere.enums.Gender;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {

    @Size(max = 50, message = "Le prénom ne peut pas dépasser 50 caractères")
    private String firstName;

    @Size(max = 50, message = "Le nom ne peut pas dépasser 50 caractères")
    private String lastName;

    @Pattern(regexp = "^[0-9]{9,15}$", message = "Le numéro de téléphone n'est pas valide")
    private String phoneNumber;

    @Email(message = "L'email n'est pas valide")
    @Size(max = 255, message = "L'email ne doit pas dépasser 255 caractères")
    private String email;

    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate birthDate;

    private Gender gender;

    @Size(max = 100, message = "La nationalité ne doit pas dépasser 100 caractères")
    private String nationality;

    private Address address;

    private String addressStreet;
    private String addressCity;
    private String addressCountry;
}