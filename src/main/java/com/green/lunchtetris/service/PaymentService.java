package com.green.lunchtetris.service;

import com.green.lunchtetris.domain.AppUser;
import com.green.lunchtetris.domain.Payment;
import com.green.lunchtetris.domain.PaymentProvider;
import com.green.lunchtetris.repository.PaymentRepository;
import com.green.lunchtetris.repository.ReservationRepository;
import com.green.lunchtetris.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final PaymentGateway paymentGateway;

    public PaymentService(PaymentRepository paymentRepository,
                          UserRepository userRepository,
                          ReservationRepository reservationRepository,
                          PaymentGateway paymentGateway) {
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
        this.paymentGateway = paymentGateway;
    }

    public List<Payment> myPayments(String username) {
        return paymentRepository.findByUser_UsernameOrderByCreatedAtDesc(username);
    }

    /**
     * ✅ 관리자용: 전체 결제 목록
     */
    public List<Payment> allPayments() {
        return paymentRepository.findAllWithUserOrderByCreatedAtDesc();
    }

    public Set<Long> usedPaymentIds(String username) {
        return new HashSet<>(reservationRepository.findUsedPaymentIdsByUsername(username));
    }

    public List<Payment> myAvailablePayments(String username) {
        Set<Long> used = usedPaymentIds(username);
        return myPayments(username).stream()
                .filter(p -> !used.contains(p.getId()))
                .toList();
    }

    public Payment create(String username, int amount, PaymentProvider provider) {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("사용자 없음: " + username));

        var charged = paymentGateway.charge(provider, amount, username);
        if (!charged.approved()) {
            throw new IllegalStateException("결제 승인 실패: " + charged.message());
        }

        return paymentRepository.save(new Payment(user, amount, charged.provider(), charged.transactionId()));
    }
}
