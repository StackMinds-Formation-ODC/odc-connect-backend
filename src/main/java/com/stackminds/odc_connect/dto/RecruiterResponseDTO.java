package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.AccountStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecruiterResponseDTO {
    private Long id;
    private String phone;
    private String email;
    private AccountStatusEnum status;
    private LocalDateTime createdAt;
    private String companyName;
    private String companyLogo;
    private String sector;
    private String website;
    private Boolean approved;
    private Boolean mustChangePassword;
    /** Seule Orange Digital Center publie des offres freelance. */
    private Boolean freelanceAllowed;
}
