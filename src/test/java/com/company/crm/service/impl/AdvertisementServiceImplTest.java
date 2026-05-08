package com.company.crm.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.company.crm.dto.AdvertisementPatchRequest;
import com.company.crm.dto.AdvertisementRequest;
import com.company.crm.dto.AdvertisementResponse;
import com.company.crm.entity.Advertisement;
import com.company.crm.entity.Employee;
import com.company.crm.enums.AdType;
import com.company.crm.enums.Position;
import com.company.crm.enums.Role;
import com.company.crm.exception.EntityNotFoundException;
import com.company.crm.mapper.AdvertisementMapper;
import com.company.crm.repository.AdvertisementRepository;
import com.company.crm.security.CurrentUser;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class AdvertisementServiceImplTest {
    @Mock
    private AdvertisementRepository advertisementRepository;
    @Mock
    private AdvertisementMapper advertisementMapper;
    @Mock
    private CurrentUser currentUser;
    @InjectMocks
    private AdvertisementServiceImpl advertisementService;

    @Test
    void create_validData_savesWithStartedAtNowAndCreatedByCurrentUser() {
        Employee creator = employee(1L);
        AdvertisementRequest request = new AdvertisementRequest(AdType.GOOGLE_ADS, new BigDecimal("120.00"), 10);
        Advertisement advertisement = advertisement(null, AdType.GOOGLE_ADS, creator);
        Advertisement saved = advertisement(1L, AdType.GOOGLE_ADS, creator);
        when(advertisementMapper.toEntity(request)).thenReturn(advertisement);
        when(currentUser.employee()).thenReturn(creator);
        when(advertisementRepository.save(advertisement)).thenReturn(saved);
        when(advertisementMapper.toResponse(saved)).thenReturn(response(1L, AdType.GOOGLE_ADS, creator));

        AdvertisementResponse result = advertisementService.create(request);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(advertisement.getCreatedBy()).isEqualTo(creator);
        assertThat(advertisement.getStartedAt()).isNotNull();
        assertThat(advertisement.getStartedAt()).isBeforeOrEqualTo(LocalDateTime.now());
    }

    @Test
    void create_nullAdType_throwsIllegalArgumentException() {
        AdvertisementRequest request = new AdvertisementRequest(null, BigDecimal.TEN, 5);

        assertThatThrownBy(() -> advertisementService.create(request))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_negativeCost_throwsIllegalArgumentException() {
        AdvertisementRequest request = new AdvertisementRequest(AdType.INSTAGRAM_ADS, new BigDecimal("-1.00"), 5);

        assertThatThrownBy(() -> advertisementService.create(request))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void patch_costProvided_updatesCostSuccessfully() {
        Advertisement advertisement = advertisement(1L, AdType.GOOGLE_ADS, employee(1L));
        AdvertisementPatchRequest request = new AdvertisementPatchRequest(new BigDecimal("300.00"), null, null, null, null);
        when(advertisementRepository.findById(1L)).thenReturn(Optional.of(advertisement));
        when(advertisementMapper.toResponse(advertisement)).thenReturn(response(1L, AdType.GOOGLE_ADS, advertisement.getCreatedBy()));

        advertisementService.patch(1L, request);

        assertThat(advertisement.getCost()).isEqualByComparingTo("300.00");
    }

    @Test
    void patch_durationDaysProvided_updatesDurationDaysSuccessfully() {
        Advertisement advertisement = advertisement(1L, AdType.GOOGLE_ADS, employee(1L));
        AdvertisementPatchRequest request = new AdvertisementPatchRequest(null, 20, null, null, null);
        when(advertisementRepository.findById(1L)).thenReturn(Optional.of(advertisement));
        when(advertisementMapper.toResponse(advertisement)).thenReturn(response(1L, AdType.GOOGLE_ADS, advertisement.getCreatedBy()));

        advertisementService.patch(1L, request);

        assertThat(advertisement.getDurationDays()).isEqualTo(20);
    }

    @Test
    void patch_adTypeProvided_throwsIllegalArgumentException() {
        AdvertisementPatchRequest request = new AdvertisementPatchRequest(null, null, AdType.INSTAGRAM_ADS, null, null);

        assertThatThrownBy(() -> advertisementService.patch(1L, request))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void patch_startedAtProvided_throwsIllegalArgumentException() {
        AdvertisementPatchRequest request = new AdvertisementPatchRequest(null, null, null, LocalDateTime.now(), null);

        assertThatThrownBy(() -> advertisementService.patch(1L, request))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void patch_createdByProvided_throwsIllegalArgumentException() {
        AdvertisementPatchRequest request = new AdvertisementPatchRequest(null, null, null, null, 2L);

        assertThatThrownBy(() -> advertisementService.patch(1L, request))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void patch_advertisementNotFound_throwsEntityNotFoundException() {
        AdvertisementPatchRequest request = new AdvertisementPatchRequest(BigDecimal.TEN, null, null, null, null);
        when(advertisementRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> advertisementService.patch(1L, request))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void list_unsortedPageable_returnsPageSortedByStartedAtDesc() {
        PageRequest pageable = PageRequest.of(0, 10);
        Advertisement advertisement = advertisement(1L, AdType.GOOGLE_ADS, employee(1L));
        when(advertisementRepository.findAllBy(org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(advertisement), pageable, 1));
        when(advertisementMapper.toResponse(advertisement)).thenReturn(response(1L, AdType.GOOGLE_ADS, advertisement.getCreatedBy()));

        Page<AdvertisementResponse> result = advertisementService.list(pageable);

        assertThat(result.getContent()).hasSize(1);
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(advertisementRepository).findAllBy(captor.capture());
        assertThat(captor.getValue().getSort()).isEqualTo(Sort.by(Sort.Direction.DESC, "startedAt"));
    }

    private Advertisement advertisement(Long id, AdType type, Employee creator) {
        Advertisement advertisement = new Advertisement();
        advertisement.setId(id);
        advertisement.setAdType(type);
        advertisement.setCost(new BigDecimal("120.00"));
        advertisement.setDurationDays(10);
        advertisement.setStartedAt(LocalDateTime.now().minusDays(1));
        advertisement.setCreatedBy(creator);
        return advertisement;
    }

    private Employee employee(Long id) {
        Employee employee = new Employee();
        employee.setId(id);
        employee.setFirstName("Sardor");
        employee.setLastName("Aliyev");
        employee.setPinfl("1000000000000" + id);
        employee.setPosition(Position.EMPLOYEE);
        employee.setRole(Role.SALES_MANAGER);
        employee.setPassword("encoded");
        employee.setArchived(false);
        return employee;
    }

    private AdvertisementResponse response(Long id, AdType type, Employee creator) {
        return new AdvertisementResponse(id, type, new BigDecimal("120.00"), 10, LocalDateTime.now(),
                creator.getId(), creator.getFirstName() + " " + creator.getLastName());
    }
}
