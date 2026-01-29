package com.green.lunchtetris.controller;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.green.lunchtetris.domain.MenuType;
import com.green.lunchtetris.domain.WeatherType;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.ThreadLocalRandom;

/**
 * ✅ 내장 "모의 AI 서버"
 *
 * - 별도 Colab/Cloudflare 서버 없이도 REMOTE 호출 흐름을 검증할 수 있도록
 *   같은 Spring Boot 앱 내부에 /mock-ai/predict/duration 엔드포인트를 제공한다.
 * - ai.server.url 을 http://localhost:8083/mock-ai 로 두면,
 *   MeController → AiDurationClient(HTTP) → 이 컨트롤러로 호출되어
 *   화면에 AI 소스가 REMOTE로 표시된다.
 */
@RestController
@RequestMapping("/mock-ai")
public class MockAiController {

    @PostMapping(
            value = "/predict/duration",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public DurationResponse predict(@RequestBody DurationRequest req) {

        MenuType menu = safeMenu(req.menuType);
        WeatherType weather = safeWeather(req.weather);

        int predicted = computeMinutes(req.partySize, menu, weather, req.busyRatio);

        // 살짝 흔들어 "AI 느낌"만 주기(±2분)
        int noise = ThreadLocalRandom.current().nextInt(-2, 3);
        predicted = Math.max(15, predicted + noise);

        String summary = "party=" + req.partySize +
                ", menu=" + menu +
                ", weather=" + weather +
                ", busy=" + req.busyRatio;

        return new DurationResponse(predicted, summary);
    }

    private int computeMinutes(int partySize, MenuType menuType, WeatherType weather, double busyRatio) {
        int base = 34;

        int sizeAdj = Math.max(0, partySize - 1) * 6; // 인원은 조금 더 강하게

        int menuAdj = switch (menuType) {
            case QUICK -> -6;
            case NORMAL -> 0;
            case SLOW -> 12;
        };

        int weatherAdj = switch (weather) {
            case SUNNY -> 0;
            case RAIN -> 6;
            case SNOW -> 12;
        };

        // busyRatio: 0~100 → 0~24분(조금 더 강하게)
        int busyAdj = (int) Math.round(Math.max(0.0, Math.min(100.0, busyRatio)) * 0.24);

        return base + sizeAdj + menuAdj + weatherAdj + busyAdj;
    }

    private MenuType safeMenu(String raw) {
        try {
            return MenuType.valueOf(raw == null ? "NORMAL" : raw);
        } catch (Exception e) {
            return MenuType.NORMAL;
        }
    }

    private WeatherType safeWeather(String raw) {
        try {
            return WeatherType.valueOf(raw == null ? "SUNNY" : raw);
        } catch (Exception e) {
            return WeatherType.SUNNY;
        }
    }

    public static class DurationRequest {
        @JsonProperty("party_size")
        public int partySize;

        @JsonProperty("menu_type")
        public String menuType;

        @JsonProperty("weather")
        public String weather;

        @JsonProperty("busy_ratio")
        public double busyRatio;
    }

    public record DurationResponse(
            @JsonProperty("predicted_minutes") int predictedMinutes,
            @JsonProperty("input_summary") String inputSummary
    ) {}
}
