package com.green.lunchtetris.controller;

import com.green.lunchtetris.domain.MenuType;
import com.green.lunchtetris.domain.Store;
import com.green.lunchtetris.domain.WeatherType;
import com.green.lunchtetris.domain.PaymentProvider;
import com.green.lunchtetris.repository.StoreRepository;
import com.green.lunchtetris.service.AiDurationClient;
import com.green.lunchtetris.service.PaymentService;
import com.green.lunchtetris.service.ReservationService;
import com.green.lunchtetris.service.SlotService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/me")
public class MeController {

    private final ReservationService reservationService;
    private final PaymentService paymentService;

    private final StoreRepository storeRepository;
    private final SlotService slotService;
    private final AiDurationClient aiDurationClient;

    // ✅ 생성자 1개만 유지
    public MeController(ReservationService reservationService,
                        PaymentService paymentService,
                        StoreRepository storeRepository,
                        SlotService slotService,
                        AiDurationClient aiDurationClient) {
        this.reservationService = reservationService;
        this.paymentService = paymentService;
        this.storeRepository = storeRepository;
        this.slotService = slotService;
        this.aiDurationClient = aiDurationClient;
    }

    @GetMapping("/reservations")
    public String myReservations(Authentication auth, Model model) {
        String username = auth.getName();
        model.addAttribute("username", username);
        model.addAttribute("list", reservationService.myReservations(username));
        return "me/reservations";
    }

    // ✅ 결제ID 필수(또는 드롭다운에서 선택)
    @GetMapping("/reservations/new")
    public String newReservation(Authentication auth,
                                 @RequestParam(required = false) Long paymentId,
                                 @RequestParam(required = false) Long storeId,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                 @RequestParam(defaultValue = "2") int partySize,
                                 @RequestParam(defaultValue = "NORMAL") MenuType menuType,
                                 @RequestParam(defaultValue = "SUNNY") WeatherType weather,
                                 @RequestParam(defaultValue = "10") int slotMinutes,
                                 Model model) {

        String username = auth.getName();

        model.addAttribute("payments", paymentService.myAvailablePayments(username));
        model.addAttribute("paymentId", paymentId);

        List<Store> stores = storeRepository.findAll();
        model.addAttribute("stores", stores);

        model.addAttribute("storeId", storeId);
        model.addAttribute("date", date);
        model.addAttribute("partySize", partySize);
        model.addAttribute("menuType", menuType);
        model.addAttribute("weather", weather);
        model.addAttribute("slotMinutes", slotMinutes);

        if (storeId != null && date != null) {
            Store store = storeRepository.findById(storeId)
                    .orElseThrow(() -> new IllegalArgumentException("매장 없음: " + storeId));

            var ai = aiDurationClient.predictWithMeta(partySize, menuType, weather, store.getBusyRatio());
            model.addAttribute("predictedMinutes", ai.minutes());
            model.addAttribute("aiSource", ai.source());
            model.addAttribute("aiLatencyMs", ai.latencyMs());
            model.addAttribute("aiBaseUrl", ai.baseUrl());
            model.addAttribute("storeBusyRatio", store.getBusyRatio());
            model.addAttribute("candidates", slotService.candidates(storeId, date, slotMinutes, ai.minutes()));
        }

        return "me/reservation_new";
    }

    // ✅ 결제 1건을 예약 1건에 묶어서 저장
    @PostMapping("/reservations/create")
    public String createReservation(Authentication auth,
                                    @RequestParam Long paymentId,
                                    @RequestParam Long storeId,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startAt,
                                    @RequestParam int partySize,
                                    @RequestParam MenuType menuType,
                                    @RequestParam WeatherType weather,
                                    @RequestParam int slotMinutes) {

        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new IllegalArgumentException("매장 없음: " + storeId));

        int predicted = aiDurationClient.predictMinutes(partySize, menuType, weather, store.getBusyRatio());
        LocalDateTime endAt = startAt.plusMinutes(predicted);

        reservationService.createPaid(
                auth.getName(),
                paymentId,
                store.getName(),
                startAt,
                endAt,
                partySize
        );

        return "redirect:/me/reservations";
    }


    // ✅ 내 예약 취소 + 결제 환불(REFUNDED)
    @PostMapping("/reservations/{id}/cancel")
    public String cancelReservation(Authentication auth, @PathVariable Long id) {
        reservationService.cancelMyReservation(auth.getName(), id);
        return "redirect:/me/reservations";
    }

    @GetMapping("/payments")
    public String myPayments(Authentication auth, Model model) {
        String username = auth.getName();
        model.addAttribute("username", username);
        model.addAttribute("list", paymentService.myPayments(username));
        model.addAttribute("usedPaymentIds", paymentService.usedPaymentIds(username));
        return "me/payments";
    }

    @PostMapping("/payments/new")
    public String createPayment(Authentication auth,
                                @RequestParam int amount,
                                @RequestParam(defaultValue = "KAKAO_PAY") PaymentProvider provider) {
        var created = paymentService.create(auth.getName(), amount, provider);
        return "redirect:/me/reservations/new?paymentId=" + created.getId();
    }
}
