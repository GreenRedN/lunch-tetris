package com.green.lunchtetris.controller;

import com.green.lunchtetris.service.PaymentService;
import com.green.lunchtetris.service.ReservationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ReservationService reservationService;
    private final PaymentService paymentService;

    public AdminController(ReservationService reservationService, PaymentService paymentService) {
        this.reservationService = reservationService;
        this.paymentService = paymentService;
    }

    @GetMapping("/reservations")
    public String allReservations(Model model) {
        model.addAttribute("list", reservationService.allReservations());
        return "admin/reservations";
    }

    @GetMapping("/payments")
    public String allPayments(Model model) {
        model.addAttribute("list", paymentService.allPayments());
        return "admin/payments";
    }
}
