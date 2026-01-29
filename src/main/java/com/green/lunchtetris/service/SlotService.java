package com.green.lunchtetris.service;

import com.green.lunchtetris.domain.Reservation;
import com.green.lunchtetris.domain.ReservationStatus;
import com.green.lunchtetris.domain.Store;
import com.green.lunchtetris.domain.StoreHours;
import com.green.lunchtetris.repository.ReservationRepository;
import com.green.lunchtetris.repository.StoreHoursRepository;
import com.green.lunchtetris.repository.StoreRepository;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.ArrayList;
import java.util.List;

@Service
public class SlotService {

    private final StoreRepository storeRepository;
    private final StoreHoursRepository storeHoursRepository;
    private final ReservationRepository reservationRepository;

    public SlotService(StoreRepository storeRepository,
                       StoreHoursRepository storeHoursRepository,
                       ReservationRepository reservationRepository) {
        this.storeRepository = storeRepository;
        this.storeHoursRepository = storeHoursRepository;
        this.reservationRepository = reservationRepository;
    }

    public record SlotCandidate(LocalDateTime startAt, LocalDateTime endAt) {}

    public List<SlotCandidate> candidates(Long storeId, LocalDate date, int slotMinutes, int predictedMinutes) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new IllegalArgumentException("매장 없음: " + storeId));

        StoreHours hours = storeHoursRepository.findByStore_IdAndDayOfWeek(storeId, date.getDayOfWeek())
                .orElseThrow(() -> new IllegalArgumentException("운영시간 없음: " + store.getName() + "/" + date.getDayOfWeek()));

        if (hours.isClosed()) return List.of();

        LocalDateTime openAt = date.atTime(hours.getOpenTime());
        LocalDateTime closeAt = date.atTime(hours.getCloseTime());

        LocalDateTime breakStart = (hours.getBreakStart() == null) ? null : date.atTime(hours.getBreakStart());
        LocalDateTime breakEnd   = (hours.getBreakEnd() == null)   ? null : date.atTime(hours.getBreakEnd());

        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1);

        List<Reservation> conflicts =
                reservationRepository.findConflicts(store.getName(), ReservationStatus.CONFIRMED, dayStart, dayEnd);

        Duration duration = Duration.ofMinutes(Math.max(1, predictedMinutes));
        Duration step = Duration.ofMinutes(Math.max(1, slotMinutes));

        List<SlotCandidate> out = new ArrayList<>();
        for (LocalDateTime start = openAt; !start.plus(duration).isAfter(closeAt); start = start.plus(step)) {
            LocalDateTime end = start.plus(duration);

            if (breakStart != null && breakEnd != null) {
                boolean overlapBreak = start.isBefore(breakEnd) && end.isAfter(breakStart);
                if (overlapBreak) continue;
            }

            boolean overlap = false;
            for (Reservation r : conflicts) {
                if (r.getStartAt().isBefore(end) && r.getEndAt().isAfter(start)) {
                    overlap = true;
                    break;
                }
            }
            if (overlap) continue;

            out.add(new SlotCandidate(start, end));
        }
        return out;
    }
}
