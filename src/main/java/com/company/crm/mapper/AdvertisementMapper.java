package com.company.crm.mapper;

import com.company.crm.dto.AdvertisementRequest;
import com.company.crm.dto.AdvertisementResponse;
import com.company.crm.entity.Advertisement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AdvertisementMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "startedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    Advertisement toEntity(AdvertisementRequest request);

    @Mapping(target = "createdById", source = "createdBy.id")
    @Mapping(target = "createdByName", expression = "java(advertisement.getCreatedBy().getFirstName() + \" \" + advertisement.getCreatedBy().getLastName())")
    AdvertisementResponse toResponse(Advertisement advertisement);
}
