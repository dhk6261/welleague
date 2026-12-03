# 설계 결정 기록

> 1장은 단계별 설계 결정, 2~5장은 점수·리그·순위·긍정 이탈자 규칙의 수식과 근거, 6장은 비슷한 개념의 비교 근거다.

## 1. 설계 결정

### 프로젝트 설정

| 결정 | 선택 | 대안 | 고른 이유 | 주차 |
|---|---|---|---|---|
| compileSdk / targetSdk | 37 (템플릿 기본값 유지) | 35로 낮춤 | 35로 낮추면 core-ktx 1.19 등 템플릿 의존성을 함께 낮춰야 해 빌드가 깨질 위험이 큼. minSdk 24는 유지하고 상위 API는 SDK_INT 분기로 처리 | - |
| lifecycle-runtime-ktx 버전 | 2.10.0 (stable) | 최신 alpha/beta | 과제 규칙상 stable만 허용. activity-ktx 1.13.0이 이미 같은 버전을 끌어와 충돌 없음 | 11 |
| gradlew 줄바꿈 | `.gitattributes`로 LF 고정 | 설정 없음 | Windows의 autocrlf로 CRLF가 되면 macOS/Linux에서 `./gradlew` 실행 불가 | - |

### 1단계 — 데이터 계층

| 결정 | 선택 | 대안 | 고른 이유 | 주차 |
|---|---|---|---|---|
| 날짜 표현 | epochDay(Long, 로컬 자정 기준) | `java.time.LocalDate` | minSdk 24에서 java.time은 API 26+ 또는 desugaring 필요. Calendar로 계산한 정수 하나면 비교·범위 연산이 단순 | 3·4 |
| 주(week) 정의 | 오늘 포함 최근 7일 = 이번 주, 그 전 7일 = 지난주 (롤링) | 월~일 달력 주 | 데모 데이터가 14일이라 롤링 7일이면 실행 요일과 상관없이 항상 두 주가 꽉 참 | 3·4 |
| 앱 초기화 위치 | `Application.onCreate`에서 `LeagueRepository.init` | 첫 Activity에서 초기화 | 어떤 진입점(런처, 알림 PendingIntent, BOOT_COMPLETED)에서 프로세스가 떠도 데이터가 먼저 준비됨 | 11 |
| 저장소 형태 | `class LeagueRepository { companion object { MutableList } }` | `object`, Room | 과제 규칙(companion object 안 MutableList, Room 금지). 계산 로직은 상태 없는 `object`로 분리해 테스트 가능하게 함 | 3·4 |
| 합성 데이터 | 고정 시드(2026) `Random`으로 생성 | 매번 랜덤 / 하드코딩 표 | 시연할 때마다 같은 순위가 나와 시연 가이드와 화면이 일치. 표로 하드코딩하면 420개 기록이 코드에 들어감 | 3·4 |

### 2단계 — 화면 뼈대

| 결정 | 선택 | 대안 | 고른 이유 | 주차 |
|---|---|---|---|---|
| 앱 바 구현 | NoActionBar 테마 + 레이아웃마다 `MaterialToolbar` + `enableEdgeToEdge()` | 테마 기본 ActionBar | targetSdk 35+에서는 edge-to-edge가 강제되어 콘텐츠가 ActionBar 밑에 깔려 가려지는 문제를 에뮬레이터(API 36)에서 확인함. 툴바를 레이아웃 안에 두고 insets를 직접 처리하면 API 24~37에서 동작이 같음 | 6 |
| 공통 화면 처리 | `open class BaseActivity` (edge-to-edge, 툴바, insets, Up 버튼) | 화면마다 복붙 | 5개 화면 공통 코드 한곳에 모음. Up 버튼은 `onBackPressedDispatcher`로 보내 4단계 OnBackPressedCallback과 같은 경로를 타게 함 | 3·4, 7 |
| ViewBinding 보관 방식 | Intro·Main·Record는 `lateinit var`, League·Reward는 `by lazy` | 한 가지로 통일 | 두 방식 모두 수업 개념이라 화면별로 나눠 비교해 보여 줌. 둘 다 `onCreate` 이후로는 null이 아닌 바인딩을 다룬다는 점은 같고, 차이는 대입 시점을 직접 정하느냐(`lateinit`) 처음 읽을 때 자동으로 정해지느냐(`by lazy`) | 3·4 |
| Intro 이후 | Main을 띄우고 `finish()` | Intro를 백스택에 남김 | Main에서 뒤로 가기 시 Intro가 다시 나오는 어색한 흐름 방지 | 11 |
| 리그 순위 리스트 | LinearLayout + 항목 inflate/`addView` | RecyclerView | 과제 규칙상 금지. 리그당 10명 고정이라 뷰 재활용 이점도 없음 | 5·6 |
| 배지 화면 | GridLayout 2열, 헤더·요약 `columnSpan=2`, 배지 칸은 코드로 추가 | XML에 배지 칸 고정 | 배지 종류(`Badge` enum)가 늘어도 XML 수정 없이 반영 | 6 |
| 배지 종류 | 첫 기록 / 목표 달성 / 상위권(3위 이내) / 롤모델 | 더 많은 배지 | 핵심 기능(기록·목표·순위·긍정 이탈자)에 하나씩 대응. 지급 로직은 3·5단계 | - |
| 합성 데이터 표기(UI) | Intro·Main 하단에 "데모 사용자 '나' 1명 · 다른 참가자는 비교용 합성 데이터" | 코드·README에만 표기 | 화면만 보는 사람도 실제 사용자 데이터로 오해하지 않게 함 | - |
| 순위 목록의 '나' 표시 | 이름 그대로 + 굵게 + 강조 카드 배경 | "나 (나)" 접미사 | 이름이 이미 '나'라 접미사는 중복. 배경·테두리로 충분히 구분됨 | 9 |

### 3단계 — 핵심 흐름

| 결정 | 선택 | 대안 | 고른 이유 | 주차 |
|---|---|---|---|---|
| 결과 전달 방식 | ActivityResultLauncher + Extra(저장일, 수정 여부) | Record가 저장 후 그냥 `finish()`, Main은 `onResume`에서만 갱신 | 화면은 `onResume` 갱신만으로도 되지만, "저장했다/수정했다" Toast와 첫 기록 배지는 **저장이 실제로 일어났을 때만** 띄워야 함. 뒤로 가기로 나간 경우(RESULT_CANCELED)와 구분하려면 결과가 필요 | 11 |
| 순위 계산 스레드 | `lifecycleScope.launch` + `withContext(Dispatchers.Default)` | 메인 스레드에서 바로 계산 / `GlobalScope` | 30명은 순식간이지만, 실서비스에서 리그 인원·기간이 늘면 메인 스레드를 막아 ANR이 남. Default는 CPU 계산용 스레드 풀. `lifecycleScope`는 화면 종료 시 자동 취소되어 GlobalScope처럼 누수가 없음 | 11 |
| 공유 데이터 보호 | `synchronized(lock)`로 계산과 저장을 감쌈 | 보호 없음 / 매번 깊은 복사 | 순위 계산은 Default 스레드, 저장은 메인 스레드에서 같은 MutableList를 다룸. 데이터가 작아 잠금 시간이 짧고, 복사보다 코드가 단순 | 11 |
| 계산 중 표시 | 순위 묶음 INVISIBLE + ProgressBar | 순위 묶음 GONE | INVISIBLE은 자리를 유지해 카드 높이가 그대로라 화면이 흔들리지 않음 | 5 |
| Record 초기값 | 해당 날짜의 기존 기록을 미리 채움(`savedInstanceState == null`일 때만) | 항상 빈 칸 | 같은 날을 다시 열면 수정하는 흐름이 자연스러움. 회전으로 다시 만들어질 때는 EditText가 스스로 값을 복원하므로 덮어쓰지 않음 | 11 |
| 같은 날 다시 저장 | 덮어쓰기(upsert) + "수정했어요" 안내 | 거부 / 누적 | 하루 기록은 하루에 하나라는 모델과 맞음 | - |
| 배지 지급 시점 | 첫 기록: 저장 결과를 받을 때 / 상위권·롤모델: 순위 계산이 끝날 때 / 목표 달성: 5단계 GOAL_ACHIEVED 브로드캐스트 | 앱 시작 시 일괄 판정 | 배지는 사용자가 무언가를 해낸 순간에 알려 줘야 의미가 있음. 같은 배지는 한 번만 지급(`award`가 중복이면 false) | - |
| 상위권 배지 기준 | 리그 3위 이내 | 1위만 | 1위만이면 대부분이 받을 수 없음. 10명 중 상위 30%는 노력하면 닿을 수 있는 목표. 데모에서도 기록 1번으로 4위→2위가 되어 확인 가능 | - |
| Extra 키 | `"com.example.welleague.extra.XXX"`를 받는 화면의 `companion object`에 `const val`로 | 문자열을 화면마다 직접 입력 | 패키지 이름을 붙여 다른 앱 Extra와 겹치지 않게 하고, 오타를 컴파일 타임에 막음 | 3·4, 11 |

### 4단계 — 이벤트·다이얼로그

| 결정 | 선택 | 대안 | 고른 이유 | 주차 |
|---|---|---|---|---|
| 스와이프 위치·방향 | Intro 화면, 왼쪽으로 밀면 시작 | League에서 좌우로 밀어 리그 전환 | League는 세로 스크롤(ScrollView)이 터치를 먼저 가져가 가로 제스처와 충돌함. Intro는 터치를 소비하는 자식이 버튼뿐이라 제스처가 안정적이고, "밀어서 시작"은 익숙한 패턴 | 7 |
| 스와이프 구현 | FrameLayout을 상속한 `SwipeFrameLayout`에서 `onTouchEvent` override | Activity의 `onTouchEvent` / `GestureDetector` | 터치를 받는 뷰 자체가 손가락을 따라 움직여야 x와 rawX의 차이가 실제로 드러남(아래 비교 참고). 재사용 가능한 뷰로 분리 | 7 |
| 스와이프 판정 기준 | 왼쪽으로 120dp 이상 | 화면 폭의 비율 / 속도(fling) | dp라 기기 밀도와 무관하게 같은 물리적 거리. 실측: 200px(약 76dp)은 원위치, 700px은 시작 | 7, 9 |
| 뒤로 가기 처리 | `OnBackPressedCallback` | `onBackPressed()` override / `onKeyDown(KEYCODE_BACK)` | `onBackPressed()`는 deprecated. Android 16(API 36) 이상을 타깃으로 하면 예측형 뒤로 가기(predictive back)가 기본 적용되어 `onBackPressed()`와 `KEYCODE_BACK` 키 이벤트가 앱에 전달되지 않음. 이 앱은 targetSdk 37이라 콜백 방식만 확실히 동작함 | 7 |
| Record 나가기 확인 조건 | 화면 입력 ≠ 저장된 기록일 때만 확인 | 항상 확인 / 확인 없음 | 바꾼 게 없는데 매번 물으면 번거롭고, 확인이 없으면 실수로 입력을 잃음. 비교 기준을 저장소의 기록으로 두어 회전 후에도 판단이 같음 | 7 |
| Main 종료 방식 | 2초 안에 두 번 눌러야 종료 | 종료 확인 다이얼로그 / 바로 종료 | 마지막 화면이라 실수로 닫히는 것을 막되, 다이얼로그보다 가벼움. 시간 측정은 기기 시계 변경에 영향받지 않는 `elapsedRealtime` | 7 |
| 날짜 선택 범위 | 최근 14일(오늘 포함), 미래 불가 | 제한 없음 | 점수는 최근 14일(이번 주+지난주)만 반영하므로 그 밖의 기록은 순위에 영향이 없어 혼란만 줌. 미래 기록은 의미가 없음 | 10 |
| 날짜를 바꿨을 때 입력칸 | 그날 기록이 있으면 불러오고, 없으면 입력 중인 값 유지 | 항상 비움 / 항상 유지 | 기록이 있는 날을 고르는 건 "수정하러 간다"는 뜻이므로 불러옴. 없는 날을 고르는 건 "방금 입력한 값을 그날로 저장"하려는 경우가 많아 유지 | 10 |
| 리그 전환 UI | 헤더의 "리그 변경" 버튼 → `setSingleChoiceItems` 다이얼로그 | 탭 / 스피너 / 스와이프 | 리그 3개 중 하나를 고르는 단일 선택이라 라디오 목록이 정확히 맞음. 확인 버튼 없이 한 번 터치로 닫혀 빠름 | 10 |
| 참가자 상세 | 카드를 길게 누르면 주간 평균 다이얼로그 | 짧게 눌러 새 화면 | 짧은 터치는 스크롤 시작과 겹침. 상세는 가끔 보는 보조 정보라 다이얼로그로 충분 | 7, 10 |
| 상세에 표시할 평균 | 기록한 날만으로 평균(기록 일수 함께 표시) | 누락일 0으로 평균 | 점수는 꾸준함을 반영하려고 누락일을 0점으로 치지만, 상세는 "실제로 얼마나 걸었나"를 보여 주는 것이 목적. 대신 기록 일수를 함께 보여 줌 | - |
| 다이얼로그 빌더 | `MaterialAlertDialogBuilder` | `AlertDialog.Builder` | 만들어지는 것은 같은 `AlertDialog`라 사용법이 같음. Material 3 테마의 모양·색과 맞음 | 10 |

### 5단계 — 퍼미션·알림·진동·브로드캐스트

| 결정 | 선택 | 대안 | 고른 이유 | 주차 |
|---|---|---|---|---|
| 알림 권한 요청 시점 | Main 첫 진입 시 한 번(프로세스당) | 목표 달성 순간에 요청 / 요청 안 함 | 부팅 알림(BootReceiver)은 앱 화면이 없을 때 발생해 그 순간엔 물어볼 수 없음. 앱의 핵심 보상(배지 알림)과 직결되므로 처음에 요청. 한 번 거부했다면 `shouldShowRequestPermissionRationale`로 이유 다이얼로그를 먼저 보여 줌 | 10 |
| 권한 거부 시 | Toast로 안내하고 알림 대신 Toast로 목표 달성 표시. 배지는 그대로 지급 | 기능 차단 / 반복 요청 | 과제 요건(거부해도 정상 동작). 알림은 "전달 수단"일 뿐 배지 지급 자체와는 무관 | 10 |
| 알림 채널 구성 | 리그 소식(DEFAULT) / 목표 달성(HIGH) 2개 | 채널 1개 | 사용자가 종류별로 끌 수 있어야 함(예: 리그 소식은 끄고 목표 달성만 받기). 목표 달성은 즉시 보여 줄 가치가 있어 heads-up(HIGH) | 10 |
| 채널 생성 위치 | `Application.onCreate` | 알림 보낼 때마다 / Main에서 | 부팅 직후 리시버처럼 화면 없이 프로세스가 시작돼도 채널이 먼저 존재. 같은 id로 다시 만들어도 무시되므로 안전 | 10 |
| 알림 클릭 이동 | 리그 소식 → Main, 목표 달성 → Reward(`TaskStackBuilder`로 Main을 부모로) | 모두 Intro | 알림 내용과 바로 관련된 화면으로 보냄. Reward에서 뒤로 가기 시 앱이 닫히지 않고 Main으로 돌아오게 백스택 구성 | 10 |
| PendingIntent 플래그 | `FLAG_IMMUTABLE` + `FLAG_UPDATE_CURRENT` | `FLAG_MUTABLE` | API 31+는 둘 중 하나 명시가 필수. 다른 앱이 Intent를 바꿀 필요가 없으므로 IMMUTABLE이 안전 | 10 |
| 진동 패턴 | 0 → 120ms 진동 → 80ms 쉼 → 220ms 진동, 반복 없음 | 단일 진동 / 채널 진동 | "톡-톡" 두 번은 성취 피드백으로 구분이 잘 됨. 진동 개념(VibratorManager/VibrationEffect)을 코드로 보여 주기 위해 채널 기본 진동에 맡기지 않음 | 10 |
| GOAL_ACHIEVED 발생 조건 | 저장한 걸음 ≥ 리그 목표(워밍업 5,000 / 스텝업 10,000 / 하이스텝 12,500) + 데모 버튼 | 걸음 외 지표 포함 | 리그 기준 지표가 걸음이고 목표값도 리그별로 이미 정의돼 있음(점수 공식과 같은 목표). 데모 버튼은 과제 요건(입력 없이 즉시 확인) | 12 |
| GOAL_ACHIEVED 수신 방식 | 매니페스트 정적 리시버(`exported=false`) + `setPackage`로 보냄 | 동적 리시버 / 직접 함수 호출 | 화면이 닫혀도 배지·알림이 동작해야 함. API 26+는 암시적 방송을 정적 리시버에 전달하지 않으므로 `setPackage`로 우리 앱만 대상으로 지정. `exported=false`라 다른 앱이 보내거나 가로챌 수 없음 | 12 |
| 목표 달성 알림 반복 | 배지는 한 번만, 알림은 달성할 때마다(문구만 다름) | 배지와 같이 한 번만 | 매일 목표를 넘기는 것 자체가 칭찬받을 행동. 데모 버튼을 여러 번 눌러도 알림이 떠서 시연이 쉬움 | - |
| 전원 연결 리시버 | Main에서만 `onStart` 등록 / `onStop` 해제, Toast | 매니페스트 등록 / `onCreate`~`onDestroy` | API 26+에서 `ACTION_POWER_CONNECTED`는 매니페스트로 받을 수 없음. 안내는 화면을 볼 때만 의미가 있으므로 화면이 보이는 구간(onStart~onStop)에 맞춤. onDestroy에서 해제하면 백그라운드에서도 Toast가 뜸 | 12 |
| 동적 리시버 등록 플래그 | `ContextCompat.registerReceiver(..., RECEIVER_NOT_EXPORTED)` | 플래그 없이 `registerReceiver` | API 34+를 타깃으로 하면 앱이 보내는 방송을 받는 동적 리시버는 공개 여부 플래그가 필수(시스템 방송만 받으면 면제). 이 리시버는 시스템 방송만 받지만 "다른 앱 방송은 받지 않는다"를 명시하려고 NOT_EXPORTED를 지정. 시스템 방송은 NOT_EXPORTED여도 수신됨 | 12 |
| BOOT_COMPLETED 리시버 동작 | 순위 계산 없이 "리그 순위를 확인해 보세요" 알림만 | 부팅 시 순위를 계산해 알림에 표시 | 리시버는 메인 스레드에서 짧게 끝나야 하고(포그라운드 방송 기준 10초를 넘기면 ANR), 이 앱의 코루틴 규칙(lifecycleScope + Default)은 생명주기가 없는 리시버에서 쓸 수 없음. 계산은 앱을 열었을 때 코루틴으로 | 12 |

### 6단계 — 리소스

| 결정 | 선택 | 대안 | 고른 이유 | 주차 |
|---|---|---|---|---|
| 기본 언어 | 기본 `values` = 한국어, `values-en` = 영어 + `localeConfig` | 기본 영어 + `values-ko` | 과제 요건(values-en)과 한국어 사용자 기준. 에뮬레이터 기본 언어가 영어라 앱이 영어로 뜰 수 있으므로, 앱별 언어 설정으로 한국어 전환이 가능하게 하고 시연 가이드에 안내 | 9 |
| 합성 사용자 이름 언어 | 언어별 이름 목록(한국어 29 / 영어 29) | 한 언어로 고정 | 화면 언어와 이름이 어울리게. 시드가 같아 순위·점수는 언어와 무관하게 동일(실측) | 9 |
| 번역하지 않는 문자열 | `translatable="false"`(이모지·▲▼ 서식·구분자·앱 이름) | 언어마다 복사 | 값이 같은 리소스를 두 벌 관리하지 않음. lint `MissingTranslation` 방지 | 9 |
| 영어 수량 표현 | 물 잔 수는 plurals, 기록 일수는 "recorded N of 7 days"로 문장 변경, 나머지는 경고 무시 | 전부 plurals | 실제 문법 오류("1 cups")가 나는 곳만 plurals. 숫자와 상관없이 맞는 문장은 그대로 | 9 |
| 다크 모드 방식 | DayNight 테마 + `values-night/colors.xml`로 같은 이름 색 재정의 | 코드에서 테마 분기 / 레이아웃 복제 | 레이아웃·코드 수정 없이 색 리소스만으로 전 화면 대응 | 9 |
| 다크 모드 primary | 밝은 초록(#6FCF97) + 어두운 글자(onPrimary) | 라이트와 같은 진한 초록 | 어두운 배경에서 진한 초록은 대비가 부족. Material 다크 팔레트 관례(밝은 톤 primary) | 9 |
| Intro 색 분리 | `wl_intro_bg`/`wl_on_intro` 전용 색 | primary 재사용 | 다크 모드에서 primary가 밝아져 Intro 전체가 밝아지고 상태 표시줄 아이콘이 안 보이는 문제를 실측 후 분리 | 9 |
| 가로 레이아웃 대상 | League, Main, Intro (Record·Reward는 공통) | League만 | 과제 요건은 League. 실측 결과 Main·Intro는 가로에서 겹침이 생겨 추가. Record·Reward는 ScrollView라 그대로 동작 | 9 |
| League 가로 구성 | 정보 패널(2) : 순위 목록(3) | 목록만 넓게 | 세로 공간이 좁아 헤더가 목록을 밀어내지 않게 옆으로 뺌. 중첩 weight 경고는 항목 10개라 성능 영향이 없어 이유를 적고 무시 | 6, 9 |
| 셀렉터 적용 위치 | 라디오·체크박스 글자색(color selector), 순위 카드 눌림(drawable selector) | 버튼 색 | Material 버튼은 이미 눌림 효과(ripple)가 있음. 셀렉터가 없으면 상태 변화가 드러나지 않던 곳에 적용 | 9 |
| 회전 시 저장할 상태 | Record의 선택 날짜, League의 선택 리그 | 전부 수동 저장 / ViewModel | 입력칸·라디오·체크박스는 id만 있으면 시스템이 자동 저장. 자동 저장되지 않는 Activity의 필드만 Bundle에 저장. ViewModel은 수업 범위 밖 | 11 |
| 회전 시 다이얼로그 | 회전하면 닫힘(다시 열면 됨) | DialogFragment로 유지 | Fragment 사용 금지 규칙. 다이얼로그는 짧은 상호작용이라 영향이 작음 | - |

## 2. 점수 공식

하루 점수(0~100):

```
dailyScore = 40 × min(걸음 / 리그목표, 1)
           + 35 × sleepRatio(수면시간)
           + 25 × min(물 컵 / 8, 1)

sleepRatio(h) = 1                      (7 ≤ h ≤ 9)
              = max(0, 1 − (7 − h)/3)  (h < 7)
              = max(0, 1 − (h − 9)/3)  (h > 9)
```

주간 점수 = (7일 하루 점수 합) ÷ 7, 소수 첫째 자리 반올림. **기록이 없는 날은 0점**으로 계산한다.

| 항목 | 값 | 근거 |
|---|---|---|
| 걸음 가중치 40 | 최대 | 리그를 나누는 기준 지표이므로 점수에서도 가장 큰 비중을 둔다. 리그 구분 기준과 점수 기준이 어긋나지 않게 하기 위함 |
| 수면 가중치 35 | 중간 | 건강 영향이 크지만(성인 권장 7~9시간, 미국수면재단·AASM) 자가입력이라 측정 신뢰도가 걸음보다 낮음 |
| 수분 가중치 25 | 최소 | 세 지표 중 건강 효과에 대한 근거가 가장 약하고 개인차·기록 오차도 큼 |
| 수분 목표 8컵 | 8컵 = 만점 | **근거 기반 권장량이 아니라 사용자가 이해하기 쉬운 단순 목표로 채택.** 실제 필요 수분량은 체중·활동량·기후·음식 섭취에 따라 달라 하나의 근거 수치로 정하기 어렵다. "하루 8잔"은 널리 알려진 표현이라 입력과 목표 이해가 쉬움 |
| 수면 감점 폭 3시간 | 권장 범위에서 3시간 벗어나면 0점 | 4시간 수면·12시간 수면을 모두 0점으로 처리, 과다수면도 감점 |
| 리그별 걸음 목표 | 워밍업 5,000 / 스텝업 10,000 / 하이스텝 12,500 | **각 리그가 포함하는 가장 높은 Tudor-Locke 활동 단계의 바로 위 단계 기준값** (아래 표). 모두 같은 절대 목표(1만 보)를 쓰면 하이스텝 리그는 걸음 점수가 전원 만점이 되어 변별력이 사라짐 |
| 누락일 0점 | 평균이 아닌 합 ÷ 7 | 기록한 날만 평균 내면 하루만 잘 기록해도 고득점. 꾸준한 기록을 유도 |

> **가중치 40/35/25는 MVP용 설정이다.** 위 근거로 정한 상대적 순서(걸음 > 수면 > 수분)가 핵심이며, 구체적인 수치는 실서비스에서 실제 사용자 데이터(건강 결과와의 상관, 지표별 입력 신뢰도 등)를 바탕으로 보정할 대상이다. 코드에서는 `ScoreCalculator`의 상수로 분리해 두어 수정이 한 곳에서 끝난다.

### 리그별 걸음 목표 = 바로 위 Tudor-Locke 단계 기준값

Tudor-Locke & Bassett(2004) 단계: sedentary <5,000 → low active 5,000 → somewhat active 7,500 → active 10,000 → highly active 12,500

| 리그 | 포함하는 단계 | 가장 높은 단계 | 바로 위 단계 | 목표 |
|---|---|---|---|---|
| 워밍업 | sedentary | sedentary | low active | 5,000 |
| 스텝업 | low active + somewhat active | somewhat active | active | 10,000 |
| 하이스텝 | active 이상 | active | highly active | 12,500 |

세 리그 모두 같은 규칙 하나로 목표가 정해지므로, 리그마다 따로 숫자를 고른 것이 아니다. 워밍업·스텝업의 목표는 결과적으로 다음 리그의 진입선과도 같다.

## 3. 리그 구간 경계값

`LeagueTier.fromAverageSteps(최근 14일 평균 걸음)`:

| 리그 | 구간 | 근거 |
|---|---|---|
| 워밍업 | 0 ~ 4,999 | Tudor-Locke & Bassett(2004) 분류 "sedentary(<5,000)" |
| 스텝업 | 5,000 ~ 9,999 | 같은 분류의 "low active(5,000~7,499)" + "somewhat active(7,500~9,999)"를 합침 (리그 3개 제약) |
| 하이스텝 | 10,000 이상 | 같은 분류의 "active(≥10,000)" |

- 리그 배정은 데모 데이터 생성 시 한 번 정하고 고정한다(시즌제). 기록을 입력할 때마다 리그가 바뀌면 리그당 10명 구성이 깨지고 순위 비교 대상이 흔들리기 때문.
- 합성 사용자의 기준 걸음은 구간 가장자리에서 떨어진 값(3,000~4,500 / 6,000~9,000 / 11,000~14,000)에서 뽑아, 일별 변동(±15%)과 추세가 있어도 14일 평균이 배정 리그를 벗어나지 않게 했다(`DemoDataGeneratorTest`로 검증).

## 4. 순위 및 동점 처리

정렬 순서: ① 이번 주 점수 내림차순 → ② 이번 주 걸음 합 내림차순 → ③ id 오름차순.
순위는 1부터 빈틈없이 매긴다(공동 순위 없음). 점수가 같으면 측정이 객관적인 걸음으로 가린다.

**id 기준은 "의미 있는 비교"가 아니라 결정성 보장 장치다.** 점수·걸음처럼 의미 있는 기준을 모두 적용한 뒤에도 같으면 더 이상 우열을 가릴 근거가 없다. 이때 정렬 결과가 입력 순서에 따라 달라지지 않도록, 매 실행 같은 결과가 나오게 고정하는 마지막 기준으로 id를 쓴다. 이 덕분에 시연 화면·시연 가이드·단위 테스트가 항상 일치한다. 긍정 이탈자 선정의 마지막 id 기준도 같은 목적이다.

## 5. 긍정 이탈자(롤모델) 선정

`상승폭 = round1(이번 주 점수 − 지난주 점수)`

- 같은 리그에서 상승폭이 **0보다 큰** 사람 중 최댓값 1명. 아무도 오르지 않았으면 **롤모델 없음**.
- 동점이면 ① 지난주 점수가 **낮은** 사람(더 낮은 출발점에서 같은 폭을 올림 = 상대 개선율이 더 큼) → ② id 오름차순(결정성 보장 장치, 위 "순위 및 동점 처리" 참고).
- 순위 1위와 다른 사람이 될 수 있다. 긍정 이탈(positive deviance)은 같은 조건의 집단 안에서 남다르게 좋아진 사례를 찾아 배우자는 개념이므로, "가장 잘하는 사람"이 아니라 "가장 많이 좋아진 사람"을 고른다.
- 상승폭은 반올림한 점수끼리 비교한다. 부동소수점 오차(예: 0.30000000004)로 동점이 깨지는 것을 막기 위함.

## 6. 비슷한 개념 비교

> 앞 9행은 CLAUDE.md에서 비교 근거를 남기도록 한 8가지다(startActivity/ActivityResultLauncher는 Contract 역할까지 2행). 마지막 2행(dp/sp, color/drawable selector)은 구현 중 함께 정리했다.

| 비교 | 이 앱에서의 사용 | 차이와 선택 이유 |
|---|---|---|
| gravity vs layout_gravity | Intro의 로고 묶음: `layout_gravity=center` + `gravity=center_horizontal` | `layout_gravity`는 **부모 안에서 나 자신의 위치**(FrameLayout 안 가운데), `gravity`는 **내 안의 자식·글자 정렬**(로고·제목을 가로 가운데로 정렬). 묶음 자체 위치와 그 안의 정렬이 따로 필요해서 둘 다 씀 |
| x vs rawX | 스와이프 이동 거리를 `rawX`로 계산 | `x`/`y`는 **이벤트를 받은 뷰의 왼쪽 위 기준** 좌표, `rawX`/`rawY`는 **화면 전체 기준** 좌표. 이 앱은 터치를 받는 뷰가 손가락을 따라 `translationX`로 움직이므로, 손가락이 움직인 만큼 뷰도 움직여 `x`는 거의 그대로임. 실측 로그 `dx(rawX)=-700 dx(x)=0`, `dx(rawX)=-200 dx(x)=-12`. 그래서 이동 거리는 뷰 위치와 무관한 `rawX`로 계산함 |
| onKeyDown / onKeyUp / onKeyLongPress vs OnBackPressedCallback | 뒤로 가기는 `OnBackPressedCallback` | `onKeyDown`은 키를 누르는 순간, `onKeyUp`은 뗀 순간, `onKeyLongPress`는 길게 누를 때(`onKeyDown`에서 `event.startTracking()` 필요) 호출되는 **물리 키 이벤트**. 하지만 제스처 내비게이션에는 물리 키가 없고, targetSdk 36 이상에서는 예측형 뒤로 가기 때문에 `KEYCODE_BACK`이 앱에 전달되지 않음. 뒤로 가기는 버튼·제스처·툴바 ←를 모두 같은 경로로 받는 `OnBackPressedCallback`이 맞음. 키 이벤트는 볼륨 키나 하드웨어 키보드처럼 실제 키 입력을 다룰 때 쓰는 것 |
| Toast vs Notification | 화면을 보고 있을 때(저장 결과, 충전 시작, 두 번 눌러 종료) → Toast. 앱 밖에서도 알아야 할 때(부팅 후 리그 소식, 목표 달성) → Notification | Toast는 **앱 화면 위에 잠깐 떴다 사라지는** 가벼운 안내로 기록이 남지 않고 권한도 필요 없음. Notification은 **상태 표시줄·알림창에 남아** 나중에도 볼 수 있고, 누르면 화면을 여는 PendingIntent를 담을 수 있으며 33+는 권한이 필요. 그래서 알림 권한이 없을 때는 목표 달성을 Toast로 대신 보여 줌 |
| 정적 리시버 vs 동적 리시버 | BOOT_COMPLETED·GOAL_ACHIEVED → 정적(매니페스트), ACTION_POWER_CONNECTED → 동적(코드) | 정적 리시버는 **앱이 실행 중이 아니어도** 시스템이 프로세스를 띄워 전달(부팅 알림에 필수). 동적 리시버는 **등록한 컴포넌트가 살아 있는 동안만** 받음. API 26+부터 대부분의 암시적 방송(전원 연결 포함)은 정적 리시버로 받을 수 없어 동적 등록이 필수이며, BOOT_COMPLETED는 예외 목록에 있어 정적 등록 가능 |
| INVISIBLE vs GONE | 메모 입력칸, 롤모델 표시 → GONE | INVISIBLE은 안 보여도 자리를 차지하고, GONE은 자리까지 없앰. 메모 칸이 INVISIBLE이면 저장 버튼 위에 빈 공간이 남고, 롤모델 줄이 INVISIBLE이면 모든 항목 높이가 커짐 → GONE. 반대로 Main의 순위 묶음은 계산 중 **INVISIBLE**로 숨김(3단계). 자리를 유지해야 계산 전후로 카드 높이가 바뀌지 않기 때문 |
| RadioGroup vs CheckBox | 물 섭취량 → RadioGroup, 메모 남기기 → CheckBox | RadioGroup은 **여러 보기 중 정확히 하나**(물은 한 값만 가져야 함), CheckBox는 **각각 독립적인 켜기/끄기**(메모 작성 여부). 물을 정밀하게 세기 어려운 자가입력 특성상 2·4·6·8잔 구간 선택이 숫자 입력보다 빠르고, 만점 기준(8잔)과도 맞음 |
| startActivity vs ActivityResultLauncher | League·Reward → `startActivity`, Record → `ActivityResultLauncher` | `startActivity`는 **보내기만** 하고 결과를 받지 않음(조회 화면). `ActivityResultLauncher`는 실행한 화면의 결과를 **콜백으로 돌려받음**(입력 화면). 예전 `startActivityForResult`/`onActivityResult`는 requestCode로 결과를 구분해야 했고 deprecated됨. 런처는 생성 시점(프로퍼티)에 등록해 두므로 화면이 회전으로 다시 만들어져도 결과를 놓치지 않음 |
| ActivityResultContract의 역할 | `ActivityResultContracts.StartActivityForResult()` | Contract는 **"무엇을 넣으면(입력 타입) 무엇이 돌아오는지(출력 타입)"를 정한 규약**. `StartActivityForResult`는 입력 `Intent` → 출력 `ActivityResult(resultCode, data)`. 5단계의 `RequestPermission`은 입력 권한 이름(String) → 출력 허용 여부(Boolean). 같은 런처 구조에 Contract만 바꿔 화면 결과·권한 요청을 모두 처리 |
| dp vs sp | 간격·크기 → dp, 글자 → sp | 둘 다 화면 밀도와 무관한 단위지만, sp는 사용자가 설정에서 키운 **글꼴 크기**까지 반영함. 글자를 dp로 쓰면 큰 글꼴 설정이 무시되어 접근성이 떨어지고, 간격을 sp로 쓰면 글꼴 설정에 따라 레이아웃이 깨짐 |
| color selector vs drawable selector | 라디오 글자색 → `res/color/`, 카드 배경 → `res/drawable/` | color selector는 **색 하나**를 상태별로 고르고(textColor, tint 등 색 속성에 사용), drawable selector는 **그림(shape 등)**을 상태별로 고름(background 등). 카드는 모양·테두리까지 바뀌어야 해서 drawable |
