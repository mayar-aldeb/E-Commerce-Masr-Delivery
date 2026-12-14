package org.route.mapper;

import org.mapstruct.Mapper;
import org.route.dto.UserRequest;
import org.route.model.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User mapToUser(UserRequest userRequest);
}
