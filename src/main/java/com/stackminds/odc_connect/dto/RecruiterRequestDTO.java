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

/**
 * Données de création ou de mise à jour d'un recruteur.
 * Le statut du compte et l'approbation ne sont pas choisis par le client.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RecruiterRequestDTO {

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

    @NotBlank(message = "Le nom de l'entreprise est obligatoire")
    @Size(max = 150, message = "Le nom de l'entreprise ne doit pas dépasser 150 caractères")
    private String companyName;

    @Size(max = 500, message = "L'adresse du logo ne doit pas dépasser 500 caractères")
    private String companyLogo;

    @Size(max = 100, message = "Le secteur ne doit pas dépasser 100 caractères")
    private String sector;

    @Size(max = 255, message = "Le site web ne doit pas dépasser 255 caractères")
    private String website;

    /** Normalisé à la lecture : Jackson passe par le constructeur, pas par le setter. */
    public String getPhone() {
        return PhoneNumbers.normalize(phone);
    }
}
