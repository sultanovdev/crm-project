package com.company.crm.service;

import com.company.crm.dto.AdvertisementPatchRequest;
import com.company.crm.dto.AdvertisementRequest;
import com.company.crm.dto.AdvertisementResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AdvertisementService {
    AdvertisementResponse create(AdvertisementRequest request);

    AdvertisementResponse patch(Long id, AdvertisementPatchRequest request);

    AdvertisementResponse get(Long id);

    Page<AdvertisementResponse> list(Pageable pageable);
}
