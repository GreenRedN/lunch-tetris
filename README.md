# lunch-tetris (포트폴리오 POC)

점심 예약을 **슬롯(시분할)** 로 쪼개서, 운영시간/브레이크/기존 예약과 충돌하지 않는 **가능 시작시간 목록을 추천**하는 데모입니다.
또한 메뉴/인원/날씨/혼잡도 등을 입력받아 **소요시간을 예측(REMOTE → 실패 시 FALLBACK)** 하고, `endAt = startAt + predictedMinutes`로 종료시간을 계산합니다.

> ⚠️ 본 저장소는 **취업 포트폴리오용 POC** 입니다. (운영/보안/모니터링 등 서비스화 요소는 범위 밖)

## 실행 (Windows PowerShell)

### local 프로필(H2 in-memory)로 실행
```powershell
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

실행 후 접속:
- http://localhost:8083

(local 프로필일 때) H2 콘솔:
- http://localhost:8083/h2-console

## 테스트 계정(시드)
- ADMIN: `admin / admin1234`
- USER: `user / user1234`

## 주요 기능
- 결제 1건 필수(결제-예약 1:1, 결제 재사용 금지)
- 슬롯 추천: 운영시간/브레이크/기존 예약 충돌 제거
- 소요시간 예측: REMOTE 실패 시 FALLBACK
- 관리자: 매장/운영시간 관리, 전체 결제/예약 조회
