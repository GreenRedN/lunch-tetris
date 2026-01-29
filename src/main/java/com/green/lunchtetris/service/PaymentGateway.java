package com.green.lunchtetris.service;

import com.green.lunchtetris.domain.PaymentProvider;

/**
 * ✅ 결제 연동 추상화
 *
 * - 지금은 "무료 실습" 목적이므로 Mock 구현으로 즉시 성공 처리
 * - 나중에 카카오/네이버/토스 등 실제 API를 붙일 때 이 인터페이스 구현체만 교체하면 됨
 */
public interface PaymentGateway {

    record ChargeResult(
            boolean approved,
            String transactionId,
            PaymentProvider provider,
            String message
    ) {}

    ChargeResult charge(PaymentProvider provider, int amount, String username);
}
