package org.route.dto.restaurant;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.route.dto.customer.AddressRequest;
import org.route.model.Address;

@Getter
@Setter
@NoArgsConstructor
public class RestaurantRequest {
    @NotBlank
    private String username;
    @NotBlank(message = "you have to inter district.")
    private AddressRequest address;
    @Positive
    @Max(5)
    private double rate;
    @NotBlank
    @NotNull
    private String password;
    @Email
    @NotBlank
    @NotNull
    private String email;

}
