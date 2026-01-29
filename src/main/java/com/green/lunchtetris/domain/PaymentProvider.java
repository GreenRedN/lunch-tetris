package com.green.lunchtetris.domain;

/**
 * ✅ 실습용 간편결제 사업자 구분
 * - 실제 외부 API 연동 전이라도, UI/DB/관리자 화면에서 "어떤 수단"인지 표시 가능
 */
public enum PaymentProvider {
    KAKAO_PAY,
    NAVER_PAY,
    TOSS_PAY,
    MOCK
}
