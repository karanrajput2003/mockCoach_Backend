
package com.ai_project.mockCoach.session_module.mapper;

import com.ai_project.mockCoach.session_module.entity.SessionEntity;
import com.ai_project.mockCoach.session_module.dto.request.CreateSessionRequest;
import com.ai_project.mockCoach.session_module.dto.request.UpdateSessionRequest;
import com.ai_project.mockCoach.session_module.dto.response.SessionResponse;
import com.ai_project.mockCoach.session_module.enums.SessionStatus;

import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface SessionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userEntity", ignore = true)
    @Mapping(target = "status", constant = "CREATED")
    @Mapping(target = "questionPlan", ignore = true)
    @Mapping(target = "planVersion", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    SessionEntity toEntity(CreateSessionRequest request);

    SessionResponse toResponse(SessionEntity entity);

    @BeanMapping(nullValuePropertyMappingStrategy =
            NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userEntity", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "questionPlan", ignore = true)
    @Mapping(target = "planVersion", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(
            UpdateSessionRequest request,
            @MappingTarget SessionEntity entity
    );
}
