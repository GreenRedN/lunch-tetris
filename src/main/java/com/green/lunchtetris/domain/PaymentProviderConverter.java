package com.green.lunchtetris.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * ✅ DB 값이 null/빈문자/알 수 없는 값이어도 안전하게 MOCK로 매핑
 *
 * - spring.jpa.hibernate.ddl-auto=update 환경에서 기존 payment 테이블에
 *   새 NOT NULL 컬럼이 추가되면, MySQL이 기존 행에 빈 문자열("")을 채울 수 있음.
 * - EnumType.STRING 그대로 두면 "" → enum 변환에서 예외가 터질 수 있어
 *   변환기를 둬서 안전하게 방어한다.
 */
@Converter(autoApply = false)
public class PaymentProviderConverter implements AttributeConverter<PaymentProvider, String> {

    @Override
    public String convertToDatabaseColumn(PaymentProvider attribute) {
        PaymentProvider p = (attribute == null ? PaymentProvider.MOCK : attribute);
        return p.name();
    }

    @Override
    public PaymentProvider convertToEntityAttribute(String dbData) {
        if (dbData == null) return PaymentProvider.MOCK;
        String v = dbData.trim();
        if (v.isEmpty()) return PaymentProvider.MOCK;
        try {
            return PaymentProvider.valueOf(v);
        } catch (Exception e) {
            return PaymentProvider.MOCK;
        }
    }
}
