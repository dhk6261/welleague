# WellLeague

걸음·수면·수분 생활습관을 기록하면, 평소 걸음 수가 비슷한 사람끼리 묶은 **동질집단 리그**에서 점수 순위를 보여 주고, 지난주보다 가장 많이 좋아진 사람을 **긍정 이탈자(롤모델)**로 뽑아 배지를 주는 앱입니다. (모바일프로그래밍 기말과제)

## 데모 사용자와 합성 데이터

- **앱 사용자는 데모 사용자 '나' 1명뿐입니다.** 서버나 다중 사용자 기능은 없습니다.
- 리그의 나머지 참가자 29명은 비교를 위해 앱 안에서 생성한 **합성(가상) 데이터**입니다. 실제 사람이 아닙니다.
- 첫 실행 시 '나'와 합성 사용자 전원의 최근 14일 기록이 자동으로 만들어집니다(고정 시드라 매번 같은 값). 아무것도 입력하지 않아도 모든 기능을 확인할 수 있습니다.
- 데이터는 메모리에만 저장되므로 앱 프로세스를 종료하면 초기 데모 상태로 돌아갑니다.

| 리그 | 평소 걸음(14일 평균) | 인원 |
|---|---|---|
| 워밍업 | 5,000 미만 | 합성 10명 |
| 스텝업 | 5,000 ~ 9,999 | '나' + 합성 9명 |
| 하이스텝 | 10,000 이상 | 합성 10명 |

점수 공식과 롤모델 선정 규칙은 [docs/decisions.md](docs/decisions.md)를 참고하세요.

## 언어·화면 모드

- 기본 언어는 한국어, 기기 언어가 영어면 영어(`values-en`)로 표시됩니다. 에뮬레이터가 영어인데 한국어로 보고 싶다면 **Settings → Apps → WellLeague → Language**(또는 System → Languages → App languages)에서 앱만 한국어로 바꿀 수 있습니다(Android 13+).
- 다크 모드(`values-night`)와 가로 화면(`layout-land`: Intro·Main·League)을 지원합니다.

## 권한

| 권한 | 종류 | 용도 | 거부 시 |
|---|---|---|---|
| POST_NOTIFICATIONS (Android 13+) | 위험 권한, 실행 중 요청 | 목표 달성·리그 소식 알림 | 알림 대신 Toast로 안내, 다른 기능은 그대로 동작 |
| VIBRATE | 일반 권한, 자동 허용 | 목표 달성 진동 | - |
| RECEIVE_BOOT_COMPLETED | 일반 권한, 자동 허용 | 부팅 후 리그 소식 알림 | - |

## 실행 방법

1. Android Studio로 이 폴더를 엽니다.
2. Gradle Sync 후 에뮬레이터를 선택하고 **Run**을 누릅니다.
3. 외부 서버, 네트워크, API 키가 필요 없습니다.

명령줄 빌드(JDK 필요. Android Studio 내장 JBR을 `JAVA_HOME`으로 지정해도 됩니다):

```
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## 테스트 환경

| 항목 | 버전 |
|---|---|
| Android Studio | 2026.1.3 (build 261.26222.65) |
| AGP / Gradle | 9.3.3 / 9.5.0 |
| JDK | JetBrains Runtime 25.0.2 (Android Studio 내장) |
| minSdk / targetSdk / compileSdk | 24 / 37 / 37 |
| 에뮬레이터 | Medium Phone, API 36.1 (Google Play, x86_64) |

## 문서

- [docs/demo-guide.md](docs/demo-guide.md) — 시연 가이드
- [docs/concept-map.md](docs/concept-map.md) — 수업 개념과 구현 위치
- [docs/decisions.md](docs/decisions.md) — 설계 결정과 근거
- [docs/qa-prep.md](docs/qa-prep.md) — 예상 질문과 답변
