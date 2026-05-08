package com.company.crm.mapper;

import com.company.crm.dto.AdvertisementRequest;
import com.company.crm.dto.AdvertisementResponse;
import com.company.crm.entity.Advertisement;
import com.company.crm.entity.Employee;
import com.company.crm.enums.AdType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-08T10:35:51+0500",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.8 (Oracle Corporation)"
)
@Component
public class AdvertisementMapperImpl implements AdvertisementMapper {

    @Override
    public Advertisement toEntity(AdvertisementRequest request) {
        if ( request == null ) {
            return null;
        }

        Advertisement advertisement = new Advertisement();

        advertisement.setAdType( request.adType() );
        advertisement.setCost( request.cost() );
        advertisement.setDurationDays( request.durationDays() );

        return advertisement;
    }

    @Override
    public AdvertisementResponse toResponse(Advertisement advertisement) {
        if ( advertisement == null ) {
            return null;
        }

        Long createdById = null;
        Long id = null;
        AdType adType = null;
        BigDecimal cost = null;
        Integer durationDays = null;
        LocalDateTime startedAt = null;

        createdById = advertisementCreatedById( advertisement );
        id = advertisement.getId();
        adType = advertisement.getAdType();
        cost = advertisement.getCost();
        durationDays = advertisement.getDurationDays();
        startedAt = advertisement.getStartedAt();

        String createdByName = advertisement.getCreatedBy().getFirstName() + " " + advertisement.getCreatedBy().getLastName();

        AdvertisementResponse advertisementResponse = new AdvertisementResponse( id, adType, cost, durationDays, startedAt, createdById, createdByName );

        return advertisementResponse;
    }

    private Long advertisementCreatedById(Advertisement advertisement) {
        if ( advertisement == null ) {
            return null;
        }
        Employee createdBy = advertisement.getCreatedBy();
        if ( createdBy == null ) {
            return null;
        }
        Long id = createdBy.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
