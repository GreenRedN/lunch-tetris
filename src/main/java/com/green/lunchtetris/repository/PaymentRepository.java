package com.green.lunchtetris.repository;

import com.green.lunchtetris.domain.Payment;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByUser_UsernameOrderByCreatedAtDesc(String username);

    @Query("""
        select p
        from Payment p
        join fetch p.user u
        where p.id = :id and u.username = :username
    """)
    Optional<Payment> findMineById(@Param("id") Long id, @Param("username") String username);

    // ✅ 관리자 전체 결제(유저 fetch) - 템플릿에서 p.user.username 접근 시 Lazy 문제 방지
    @Query("""
        select p
        from Payment p
        join fetch p.user u
        order by p.createdAt desc
    """)
    List<Payment> findAllWithUserOrderByCreatedAtDesc();
}
