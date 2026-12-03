# WellLeague

걸음·수면·수분 생활습관을 기록하면, 평소 걸음 수가 비슷한 사람끼리 묶은 **동질집단 리그**에서 점수 순위를 보여 주고, 지난주보다 가장 많이 좋아진 사람을 **긍정 이탈자(롤모델)**로 뽑아 배지를 주는 앱입니다. (모바일프로그래밍 기말과제)

- **GitHub 저장소:** https://github.com/dhk6261/welleague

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

점수 공식, 리그 경계, 순위 동점 처리, 롤모델 선정 규칙은 [docs/decisions.md](docs/decisions.md)의 2~5장을 참고하세요.

## 언어·화면 모드

- 기본 언어는 한국어, 기기 언어가 영어면 영어(`values-en`)로 표시됩니다. 에뮬레이터가 영어인데 한국어로 보고 싶다면 **Settings → Apps → WellLeague → Language**(또는 System → Languages → App languages)에서 앱만 한국어로 바꿀 수 있습니다(Android 13+). 설정 앱에서 바꾼 언어는 재부팅해도 유지되고, 앱을 삭제하면 초기화됩니다.
- 다크 모드(`values-night`)와 가로 화면(`layout-land`: Intro·Main·League)을 지원합니다.

## 권한

| 권한 | 종류 | 용도 | 거부 시 |
|---|---|---|---|
| POST_NOTIFICATIONS (Android 13+) | 위험 권한, 실행 중 요청 | 목표 달성·리그 소식 알림 | 알림 대신 Toast로 안내, 다른 기능은 그대로 동작 |
| VIBRATE | 일반 권한, 자동 허용 | 목표 달성 진동 | - |
| RECEIVE_BOOT_COMPLETED | 일반 권한, 자동 허용 | 부팅 후 리그 소식 알림 | - |

## 실행 방법

저장소 받기:

```
git clone https://github.com/dhk6261/welleague.git
```

1. Android Studio로 이 폴더를 엽니다(`local.properties`는 Android Studio가 자동으로 만듭니다).
2. Gradle Sync가 끝나면 에뮬레이터를 선택하고 **Run ▶**을 누릅니다. 앱별 언어 설정과 알림 권한 확인을 위해 **Android 13(API 33) 이상** 에뮬레이터를 권장합니다.
3. Intro → Main으로 들어가면 알림 권한 요청이 뜹니다. 허용·거부 모두 정상 동작합니다.
4. 기능별 확인 순서는 [docs/demo-guide.md](docs/demo-guide.md)를 따라가면 됩니다.

- **앱 실행에는** 외부 서버·네트워크·API 키·외부 앱이 필요 없습니다. 모든 데이터와 리소스가 앱 안에 있습니다.
- **처음 Gradle Sync할 때는** Gradle 배포본과 라이브러리를 내려받기 위해 인터넷 연결이 필요합니다(일반적인 Android 프로젝트와 같음).

### 명령줄 빌드

JDK와 Android SDK 경로가 필요합니다. Android Studio 내장 JBR을 `JAVA_HOME`으로, SDK 폴더를 `ANDROID_HOME`으로 지정하면 됩니다(새로 clone한 폴더에는 `local.properties`가 없기 때문).

```
# Windows (Git Bash) 예시
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
export ANDROID_HOME="$LOCALAPPDATA/Android/Sdk"

./gradlew assembleDebug        # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # 단위 테스트
```

## 화면 구성

| 화면 | 레이아웃 | 주요 기능 |
|---|---|---|
| Intro | FrameLayout (가로 전용 레이아웃 있음) | 시작 버튼, 왼쪽 스와이프로 시작 |
| Main | ConstraintLayout + LinearLayout weight (가로 전용) | 내 리그 순위·점수, 오늘 기록, 화면 이동, 목표 달성 데모 버튼 |
| Record | ScrollView + EditText·RadioGroup·CheckBox | 걸음·수면·물·메모 기록, 날짜 선택(최근 14일) |
| League | RelativeLayout 항목을 LinearLayout에 동적 추가 (가로 전용) | 리그 순위, 롤모델 표시, 리그 변경, 길게 눌러 상세 |
| Reward | GridLayout(columnSpan) | 배지 4종 획득 현황 |

## 프로젝트 구조

```
app/src/main/java/com/example/welleague/
├── WellLeagueApp.kt        앱 시작 시 데모 데이터·알림 채널 생성
├── model/                  DailyRecord, Participant(open) ← SyntheticUser·MeUser, LeagueTier, LeagueStanding, Badge, WeeklyAverage
├── data/                   LeagueRepository(companion object 저장소), LeagueRanker(순위·롤모델), DemoDataGenerator(고정 시드)
├── ui/                     BaseActivity + Intro/Main/Record/League/Reward, SwipeFrameLayout(스와이프 뷰)
├── receiver/               BootReceiver(정적), GoalAchievedReceiver(커스텀), PowerConnectedReceiver(동적)
└── util/                   ScoreCalculator, DateUtils, NotificationHelper, VibrationHelper, AppConst(로그 태그 WL)
app/src/main/res/           values(한국어)·values-en·values-night·layout·layout-land·drawable·color·xml
docs/                       보고서·시연·질의 대비 문서, screenshots/
```

## 테스트

JVM 단위 테스트 20개(`app/src/test`). 에뮬레이터 없이 `./gradlew testDebugUnitTest`로 실행됩니다.

| 테스트 | 확인 내용 |
|---|---|
| ScoreCalculatorTest | 점수 공식 경계값(만점, 리그별 걸음 목표, 수면 감점), 기록 누락일 0점, 주간 평균 |
| LeagueRankerTest | 순위 정렬, 동점 처리, 롤모델 선정·동점·"롤모델 없음" |
| DemoDataGeneratorTest | 3개 리그 × 10명, '나' 1명, 14일 기록, 리그 배정 일치, 시드 결정성 |
| LeagueRepositoryTest | 저장 시 신규/수정 판별, 배지 중복 지급 방지, 순위 배지 조건 |
| DateUtilsTest | 날짜 ↔ epochDay 왕복 변환, 연말·연초 경계 |

## 제출에서 제외되는 파일

`local.properties`, `build/`, `.gradle/`, `.idea/`는 `.gitignore`로 제외됩니다. Gradle Wrapper(`gradlew`, `gradle/wrapper/`)는 포함되어 있고, `gradlew`는 macOS/Linux에서도 실행되도록 줄바꿈을 LF로 고정했습니다(`.gitattributes`).

## 테스트 환경

| 항목 | 버전 |
|---|---|
| Android Studio | 2026.1.3 (build 261.26222.65) |
| AGP / Gradle | 9.3.3 / 9.5.0 |
| JDK | JetBrains Runtime 25.0.2 (Android Studio 내장) |
| minSdk / targetSdk / compileSdk | 24 / 37 / 37 |
| 에뮬레이터 | Medium Phone, API 36.1 (Google Play, x86_64) |

> AGP 9.3은 최신 Android Studio가 필요합니다. 위 버전 또는 그 이후 버전 사용을 권장합니다.

## 문서

- [docs/demo-guide.md](docs/demo-guide.md) — 시연 가이드
- [docs/concept-map.md](docs/concept-map.md) — 수업 개념과 구현 위치
- [docs/decisions.md](docs/decisions.md) — 설계 결정과 근거
- [docs/qa-prep.md](docs/qa-prep.md) — 예상 질문과 답변
