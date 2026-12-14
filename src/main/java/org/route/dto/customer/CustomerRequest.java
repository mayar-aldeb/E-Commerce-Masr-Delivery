package org.route.dto.customer;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.route.model.Address;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class CustomerRequest {
    @NotBlank
    private String username;
    @Pattern(regexp = "01[0125]\\d{8}",message = "invalid phone number.")
    private String phone;
    private AddressRequest address;
    @Positive
    private BigDecimal balance;
    @NotBlank
    @NotNull
    private String password;
    @NotBlank
    @NotNull
    @Email
    private String email;
}
