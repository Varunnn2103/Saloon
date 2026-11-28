package com.varun.Service;

import com.varun.Model.Saloon;
import com.varun.PayLoad.DTO.SaloonDTO;
import com.varun.PayLoad.DTO.SaloonSettingsDTO;
import com.varun.PayLoad.DTO.UserDTO;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaloonService {

    Saloon createSaloon(SaloonDTO saloo, UserDTO user);

    Saloon updateSaloon(SaloonDTO saloonDTO, UserDTO user, Long saloonId, boolean admin) throws Exception;

    Saloon updateSettings(SaloonSettingsDTO saloonDTO, UserDTO user, Long saloonId, boolean admin) throws Exception;

    List<Saloon> getAllSaloons();

    Saloon getSaloonById(Long saloonId) throws Exception;

    List<Saloon> getSaloonByOwnerId(Long ownerId);

    List<Saloon> getActiveSaloonsByOwnerId(Long ownerId);

    List<Saloon> searchSaloonsByCity(String city);


}
