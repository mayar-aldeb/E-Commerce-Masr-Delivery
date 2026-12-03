package org.route.dto.customer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.route.model.Coordinates;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddressRequest {
    private String district;
    private String details;
    private Coordinates coordinates;

    public AddressRequest(String district, String details) {
        this.district = district;
        this.details = details;
    }
}
