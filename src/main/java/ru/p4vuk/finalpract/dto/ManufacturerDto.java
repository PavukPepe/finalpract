package ru.p4vuk.finalpract.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ManufacturerDto {
    private Long id;

    @NotBlank(message = "Manufacturer name is required")
    @Size(max = 100, message = "Manufacturer name must not exceed 100 characters")
    private String name;

    @Size(max = 100, message = "Country must not exceed 100 characters")
    private String country;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
}
