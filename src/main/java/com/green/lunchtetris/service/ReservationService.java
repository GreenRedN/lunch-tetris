package com.green.lunchtetris.service;

import com.green.lunchtetris.domain.Payment;
import com.green.lunchtetris.domain.PaymentStatus;
import com.green.lunchtetris.domain.Reservation;
import com.green.lunchtetris.domain.ReservationStatus;
import com.green.lunchtetris.repository.PaymentRepository;
import com.green.lunchtetris.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final PaymentRepository paymentRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              PaymentRepository paymentRepository) {
        this.reservationRepository = reservationRepository;
        this.paymentRepository = paymentRepository;
    }

    public List<Reservation> myReservations(String username) {
        return reservationRepository.findMy(username);
    }

    /**
     * ✅ 관리자용: 전체 예약 목록
     * - user/payment를 join fetch 해서 템플릿에서 Lazy 문제를 피한다.
     */
    public List<Reservation> allReservations() {
        return reservationRepository.findAllWithUserAndPayment();
    }

    // ✅ 결제 1건을 강제 연결해서 예약 생성
    @Transactional
    public void createPaid(String username, Long paymentId,
                           String storeName, LocalDateTime startAt, LocalDateTime endAt, int partySize) {

        Payment payment = paymentRepository.findMineById(paymentId, username)
                .orElseThrow(() -> new IllegalArgumentException("내 결제가 아니거나 결제가 없음: " + paymentId));

        if (reservationRepository.existsByPayment_Id(paymentId)) {
            throw new IllegalStateException("이미 예약에 사용된 결제입니다: " + paymentId);
        }

        reservationRepository.save(new Reservation(
                payment.getUser(),
                payment,
                storeName,
                startAt,
                endAt,
                partySize
        ));
    }

    /**
     * ✅ 내 예약 취소 + 결제 환불(REFUNDED)
     * - 예약 상태: CONFIRMED -> CANCELED
     * - 결제 상태: PAID -> REFUNDED (실습용: DB 상태 전환)
     */
    @Transactional
    public void cancelMyReservation(String username, Long reservationId) {

        Reservation r = reservationRepository.findMineByIdWithPayment(reservationId, username)
                .orElseThrow(() -> new IllegalArgumentException("내 예약이 아니거나 예약이 없음: " + reservationId));

        if (r.getStatus() == ReservationStatus.CANCELED) {
            return; // 이미 취소됨
        }

        // 현실적인 룰: 예약 시작 이후에는 취소 불가
        if (r.getStartAt() != null && r.getStartAt().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("이미 시작된 예약은 취소할 수 없습니다.");
        }

        r.cancel();

        Payment p = r.getPayment();
        if (p != null && p.getStatus() == PaymentStatus.PAID) {
            p.refund();
        }
    }
}
