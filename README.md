# Switchwon FX Order System

실시간 환율 기반 외환 주문 과제를 위해 구성한 Spring Boot 멀티 모듈 프로젝트입니다.

## 기술 스택
- Java 17
- Spring Boot 3.4.x
- Spring Data JPA
- H2 Database
- JUnit 5 / Mockito / MockMvc

## 모듈 구성
- `core`: 도메인, 리포지토리, 서비스, 환율 제공자
- `api`: REST API, 스케줄러, 예외 응답, 통합 테스트

## 주요 기능
- 1분 단위 환율 수집 스케줄러
- USD / JPY / CNY / EUR 최신 환율 조회
- KRW ↔ 외화 주문 처리
- 주문 내역 조회
- JPY 100엔 기준 환산 적용
- KRW 환산 금액 버림 처리

## 실행 방법
```bash
./gradlew clean test
./gradlew :api:bootRun
```

## 테스트 범위
- 도메인 테스트: 환율 계산 / 스프레드 / 주문 계산
- 리포지토리 테스트: 최신 환율 조회 / 주문 조회
- 서비스 테스트: 환율 수집 / 주문 생성
- 통합 테스트: 환율 조회 API / 주문 API / 주문 내역 API

## API
- `GET /exchange-rate/latest`
- `GET /exchange-rate/latest/{currency}`
- `POST /order`
- `GET /order/list`
# switchwon
