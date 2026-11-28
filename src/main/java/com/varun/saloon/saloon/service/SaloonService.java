package com.varun.saloon.saloon.service;

import com.varun.saloon.saloon.dto.SaloonDTO;
import com.varun.saloon.saloon.dto.SaloonSettingsDTO;
import com.varun.saloon.saloon.model.Saloon;
import com.varun.saloon.user.dto.UserDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface SaloonService {

    Saloon createSaloon(SaloonDTO req, UserDTO user);

    Saloon updateSaloon(SaloonDTO saloonDTO, UserDTO user, Long saloonId, boolean admin) throws Exception;

    Saloon updateSettings(SaloonSettingsDTO request, UserDTO user, Long saloonId, boolean admin) throws Exception;

    List<Saloon> getAllSaloons();

    Page<Saloon> getSaloons(Pageable pageable);

    Saloon getSaloonById(Long saloonId) throws Exception;

    List<Saloon> getSaloonByOwnerId(Long ownerId);

    List<Saloon> getActiveSaloonsByOwnerId(Long ownerId);

    List<Saloon> searchSaloonsByCity(String city);
}
