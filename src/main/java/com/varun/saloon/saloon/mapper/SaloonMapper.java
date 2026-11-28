package com.varun.saloon.saloon.mapper;

import com.varun.saloon.saloon.dto.BookingRulesDTO;
import com.varun.saloon.saloon.dto.SaloonDTO;
import com.varun.saloon.saloon.model.BookingRules;
import com.varun.saloon.saloon.model.Saloon;

public class SaloonMapper {

    public static SaloonDTO mapToDTO(Saloon saloon) {
        if (saloon == null) {
            return null;
        }
        SaloonDTO dto = new SaloonDTO();
        dto.setId(saloon.getId());
        dto.setName(saloon.getName());
        dto.setImages(saloon.getImages());
        dto.setAddress(saloon.getAddress());
        dto.setPhoneNumber(saloon.getPhoneNumber());
        dto.setEmail(saloon.getEmail());
        dto.setCity(saloon.getCity());
        dto.setOwnerId(saloon.getOwnerId());
        dto.setOpenTime(saloon.getOpenTime());
        dto.setCloseTime(saloon.getCloseTime());
        dto.setTimezone(saloon.getTimezone());
        dto.setIsActive(saloon.isActive());
        dto.setDescription(saloon.getDescription());

        BookingRules rules = saloon.getBookingRules();
        if (rules != null) {
            BookingRulesDTO rulesDTO = new BookingRulesDTO();
            rulesDTO.setMinNoticeMinutes(rules.getMinNoticeMinutes());
            rulesDTO.setMaxDaysAhead(rules.getMaxDaysAhead());
            rulesDTO.setCancellationWindowHours(rules.getCancellationWindowHours());
            rulesDTO.setBufferMinutes(rules.getBufferMinutes());
            dto.setBookingRules(rulesDTO);
        }
        return dto;
    }
}
