package com.company.crm.service.impl;

import com.company.crm.dto.AdvertisementPatchRequest;
import com.company.crm.dto.AdvertisementRequest;
import com.company.crm.dto.AdvertisementResponse;
import com.company.crm.entity.Advertisement;
import com.company.crm.exception.EntityNotFoundException;
import com.company.crm.mapper.AdvertisementMapper;
import com.company.crm.repository.AdvertisementRepository;
import com.company.crm.security.CurrentUser;
import com.company.crm.service.AdvertisementService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdvertisementServiceImpl implements AdvertisementService {
    private final AdvertisementRepository advertisementRepository;
    private final AdvertisementMapper advertisementMapper;
    private final CurrentUser currentUser;

    @Override
    @Transactional
    public AdvertisementResponse create(AdvertisementRequest request) {
        if (request.adType() == null) {
            throw new IllegalArgumentException("adType is required");
        }
        if (request.cost() != null && request.cost().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("cost must be positive or zero");
        }
        Advertisement advertisement = advertisementMapper.toEntity(request);
        advertisement.setCreatedBy(currentUser.employee());
        advertisement.setStartedAt(LocalDateTime.now());
        return advertisementMapper.toResponse(advertisementRepository.save(advertisement));
    }

    @Override
    @Transactional
    public AdvertisementResponse patch(Long id, AdvertisementPatchRequest request) {
        if (request.adType() != null || request.startedAt() != null || request.createdById() != null) {
            throw new IllegalArgumentException("Only cost and durationDays can be updated");
        }
        Advertisement advertisement = advertisementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Advertisement not found: " + id));
        if (request.cost() != null) {
            advertisement.setCost(request.cost());
        }
        if (request.durationDays() != null) {
            advertisement.setDurationDays(request.durationDays());
        }
        return advertisementMapper.toResponse(advertisement);
    }

    @Override
    @Transactional(readOnly = true)
    public AdvertisementResponse get(Long id) {
        return advertisementMapper.toResponse(advertisementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Advertisement not found: " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdvertisementResponse> list(Pageable pageable) {
        Pageable sorted = pageable.getSort().isSorted()
                ? pageable
                : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "startedAt"));
        return advertisementRepository.findAllBy(sorted).map(advertisementMapper::toResponse);
    }
}
