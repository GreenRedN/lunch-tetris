package com.green.lunchtetris.config;

import com.green.lunchtetris.domain.AppUser;
import com.green.lunchtetris.domain.Role;
import com.green.lunchtetris.domain.Store;
import com.green.lunchtetris.domain.StoreHours;
import com.green.lunchtetris.domain.Payment;
import com.green.lunchtetris.domain.PaymentProvider;
import com.green.lunchtetris.repository.PaymentRepository;
import com.green.lunchtetris.repository.StoreHoursRepository;
import com.green.lunchtetris.repository.StoreRepository;
import com.green.lunchtetris.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Random;

/**
 * ✅ "처음 실행"에서 바로 확인 가능하도록 최소 시드 데이터 주입
 * - ADMIN 계정이 없으면 /admin 테스트 자체가 막히므로 기본 관리자 1명 생성
 * - 예약 슬롯 조회는 Store + StoreHours가 없으면 즉시 예외 → 샘플 매장/운영시간 생성
 */
@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seed(UserRepository userRepository,
                                  PasswordEncoder passwordEncoder,
                                  PaymentRepository paymentRepository,
                                  StoreRepository storeRepository,
                                  StoreHoursRepository storeHoursRepository) {
        return args -> {
            AppUser admin = ensureUser(userRepository, passwordEncoder, "admin", "admin1234", Role.ADMIN);
            AppUser user = ensureUser(userRepository, passwordEncoder, "user", "user1234", Role.USER);

            // ✅ 샘플 매장 2개(고정)
            Store s1 = ensureStore(storeRepository, "샘플식당", 30.0);
            Store s2 = ensureStore(storeRepository, "혼밥천국", 60.0);
            upsertWeeklyHoursPattern(storeHoursRepository, s1, 0);
            upsertWeeklyHoursPattern(storeHoursRepository, s2, 1);

            // ✅ 가짜 데이터(매장/운영시간) 대량 주입: 스토어가 너무 적으면 테스트가 재미없음
            ensureManyStores(storeRepository, storeHoursRepository, 120);

            // ✅ 테스트 결제도 미리 꽂아두면 '결제 생성' 반복이 줄어듦
            ensurePayments(paymentRepository, user, 20);
            ensurePayments(paymentRepository, admin, 5);
        };
    }

    private AppUser ensureUser(UserRepository repo, PasswordEncoder enc, String username, String rawPassword, Role role) {
        return repo.findByUsername(username)
                .orElseGet(() -> repo.save(new AppUser(username, enc.encode(rawPassword), role)));
    }

    private Store ensureStore(StoreRepository repo, String name, double busyRatio) {
        return repo.findByName(name)
                .orElseGet(() -> repo.save(new Store(name, busyRatio)));
    }

    /**
     * ✅ 운영시간 패턴 3종(교대근무처럼 섞어서 테스트)
     */
    private void upsertWeeklyHoursPattern(StoreHoursRepository hoursRepo, Store store, int pattern) {
        for (DayOfWeek day : DayOfWeek.values()) {
            // ✅ 람다(orElseGet)에서 캡처될 변수는 'effectively final'이어야 함
            //    (PowerShell에서 본 컴파일 에러 원인)
            final boolean closed = (pattern % 4 == 0 && day == DayOfWeek.SUNDAY)
                    || (pattern % 5 == 0 && day == DayOfWeek.MONDAY);

            LocalTime open;
            LocalTime close;
            LocalTime breakStart;
            LocalTime breakEnd;

            // pattern 0: 11-15, break 12:30-13:00
            // pattern 1: 10-16, break 13:00-14:00
            // pattern 2: 11-14 (break 없음)
            if (pattern % 3 == 0) {
                open = LocalTime.of(11, 0);
                close = LocalTime.of(15, 0);
                breakStart = LocalTime.of(12, 30);
                breakEnd = LocalTime.of(13, 0);
            } else if (pattern % 3 == 1) {
                open = LocalTime.of(10, 0);
                close = LocalTime.of(16, 0);
                breakStart = LocalTime.of(13, 0);
                breakEnd = LocalTime.of(14, 0);
            } else {
                open = LocalTime.of(11, 0);
                close = LocalTime.of(14, 0);
                breakStart = LocalTime.of(0, 0);
                breakEnd = LocalTime.of(0, 0);
            }

            StoreHours hours = hoursRepo.findByStore_IdAndDayOfWeek(store.getId(), day)
                    .orElseGet(() -> new StoreHours(store, day, open, close, breakStart, breakEnd, closed));

            hours.update(open, close, breakStart, breakEnd, closed);
            hoursRepo.save(hours);
        }
    }

    private void ensureManyStores(StoreRepository storeRepo, StoreHoursRepository hoursRepo, int targetCount) {
        long current = storeRepo.count();
        if (current >= targetCount) return;

        Random rnd = new Random(20260109L); // ✅ 재현 가능한 고정 시드
        int toCreate = (int) (targetCount - current);

        for (int i = 1; i <= toCreate; i++) {
            String name = String.format("샘플매장_%03d", i);
            // 이미 있으면 스킵(중복 방지)
            if (storeRepo.findByName(name).isPresent()) continue;

            double busy = 10 + rnd.nextInt(81); // 10~90
            Store s = storeRepo.save(new Store(name, busy));
            upsertWeeklyHoursPattern(hoursRepo, s, i);
        }
    }

    private void ensurePayments(PaymentRepository paymentRepo, AppUser user, int targetCount) {
        int current = paymentRepo.findByUser_UsernameOrderByCreatedAtDesc(user.getUsername()).size();
        if (current >= targetCount) return;

        for (int i = current; i < targetCount; i++) {
            int amount = 500 + (i % 10) * 500; // 500~5000 반복
            PaymentProvider provider = (i % 3 == 0 ? PaymentProvider.KAKAO_PAY : (i % 3 == 1 ? PaymentProvider.NAVER_PAY : PaymentProvider.TOSS_PAY));
            String tx = "SEED-" + provider.name() + "-" + String.format("%05d", i);
            paymentRepo.save(new Payment(user, amount, provider, tx));
        }
    }
}
