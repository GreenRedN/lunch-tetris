package com.green.lunchtetris.repository;

import com.green.lunchtetris.domain.Reservation;
import com.green.lunchtetris.domain.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // ✅ 내 예약 목록(결제 fetch)
    @Query("""
        select r
        from Reservation r
        join fetch r.payment p
        where r.user.username = :username
        order by r.startAt desc
    """)
    List<Reservation> findMy(@Param("username") String username);

    // ✅ 특정 예약 1건(내 것 + 결제 fetch) - 취소/환불에서 사용
    @Query("""
        select r
        from Reservation r
        join fetch r.payment p
        where r.id = :id and r.user.username = :username
    """)
    Optional<Reservation> findMineByIdWithPayment(@Param("id") Long id, @Param("username") String username);

    // ✅ 관리자 전체 예약(유저+결제 fetch) - 있으면 편함
    @Query("""
        select r
        from Reservation r
        join fetch r.user u
        join fetch r.payment p
        order by r.startAt desc
    """)
    List<Reservation> findAllWithUserAndPayment();

    // ✅ 결제 재사용 방지
    boolean existsByPayment_Id(Long paymentId);

    // ✅ 내가 이미 사용한 결제ID들
    @Query("""
        select r.payment.id
        from Reservation r
        where r.user.username = :username
    """)
    List<Long> findUsedPaymentIdsByUsername(@Param("username") String username);

    // ✅ 슬롯 충돌 체크(확정 예약만)
    @Query("""
        select r
        from Reservation r
        where r.storeName = :storeName
          and r.status = :status
          and r.startAt < :dayEnd
          and r.endAt > :dayStart
    """)
    List<Reservation> findConflicts(
            @Param("storeName") String storeName,
            @Param("status") ReservationStatus status,
            @Param("dayStart") LocalDateTime dayStart,
            @Param("dayEnd") LocalDateTime dayEnd
    );
}
