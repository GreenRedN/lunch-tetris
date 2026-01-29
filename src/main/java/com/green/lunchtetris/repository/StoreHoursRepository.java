package com.green.lunchtetris.repository;

import com.green.lunchtetris.domain.StoreHours;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.Optional;

public interface StoreHoursRepository extends JpaRepository<StoreHours, Long> {
    Optional<StoreHours> findByStore_IdAndDayOfWeek(Long storeId, DayOfWeek dayOfWeek);
}
