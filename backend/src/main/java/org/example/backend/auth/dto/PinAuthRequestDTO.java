package org.example.backend.auth.dto;


import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PinAuthRequestDTO {

    @NotNull(message = "phone Number is required")
    private String phone;

    @NotNull(message = "Pin is required")
    private String pin;
}
