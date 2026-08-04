package com.ikano.ikanotest.mapper;
import com.ikano.ikanotest.api.dto.CustomerDto;
import com.ikano.ikanotest.domain.model.entity.customer.CustomerEntity;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface CustomerMapper {
    CustomerDto toDto(CustomerEntity customerEntity);
}
