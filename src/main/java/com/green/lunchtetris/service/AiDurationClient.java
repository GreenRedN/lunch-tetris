package com.green.lunchtetris.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.green.lunchtetris.domain.MenuType;
import com.green.lunchtetris.domain.WeatherType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AiDurationClient {

    private static final Logger log = LoggerFactory.getLogger(AiDurationClient.class);

    /**
     * ✅ 외부 AI 서버가 죽어있거나 느려도 화면이 멈추지 않도록 타임아웃을 짧게 건다.
     */
    private final RestTemplate restTemplate;

    public AiDurationClient() {
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(1500); // ms
        f.setReadTimeout(2000);    // ms
        this.restTemplate = new RestTemplate(f);
    }

    @Value("${ai.server.url}")
    private String aiServerUrl;

    public record PredictionResult(int minutes, String source, long latencyMs, String baseUrl) {
    }

    /**
     * ✅ 분 + 메타(REMOTE/FALLBACK, 지연시간)를 함께 반환
     */
    public PredictionResult predictWithMeta(int partySize, MenuType menuType, WeatherType weather, double busyRatio) {
        long start = System.nanoTime();

        String base = (aiServerUrl == null) ? "" : aiServerUrl.trim();
        if (base.endsWith("/")) base = base.substring(0, base.length() - 1);

        // ✅ AI 서버가 없거나 비어 있으면 바로 fallback
        if (base.isBlank()) {
            int minutes = fallbackMinutes(partySize, menuType, weather, busyRatio);
            long ms = (System.nanoTime() - start) / 1_000_000;
            log.debug("AI BASEURL 없음 → FALLBACK. minutes={}, latencyMs={}, partySize={}, menu={}, weather={}, busyRatio={}",
                    minutes, ms, partySize, menuType, weather, busyRatio);
            return new PredictionResult(minutes, "FALLBACK", ms, "");
        }

        try {
            DurationRequest req = new DurationRequest(partySize, menuType.name(), weather.name(), busyRatio);
            ResponseEntity<DurationResponse> res =
                    restTemplate.postForEntity(base + "/predict/duration", req, DurationResponse.class);

            DurationResponse body = res.getBody();
            if (body == null || body.predictedMinutes <= 0) {
                int minutes = fallbackMinutes(partySize, menuType, weather, busyRatio);
                long ms = (System.nanoTime() - start) / 1_000_000;
                log.debug("AI REMOTE 응답 이상 → FALLBACK. baseUrl={}, minutes={}, latencyMs={}, body={}",
                        base, minutes, ms, (body == null ? "null" : ("predicted_minutes=" + body.predictedMinutes)));
                return new PredictionResult(minutes, "FALLBACK", ms, base);
            }

            long ms = (System.nanoTime() - start) / 1_000_000;
            log.debug("AI REMOTE 성공. baseUrl={}, minutes={}, latencyMs={}, partySize={}, menu={}, weather={}, busyRatio={}",
                    base, body.predictedMinutes, ms, partySize, menuType, weather, busyRatio);
            return new PredictionResult(body.predictedMinutes, "REMOTE", ms, base);

        } catch (Exception e) {
            int minutes = fallbackMinutes(partySize, menuType, weather, busyRatio);
            long ms = (System.nanoTime() - start) / 1_000_000;
            // ✅ 외부 오류는 로그로만 남기고, 화면은 계속 진행
            log.debug("AI REMOTE 실패 → FALLBACK 전환. baseUrl={}, reason={}", base, e.toString());
            return new PredictionResult(minutes, "FALLBACK", ms, base);
        }
    }

    public int predictMinutes(int partySize, MenuType menuType, WeatherType weather, double busyRatio) {
        return predictWithMeta(partySize, menuType, weather, busyRatio).minutes();
    }

    /**
     * ✅ AI 서버가 없을 때의 임시 예측(규칙 기반)
     * - busyRatio: 0~100 기준
     */
    private int fallbackMinutes(int partySize, MenuType menuType, WeatherType weather, double busyRatio) {
        int base = 35;

        int sizeAdj = Math.max(0, partySize - 1) * 5;

        int menuAdj = switch (menuType) {
            case QUICK -> -5;
            case NORMAL -> 0;
            case SLOW -> 10;
        };

        int weatherAdj = switch (weather) {
            case SUNNY -> 0;
            case RAIN -> 5;
            case SNOW -> 10;
        };

        // 0~100 → 0~20분 정도로 반영
        int busyAdj = (int) Math.round(Math.max(0.0, Math.min(100.0, busyRatio)) * 0.2);

        int minutes = base + sizeAdj + menuAdj + weatherAdj + busyAdj;
        return Math.max(15, minutes);
    }

    public static class DurationRequest {
        @JsonProperty("party_size") public int partySize;
        @JsonProperty("menu_type")  public String menuType;
        @JsonProperty("weather")    public String weather;
        @JsonProperty("busy_ratio") public double busyRatio;

        public DurationRequest(int partySize, String menuType, String weather, double busyRatio) {
            this.partySize = partySize;
            this.menuType = menuType;
            this.weather = weather;
            this.busyRatio = busyRatio;
        }
    }

    public static class DurationResponse {
        @JsonProperty("predicted_minutes") public int predictedMinutes;
        @JsonProperty("input_summary") public String inputSummary;
    }
}
