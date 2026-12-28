package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.PhoneNumbers;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantRequestDTO {

    @NotBlank(message = "Le téléphone est obligatoire")
    @Pattern(regexp = "^\\+?[0-9]{8,19}$", message = "Le téléphone n'est pas valide")
    private String phone;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "L'email n'est pas valide")
    @Size(max = 254, message = "L'email ne doit pas dépasser 254 caractères")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, max = 72, message = "Le mot de passe doit contenir entre 8 et 72 caractères")
    private String password;

    @Size(max = 50, message = "Le matricule ODC ne doit pas dépasser 50 caractères")
    private String odcRegistrationNumber;

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 100, message = "Le prénom ne doit pas dépasser 100 caractères")
    private String firstName;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    private String lastName;

    @Size(max = 2000, message = "La bio ne doit pas dépasser 2000 caractères")
    private String bio;

    @Size(max = 500, message = "L'adresse du CV ne doit pas dépasser 500 caractères")
    private String cvPdfUrl;

    /** Normalisé à la lecture : Jackson passe par le constructeur, pas par le setter. */
    public String getPhone() {
        return PhoneNumbers.normalize(phone);
    }

    /** Vide vaut absent : la contrainte d'unicité refuserait deux matricules vides. */
    public String getOdcRegistrationNumber() {
        return odcRegistrationNumber == null || odcRegistrationNumber.isBlank() ? null : odcRegistrationNumber;
    }
}
