package org.route.dto.rider;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.route.enums.VehicleType;
@Getter
@Setter
@NoArgsConstructor
public class RiderRequest {
    private VehicleType vehicleType;
    @NotBlank
    @NotNull
    private String username;
    @NotBlank
    @NotNull
    private String password;
    @NotBlank
    @NotNull
    @Email
    private String email;

}
