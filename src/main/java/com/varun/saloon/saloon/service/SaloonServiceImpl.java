package com.varun.saloon.saloon.service;

import com.varun.saloon.saloon.dto.BookingRulesDTO;
import com.varun.saloon.saloon.dto.SaloonDTO;
import com.varun.saloon.saloon.dto.SaloonSettingsDTO;
import com.varun.saloon.saloon.model.BookingRules;
import com.varun.saloon.saloon.model.Saloon;
import com.varun.saloon.saloon.repository.SaloonRepository;
import com.varun.saloon.user.dto.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SaloonServiceImpl implements SaloonService {

    private final SaloonRepository saloonRepository;

    @Override
    @CacheEvict(value = "saloons", allEntries = true)
    public Saloon createSaloon(SaloonDTO req, UserDTO user) {
        Saloon saloon = new Saloon();
        saloon.setName(req.getName());
        saloon.setImages(req.getImages());
        saloon.setAddress(req.getAddress());
        saloon.setPhoneNumber(req.getPhoneNumber());
        saloon.setEmail(req.getEmail());
        saloon.setCity(req.getCity());
        saloon.setOwnerId(user.getId());
        saloon.setOpenTime(req.getOpenTime());
        saloon.setCloseTime(req.getCloseTime());
        saloon.setTimezone(req.getTimezone() == null || req.getTimezone().isBlank() ? "UTC" : req.getTimezone());
        saloon.setDescription(req.getDescription());
        if (req.getBookingRules() != null) {
            saloon.setBookingRules(toBookingRules(req.getBookingRules()));
        }
        return saloonRepository.save(saloon);
    }

    @Override
    @CacheEvict(value = "saloons", allEntries = true)
    public Saloon updateSaloon(SaloonDTO saloonDTO, UserDTO user, Long saloonId, boolean admin) throws Exception {
        Saloon existingSaloon = saloonRepository.findById(saloonId)
                .orElseThrow(() -> new Exception("Saloon not found"));
        ensureOwner(existingSaloon, user, admin);
        if (saloonDTO.getCity() != null) existingSaloon.setCity(saloonDTO.getCity());
        if (saloonDTO.getName() != null) existingSaloon.setName(saloonDTO.getName());
        if (saloonDTO.getImages() != null) existingSaloon.setImages(saloonDTO.getImages());
        if (saloonDTO.getAddress() != null) existingSaloon.setAddress(saloonDTO.getAddress());
        if (saloonDTO.getPhoneNumber() != null) existingSaloon.setPhoneNumber(saloonDTO.getPhoneNumber());
        if (saloonDTO.getEmail() != null) existingSaloon.setEmail(saloonDTO.getEmail());
        if (saloonDTO.getOpenTime() != null) existingSaloon.setOpenTime(saloonDTO.getOpenTime());
        if (saloonDTO.getCloseTime() != null) existingSaloon.setCloseTime(saloonDTO.getCloseTime());
        if (saloonDTO.getTimezone() != null) existingSaloon.setTimezone(saloonDTO.getTimezone());
        if (saloonDTO.getDescription() != null) existingSaloon.setDescription(saloonDTO.getDescription());
        return saloonRepository.save(existingSaloon);
    }

    @Override
    @CacheEvict(value = "saloons", allEntries = true)
    public Saloon updateSettings(SaloonSettingsDTO request, UserDTO user, Long saloonId, boolean admin) throws Exception {
        Saloon saloon = saloonRepository.findById(saloonId)
                .orElseThrow(() -> new Exception("Saloon not found"));
        ensureOwner(saloon, user, admin);
        if (request.getTimezone() != null) {
            ZoneId.of(request.getTimezone());
            saloon.setTimezone(request.getTimezone());
        }
        if (request.getIsActive() != null) {
            saloon.setActive(request.getIsActive());
        }
        if (request.getDescription() != null) {
            saloon.setDescription(request.getDescription());
        }
        if (request.getBookingRules() != null) {
            saloon.setBookingRules(toBookingRules(request.getBookingRules()));
        }
        return saloonRepository.save(saloon);
    }

    private BookingRules toBookingRules(BookingRulesDTO request) {
        BookingRules rules = new BookingRules();
        rules.setMinNoticeMinutes(request.getMinNoticeMinutes());
        rules.setMaxDaysAhead(request.getMaxDaysAhead());
        rules.setCancellationWindowHours(request.getCancellationWindowHours());
        rules.setBufferMinutes(request.getBufferMinutes());
        return rules;
    }

    private void ensureOwner(Saloon saloon, UserDTO user, boolean admin) {
        if (!admin && !saloon.getOwnerId().equals(user.getId())) {
            throw new AccessDeniedException("You can only manage your own saloons");
        }
    }

    @Override
    @Cacheable(value = "saloons", key = "'all'")
    public List<Saloon> getAllSaloons() {
        return saloonRepository.findAll();
    }

    @Override
    public Page<Saloon> getSaloons(Pageable pageable) {
        return saloonRepository.findAll(pageable);
    }

    @Override
    @Cacheable(value = "saloons", key = "#saloonId")
    public Saloon getSaloonById(Long saloonId) throws Exception {
        return saloonRepository.findById(saloonId)
                .orElseThrow(() -> new Exception("Saloon not Exist"));
    }

    @Override
    @Cacheable(value = "saloons", key = "'owner_' + #ownerId")
    public List<Saloon> getSaloonByOwnerId(Long ownerId) {
        return saloonRepository.findByOwnerId(ownerId);
    }

    @Override
    @Cacheable(value = "saloons", key = "'active_owner_' + #ownerId")
    public List<Saloon> getActiveSaloonsByOwnerId(Long ownerId) {
        return saloonRepository.findByOwnerIdAndIsActiveTrue(ownerId);
    }

    @Override
    @Cacheable(value = "saloons", key = "'city_' + #city.toLowerCase()")
    public List<Saloon> searchSaloonsByCity(String city) {
        return saloonRepository.searchSaloons(city);
    }
}
