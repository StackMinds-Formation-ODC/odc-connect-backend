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
public class UserResponseDTO {
    private Long id;
    private String phone;
    private String email;
    private AccountStatusEnum status;
    private LocalDateTime createdAt;
    private LocalDateTime validatedAt;
    private String validationComment;
    private Long validatedById;
}
