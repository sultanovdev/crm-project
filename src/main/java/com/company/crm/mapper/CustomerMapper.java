package com.company.crm.mapper;

import com.company.crm.dto.CustomerRequest;
import com.company.crm.dto.CustomerResponse;
import com.company.crm.entity.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CustomerMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "registeredAt", ignore = true)
    @Mapping(target = "registeredBy", ignore = true)
    @Mapping(target = "archived", ignore = true)
    Customer toEntity(CustomerRequest request);

    @Mapping(target = "registeredById", source = "registeredBy.id")
    @Mapping(target = "registeredByName", expression = "java(customer.getRegisteredBy().getFirstName() + \" \" + customer.getRegisteredBy().getLastName())")
    CustomerResponse toResponse(Customer customer);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "registeredAt", ignore = true)
    @Mapping(target = "registeredBy", ignore = true)
    @Mapping(target = "archived", ignore = true)
    void updateEntity(CustomerRequest request, @MappingTarget Customer customer);
}
