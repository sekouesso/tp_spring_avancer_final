package com.banksphere.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SystemSettingRequest {

    @NotBlank(message = "La clé du paramètre est obligatoire")
    private String settingKey;

    @NotBlank(message = "La valeur du paramètre est obligatoire")
    private String settingValue;

    private String description;

    private String category;
}