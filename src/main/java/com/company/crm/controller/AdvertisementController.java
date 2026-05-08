package com.company.crm.controller;

import com.company.crm.dto.AdvertisementPatchRequest;
import com.company.crm.dto.AdvertisementRequest;
import com.company.crm.dto.AdvertisementResponse;
import com.company.crm.dto.ApiResponse;
import com.company.crm.service.AdvertisementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/advertisements")
@RequiredArgsConstructor
public class AdvertisementController {
    private final AdvertisementService advertisementService;

    @PostMapping
    @PreAuthorize("hasRole('SALES_MANAGER')")
    public ApiResponse<AdvertisementResponse> create(@Valid @RequestBody AdvertisementRequest request) {
        return ApiResponse.ok("Advertisement created", advertisementService.create(request));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('SALES_MANAGER')")
    public ApiResponse<AdvertisementResponse> patch(@PathVariable Long id, @Valid @RequestBody AdvertisementPatchRequest request) {
        return ApiResponse.ok("Advertisement updated", advertisementService.patch(id, request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTOR','SALES_MANAGER')")
    public ApiResponse<AdvertisementResponse> get(@PathVariable Long id) {
        return ApiResponse.ok("Advertisement details", advertisementService.get(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTOR','SALES_MANAGER')")
    public ApiResponse<Page<AdvertisementResponse>> list(Pageable pageable) {
        return ApiResponse.ok("Advertisements", advertisementService.list(pageable));
    }
}
