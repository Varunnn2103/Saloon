package com.varun.saloon.cache;

import com.varun.saloon.BaseIntegrationTest;
import com.varun.saloon.saloon.dto.SaloonDTO;
import com.varun.saloon.saloon.model.Saloon;
import com.varun.saloon.saloon.repository.SaloonRepository;
import com.varun.saloon.saloon.service.SaloonService;
import com.varun.saloon.user.dto.UserDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CachingIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private SaloonService saloonService;

    @Autowired
    private SaloonRepository saloonRepository;

    @Autowired
    private CacheManager cacheManager;

    private Long saloonId;

    @BeforeEach
    void setUp() {
        saloonRepository.deleteAll();
        Cache saloonsCache = cacheManager.getCache("saloons");
        if (saloonsCache != null) {
            saloonsCache.clear();
        }

        Saloon saloon = new Saloon();
        saloon.setName("Cached Luxury Saloon");
        saloon.setAddress("456 Cache Way");
        saloon.setCity("Seattle");
        saloon.setEmail("luxury@saloon.com");
        saloon.setPhoneNumber("+15551234567");
        saloon.setOwnerId(50L);
        saloon.setOpenTime(LocalTime.of(9, 0));
        saloon.setCloseTime(LocalTime.of(19, 0));
        saloon.setActive(true);
        Saloon saved = saloonRepository.save(saloon);
        saloonId = saved.getId();
    }

    @Test
    void cachesSaloonLookupsAndEvictsOnUpdate() throws Exception {
        Cache saloonsCache = cacheManager.getCache("saloons");
        assertNotNull(saloonsCache, "saloons cache should be configured");

        // 1. Initial lookup populates cache
        Saloon firstLookup = saloonService.getSaloonById(saloonId);
        assertNotNull(firstLookup);

        // Verify it is now in cache
        Cache.ValueWrapper cachedWrapper = saloonsCache.get(saloonId);
        assertNotNull(cachedWrapper, "Saloon should be cached after getSaloonById");
        Saloon cachedSaloon = (Saloon) cachedWrapper.get();
        assertEquals("Cached Luxury Saloon", cachedSaloon.getName());

        // 2. Querying all saloons caches 'all'
        List<Saloon> allSaloons = saloonService.getAllSaloons();
        assertEquals(1, allSaloons.size());
        assertNotNull(saloonsCache.get("all"), "'all' saloons should be cached");

        // 3. Updating saloon evicts the cache entries
        SaloonDTO updateDTO = new SaloonDTO();
        updateDTO.setName("Renamed Luxury Saloon");
        updateDTO.setCity("Seattle");
        updateDTO.setAddress("456 Cache Way");
        updateDTO.setEmail("luxury@saloon.com");
        updateDTO.setPhoneNumber("+15551234567");
        updateDTO.setOpenTime(LocalTime.of(9, 0));
        updateDTO.setCloseTime(LocalTime.of(19, 0));

        UserDTO owner = new UserDTO();
        owner.setId(50L);

        saloonService.updateSaloon(updateDTO, owner, saloonId, false);

        // After update, cache must be evicted to prevent stale reads
        assertNull(saloonsCache.get(saloonId), "Item cache should be evicted after update");
        assertNull(saloonsCache.get("all"), "'all' cache should be evicted after update");

        // Next lookup fetches fresh entity from DB and re-caches
        Saloon updatedLookup = saloonService.getSaloonById(saloonId);
        assertEquals("Renamed Luxury Saloon", updatedLookup.getName());
    }
}
