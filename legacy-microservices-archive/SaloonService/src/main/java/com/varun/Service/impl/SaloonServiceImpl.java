package com.varun.Service.impl;

import com.varun.Model.Saloon;
import com.varun.Model.BookingRules;
import com.varun.PayLoad.DTO.SaloonDTO;
import com.varun.PayLoad.DTO.SaloonSettingsDTO;
import com.varun.PayLoad.DTO.UserDTO;
import com.varun.Repository.SaloonRepository;
import com.varun.Service.SaloonService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SaloonServiceImpl implements SaloonService {

    public SaloonServiceImpl(SaloonRepository saloonRepository) {
        this.saloonRepository = saloonRepository;
    }

    private final SaloonRepository saloonRepository;

    @Override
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
        ;
        return saloonRepository.save(saloon);
    }

    @Override
    public Saloon updateSaloon(SaloonDTO saloonDTO, UserDTO user,Long saloonId, boolean admin) throws Exception {
        Saloon existingSaloon = saloonRepository.findById(saloonId)
                .orElseThrow(() -> new Exception("Saloon not found"));
        ensureOwner(existingSaloon, user, admin);
        existingSaloon.setCity(saloonDTO.getCity());
        existingSaloon.setName(saloonDTO.getName());
        existingSaloon.setImages(saloonDTO.getImages());
        existingSaloon.setAddress(saloonDTO.getAddress());
        existingSaloon.setPhoneNumber(saloonDTO.getPhoneNumber());
        existingSaloon.setEmail(saloonDTO.getEmail());
        existingSaloon.setOpenTime(saloonDTO.getOpenTime());
        existingSaloon.setCloseTime(saloonDTO.getCloseTime());
        return saloonRepository.save(existingSaloon);
    }

    @Override
    public Saloon updateSettings(SaloonSettingsDTO request, UserDTO user, Long saloonId, boolean admin) throws Exception {
        Saloon saloon = saloonRepository.findById(saloonId)
                .orElseThrow(() -> new Exception("Saloon not found"));
        ensureOwner(saloon, user, admin);
        if (request.getTimezone() != null) {
            java.time.ZoneId.of(request.getTimezone());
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

    private BookingRules toBookingRules(SaloonDTO request) {
        return toBookingRules(request.getBookingRules());
    }

    private BookingRules toBookingRules(com.varun.PayLoad.DTO.BookingRulesDTO request) {
        BookingRules rules = new BookingRules();
        rules.setMinNoticeMinutes(request.getMinNoticeMinutes());
        rules.setMaxDaysAhead(request.getMaxDaysAhead());
        rules.setCancellationWindowHours(request.getCancellationWindowHours());
        rules.setBufferMinutes(request.getBufferMinutes());
        return rules;
    }

    private void ensureOwner(Saloon saloon, UserDTO user, boolean admin) {
        if (!admin && !saloon.getOwnerId().equals(user.getId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You can only manage your own saloons");
        }
    }

    @Override
    public List<Saloon> getAllSaloons() {
        return saloonRepository.findAll();
    }

    @Override
    public Saloon getSaloonById(Long saloonId) throws Exception {
        Saloon saloon1 =saloonRepository.findById(saloonId).orElse(null);
        if(saloon1==null){
            throw new Exception("Saloon not Exist");
        }
        return saloon1;
    }

    @Override
    public List<Saloon> getSaloonByOwnerId(Long ownerId) {
        return saloonRepository.findByOwnerId(ownerId);
    }

    @Override
    public List<Saloon> getActiveSaloonsByOwnerId(Long ownerId) {
        return saloonRepository.findByOwnerIdAndIsActiveTrue(ownerId);
    }

    @Override
    public List<Saloon> searchSaloonsByCity(String city) {
        return saloonRepository.searchSaloons(city);
    }
}
