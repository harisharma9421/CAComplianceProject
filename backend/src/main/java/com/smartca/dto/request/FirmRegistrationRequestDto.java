package com.smartca.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FirmRegistrationRequestDto {

    @NotBlank
    @Size(max = 200)
    private String firmName;

    @NotBlank
    @Email
    @Size(max = 150)
    private String firmEmail;

    @Size(max = 20)
    private String firmPhone;

    @NotBlank
    @Size(max = 200)
    private String adminFullName;

    @NotBlank
    @Email
    @Size(max = 150)
    private String adminEmail;

    @NotBlank
    @Size(min = 8, max = 100)
    private String adminPassword;

    @Size(max = 100)
    private String registrationNumber;

    @Size(max = 50)
    private String gstNumber;

    @Size(max = 500)
    private String address;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String state;

    @Size(max = 100)
    private String country;

    @Size(max = 20)
    private String postalCode;

    @Size(max = 200)
    private String website;
}
