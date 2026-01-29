package com.green.lunchtetris.service;

import com.green.lunchtetris.domain.PaymentProvider;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * ✅ "무료 실습"용 모의 간편결제 게이트웨이
 * - 실제로는 외부 결제창/콜백이 없지만, DB에는 provider/transactionId가 남아
 *   추후 실결제 API로 교체하기 쉽도록 만든다.
 */
@Component
public class MockEasyPayGateway implements PaymentGateway {

    @Override
    public ChargeResult charge(PaymentProvider provider, int amount, String username) {
        PaymentProvider p = (provider == null ? PaymentProvider.MOCK : provider);

        // 실습용: 승인 항상 성공
        String tx = "MOCK-" + p.name() + "-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12);

        return new ChargeResult(true, tx, p, "MOCK 승인");
    }
}
