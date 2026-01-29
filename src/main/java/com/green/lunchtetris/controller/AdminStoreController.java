package com.green.lunchtetris.controller;

import com.green.lunchtetris.domain.Store;
import com.green.lunchtetris.domain.StoreHours;
import com.green.lunchtetris.repository.StoreHoursRepository;
import com.green.lunchtetris.repository.StoreRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Controller
@RequestMapping("/admin")
public class AdminStoreController {

    private final StoreRepository storeRepository;
    private final StoreHoursRepository storeHoursRepository;

    public AdminStoreController(StoreRepository storeRepository, StoreHoursRepository storeHoursRepository) {
        this.storeRepository = storeRepository;
        this.storeHoursRepository = storeHoursRepository;
    }

    @GetMapping("/stores")
    public String stores(Model model) {
        model.addAttribute("stores", storeRepository.findAll());
        model.addAttribute("days", DayOfWeek.values());
        return "admin/stores";
    }

    @PostMapping("/stores")
    public String createStore(@RequestParam String name, @RequestParam double busyRatio) {
        storeRepository.save(new Store(name, busyRatio));
        return "redirect:/admin/stores";
    }

    @PostMapping("/store-hours")
    public String upsertHours(@RequestParam Long storeId,
                              @RequestParam DayOfWeek dayOfWeek,
                              @RequestParam String openTime,
                              @RequestParam String closeTime,
                              @RequestParam(required=false) String breakStart,
                              @RequestParam(required=false) String breakEnd,
                              @RequestParam(defaultValue="false") boolean closed) {

        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new IllegalArgumentException("매장 없음: " + storeId));

        LocalTime o = LocalTime.parse(openTime);
        LocalTime c = LocalTime.parse(closeTime);
        LocalTime bs = (breakStart == null || breakStart.isBlank()) ? null : LocalTime.parse(breakStart);
        LocalTime be = (breakEnd == null || breakEnd.isBlank()) ? null : LocalTime.parse(breakEnd);

        StoreHours hours = storeHoursRepository.findByStore_IdAndDayOfWeek(storeId, dayOfWeek)
                .orElseGet(() -> new StoreHours(store, dayOfWeek, o, c, bs, be, closed));

        hours.update(o, c, bs, be, closed);
        storeHoursRepository.save(hours);

        return "redirect:/admin/stores";
    }
}
