package org.route.mapper;

import org.mapstruct.Mapper;
import org.route.dto.customer.AddressRequest;
import org.route.dto.customer.AddressResponse;
import org.route.dto.customer.CustomerRequest;
import org.route.model.Address;

@Mapper(componentModel = "spring")
public interface AddressMapper {
    Address maptoAddress(AddressRequest addressRequest);
    AddressResponse mapToAddressRequest(Address address);
}
