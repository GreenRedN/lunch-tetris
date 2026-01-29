# Lunch-Time Tetris (lunch-tetris)

점심 예약을 **시분할(슬롯)** 방식으로 처리하는 **기획 검증 데모** 입니다.  
매장 운영시간/브레이크타임/기존 예약을 반영해 **겹치지 않는 예약 시작 시간 후보(슬롯)** 를 추천하고, 예측된 식사 소요시간으로 **종료시간(endAt)** 을 자동 계산합니다.

## 핵심 기능
- **슬롯 추천**: 운영시간 + 브레이크 + 기존 예약 충돌을 제외한 예약 시작시간 후보 생성
- **소요시간 예측**: 메뉴 타입/인원/날씨/슬롯 간격 등의 입력값으로 식사 소요시간을 예측
  - REMOTE(외부/모의 AI) 실패 시 **FALLBACK(로컬 규칙)** 으로 전환
- **선결제 기반 예약**: 결제 1건이 있어야 예약 가능(결제-예약 1:1, 중복 사용 방지)
- **예약 취소/환불 상태 전환**: 예약 취소 시 결제 상태도 함께 반영(POC 범위)

## 기술 스택
- Java 21, Spring Boot, Spring MVC, Spring Security
- Spring Data JPA, Thymeleaf
- (로컬 실행) H2 / (운영 가정) MySQL

## 실행 방법 (Windows / PowerShell)
프로젝트 루트에서 실행:

### 1) local 프로필(H2)로 실행 (DB 설치 없이)
```powershell
.\mvnw.cmd --% spring-boot:run -Dspring-boot.run.profiles=local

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
