package org.route.dto.restaurant;

import jakarta.validation.constraints.NotBlank;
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
    private String name;
    @NotBlank(message = "you have to inter district.")
    private AddressRequest address;
    private double rate;

}
