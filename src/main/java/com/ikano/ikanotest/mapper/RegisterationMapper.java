package com.ikano.ikanotest.mapper;


import com.ikano.ikanotest.api.dto.RegisterationResponseDto;
import com.ikano.ikanotest.domain.model.entity.registration.RegistrationSessionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface RegisterationMapper {

    @Mapping(source = "id", target = "registrationId")
    RegisterationResponseDto toDto(RegistrationSessionEntity entity);
}
