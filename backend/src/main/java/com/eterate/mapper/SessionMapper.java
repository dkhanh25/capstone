package com.eterate.mapper;

import com.eterate.common.dto.response.SessionResponse;
import com.eterate.common.entity.AccessSession;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface SessionMapper {

    @Mapping(target = "accountId", source = "account.id")
    @Mapping(target = "displayName", source = "account.displayName")
    @Mapping(target = "roles", source = "account.roles")
    SessionResponse toResponse(AccessSession session);
}
