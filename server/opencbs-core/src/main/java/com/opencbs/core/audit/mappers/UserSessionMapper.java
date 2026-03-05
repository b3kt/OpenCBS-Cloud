package com.opencbs.core.audit.mappers;

import com.opencbs.core.audit.dto.AuditUserSessionsDto;
import com.opencbs.core.domain.User;
import com.opencbs.core.domain.UserSession;
import com.opencbs.core.services.UserService;
import lombok.RequiredArgsConstructor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

@Mapper(componentModel = "spring")
@RequiredArgsConstructor
public abstract class UserSessionMapper {

    @Autowired
    protected UserService userService;

    @Mapping(target = "username", source = "userName", qualifiedByName = "mapUserNameToFullName")
    @Mapping(target = "dateTime", source = "lastEntryTime")
    public abstract AuditUserSessionsDto mapToAuditDto(UserSession userSession);

    @Named("mapUserNameToFullName")
    protected String mapUserNameToFullName(String userName) {
        Optional<User> optionalUser = userService.findByUsername(userName);
        return optionalUser.map(User::getFullName).orElse(userName);
    }
}