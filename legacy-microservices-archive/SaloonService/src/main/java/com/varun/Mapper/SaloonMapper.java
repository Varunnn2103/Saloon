package com.varun.Mapper;

import com.varun.Model.Saloon;
import com.varun.Model.BookingRules;
import com.varun.PayLoad.DTO.BookingRulesDTO;
import com.varun.PayLoad.DTO.SaloonDTO;

public class SaloonMapper {

    public static SaloonDTO mapToDTO(Saloon saloon){
        SaloonDTO saloonDTO = new SaloonDTO();
        saloonDTO.setId(saloon.getId());
        saloonDTO.setName(saloon.getName());
        saloonDTO.setImages(saloon.getImages());
        saloonDTO.setAddress(saloon.getAddress());
        saloonDTO.setPhoneNumber(saloon.getPhoneNumber());
        saloonDTO.setEmail(saloon.getEmail());
        saloonDTO.setCity(saloon.getCity());
        saloonDTO.setOwnerId(saloon.getOwnerId());
        saloonDTO.setOpenTime(saloon.getOpenTime());
        saloonDTO.setCloseTime(saloon.getCloseTime());
        saloonDTO.setTimezone(saloon.getTimezone());
        saloonDTO.setIsActive(saloon.isActive());
        saloonDTO.setDescription(saloon.getDescription());
        BookingRules rules = saloon.getBookingRules();
        if (rules != null) {
            BookingRulesDTO rulesDTO = new BookingRulesDTO();
            rulesDTO.setMinNoticeMinutes(rules.getMinNoticeMinutes());
            rulesDTO.setMaxDaysAhead(rules.getMaxDaysAhead());
            rulesDTO.setCancellationWindowHours(rules.getCancellationWindowHours());
            rulesDTO.setBufferMinutes(rules.getBufferMinutes());
            saloonDTO.setBookingRules(rulesDTO);
        }
        return saloonDTO;
    }
}
