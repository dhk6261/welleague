# 개념 지도 (보고서 본문용)

> 경로 기준: `app/src/main/java/com/example/welleague/` (아래 표에서는 생략)
> 줄 번호는 최종 제출 커밋 기준이며, 모든 참조(약 200개)를 실제 코드 줄과 대조해 확인했다.

## 주차별 색인

| 주차 | 수업 개념 | 이 문서의 위치 |
|---|---|---|
| 3·4 | val/var, lateinit, by lazy, when, for/in, List/Map, null 안전성, data class, open class/override, object, companion object, 기본값·명명된 매개변수 | 1단계 전체, 2단계(lateinit·by lazy·BaseActivity), 3단계(Map·`?:`), 4단계(data class 비교·함수 타입) |
| 5 | ViewBinding, visibility(VISIBLE/INVISIBLE/GONE), inputType | 2단계(ViewBinding·GONE·inputType), 3단계(INVISIBLE) |
| 6 | LinearLayout(weight, gravity/layout_gravity), RelativeLayout, FrameLayout, GridLayout(columnSpan), ConstraintLayout | 2단계, 6단계(layout-land) |
| 7 | onTouchEvent 스와이프(x/rawX), OnBackPressedCallback, setOnClickListener/LongClickListener | 2단계(Click), 4단계 |
| 9 | strings/colors/styles, values-en, values-night, layout-land, color selector, shape, dp/sp | 2단계(styles·shape), 6단계 |
| 10 | Toast, AlertDialog, setSingleChoiceItems, DatePickerDialog, 퍼미션, 알림, 진동 | 3단계(Toast), 4단계(다이얼로그), 5단계 |
| 11 | putExtra/getXxxExtra, ActivityResultLauncher, finish(), onSaveInstanceState, 코루틴 | 2단계(finish), 3단계, 6단계(onSaveInstanceState) |
| 12 | 브로드캐스트(정적 BOOT_COMPLETED, 동적 ACTION_POWER_CONNECTED, 커스텀 GOAL_ACHIEVED) | 5단계 |

## 1단계 — 데이터 계층

| 무엇(개념) | 어디(파일:줄) | 어떻게(구현 방식) | 왜(이 기능에 쓴 이유) | 주차 |
|---|---|---|---|---|
| data class | model/DailyRecord.kt:3, model/LeagueStanding.kt:3 | 하루 기록과 순위 결과를 `data class`로 정의 | `equals`/`copy`/`toString`이 자동 생성되어 값 비교(테스트의 결정성 검사)와 로그 출력이 쉬움 | 3·4 |
| null 안전성 `?` (기본값) | model/DailyRecord.kt:8 | `note: String? = null` | 메모는 선택 입력이라 없을 수 있음을 타입으로 표현 | 3·4 |
| null 안전성 `?:`, `?.` | util/ScoreCalculator.kt:35, :42 / data/LeagueRanker.kt:27 | 기록 없는 날은 `?: continue`, `?.steps ?: 0`. 롤모델 없음은 `?.participant?.id` | 기록 누락일과 "롤모델 없음"을 NPE 없이 처리 | 3·4 |
| open class 상속 / override | model/Participant.kt:3, :9, :18, :21, :28, :33 | `Participant`(open) ← `SyntheticUser`, `MeUser`. `MeUser`가 `isMe`를 override, 공통 `toString` override | '나'와 합성 사용자는 점수 계산을 똑같이 받고 구분 표시만 달라야 함 | 3·4 |
| companion object | data/LeagueRepository.kt:17, :21, model/Participant.kt:35, model/LeagueTier.kt:11 | 저장소 MutableList, `ME_ID` 상수, `fromAverageSteps` 팩토리 | 화면 여러 곳에서 인스턴스 없이 같은 메모리 데이터에 접근(과제 요건: companion object 안 MutableList) | 3·4 |
| object (싱글턴) | util/ScoreCalculator.kt:8, data/LeagueRanker.kt:7, data/DemoDataGenerator.kt:11, util/DateUtils.kt:7 | 상태 없는 계산 로직을 `object`로 정의 | 상태가 없으므로 인스턴스를 만들 이유가 없고, 단위 테스트에서 바로 호출 가능 | 3·4 |
| when (조건식) | model/LeagueTier.kt:12, util/ScoreCalculator.kt:26 | 평균 걸음 → 리그, 수면 시간 → 0~1 비율 | 구간 분기를 if-else 사슬보다 읽기 쉽게 표현 | 3·4 |
| for / in, 범위 | util/ScoreCalculator.kt:34, data/DemoDataGenerator.kt:44, :72, data/LeagueRepository.kt:65 | 7일 범위 `a..b`, `downTo`, `LeagueTier.entries` 순회 | 주간 합산·데모 날짜 생성·리그별 로그 | 3·4 |
| List / Map | data/DemoDataGenerator.kt:18, :29 / data/LeagueRepository.kt:40 | 리그별 걸음 구간 `Map<LeagueTier, IntRange>`, `filter`/`map`/`sortedWith` | 리그별 설정을 키로 찾고, 컬렉션 연산으로 순위 계산 | 3·4 |
| 기본값·명명된 매개변수 | data/DemoDataGenerator.kt:30, :69 / data/LeagueRepository.kt:32~33, :42 | `seed = DEFAULT_SEED`, `allowSkip = true`, `today = ...` 를 이름 붙여 호출 | 테스트에서는 날짜·시드를 주입하고, 앱에서는 기본값 사용 | 3·4 |
| val / var | model/Participant.kt:4~7, ui/MainActivity.kt:36, :37, ui/RecordActivity.kt:29 | 모델 필드는 모두 `val`(바뀌는 건 `records` 리스트의 내용뿐). 화면에서 실제로 바뀌는 상태만 `var`(진행 중인 계산 Job, 마지막 뒤로 가기 시각, 선택한 날짜) | 불변을 기본으로 두어 의도치 않은 변경을 막음 | 3·4 |
| 문자열 리소스(string-array) | res/values/strings.xml:3, :123 | 합성 사용자 이름·'나'·리그 이름을 리소스로 | 하드코딩 금지 규칙, 이후 values-en 대응 | 9 |
| Log.d 검증 | data/LeagueRepository.kt:37, :66, :69 | 태그 `WL`로 리그별 순위·롤모델 출력 | 화면 없이 1단계 로직을 Logcat으로 확인 | - |

## 2단계 — 화면 뼈대

> 레이아웃 경로: `app/src/main/res/layout/`

| 무엇(개념) | 어디(파일:줄) | 어떻게(구현 방식) | 왜(이 기능에 쓴 이유) | 주차 |
|---|---|---|---|---|
| lateinit | ui/MainActivity.kt:35, ui/IntroActivity.kt:9, ui/RecordActivity.kt:28 | `private lateinit var binding` 선언 후 `onCreate`에서 inflate | 바인딩은 `onCreate` 전에는 만들 수 없지만 이후로는 절대 null이 아니므로, nullable(`?`)로 두고 매번 `!!`·`?.`를 쓰는 것보다 의도가 분명 | 3·4 |
| by lazy | ui/LeagueActivity.kt:23, ui/RewardActivity.kt:13, :14 | `private val binding by lazy { ...inflate(layoutInflater) }`, 잠금 배지 투명도 | 처음 접근할 때 한 번만 생성되고 `val`로 고정됨. `lateinit`과 비교해 보여 주려고 두 방식을 화면별로 나눠 씀 | 3·4 |
| ViewBinding | 모든 ui/*Activity.kt, ui/LeagueActivity.kt:72, ui/RewardActivity.kt:32 | `ActivityXxxBinding.inflate`, 항목은 `ItemStandingBinding.inflate(inflater, parent, false)` | `findViewById` 형변환·오타로 인한 런타임 오류를 컴파일 타임에 막음 | 5 |
| visibility VISIBLE/GONE | ui/RecordActivity.kt:43, ui/LeagueActivity.kt:83, layout/activity_record.xml:153, layout/item_standing.xml:63 | 메모 체크 시 입력칸 GONE↔VISIBLE, 롤모델 표시는 해당자만 VISIBLE | 안 보일 때 자리도 차지하지 않아야 하는 요소라 INVISIBLE이 아닌 GONE | 5 |
| inputType | layout/activity_record.xml:72, :88, :151 | 걸음 `number`, 수면 `numberDecimal`, 메모 `textMultiLine` | 입력값에 맞는 키패드를 띄워 잘못된 입력을 원천 차단 | 5 |
| open class 상속 / override (Activity) | ui/BaseActivity.kt:11, :12, :14, :37 / ui/MainActivity.kt:34 | 공통 부모 `BaseActivity`(edge-to-edge, 툴바, Up 처리). Intro·Main은 `showUpButton`을 false로 override | 5개 화면에 같은 코드를 반복하지 않음 | 3·4 |
| null 안전성 `?.let ?:` | ui/MainActivity.kt:152~156, ui/BaseActivity.kt:20 | 오늘 기록이 없으면 "—", 툴바 없는 화면(Intro)은 건너뜀 | 기록 누락·선택 인자를 NPE 없이 처리 | 3·4 |
| FrameLayout | layout/activity_intro.xml:2 | 로고 묶음 `layout_gravity=center`, 하단 버튼 묶음 `layout_gravity=bottom`. 루트는 FrameLayout을 상속한 `SwipeFrameLayout`(4단계 스와이프) | 겹쳐 놓고 위치만 지정하면 되는 단순 화면에 가장 가벼운 레이아웃 | 6 |
| gravity / layout_gravity | layout/activity_intro.xml:14~15, :45~46 | 같은 LinearLayout에 `layout_gravity`(부모 안에서 나의 위치)와 `gravity`(내 안에서 자식 정렬)를 함께 씀 | 두 속성의 차이를 한 뷰에서 보여 줌 | 6 |
| ConstraintLayout | layout/activity_main.xml:2, :28, :91, :103, :190, :200 | 툴바→카드→제목→타일 순으로 위에서 아래로 연결, 버튼 줄은 화면 아래에 고정 | 중첩 없이 위·아래 기준을 동시에 잡음 | 6 |
| LinearLayout weight | layout/activity_main.xml:109, :132, :154, :209~226, layout/activity_record.xml:109~133 | 타일·버튼·라디오를 `width=0dp, weight=1`로 균등 분할 | 화면 폭과 관계없이 1:1:1 비율 유지 | 6 |
| RelativeLayout align | layout/item_standing.xml:15~16, :25~26, :34~35, :45~46, :53~54 | 순위는 왼쪽 세로 중앙, 점수는 오른쪽 위, 상승폭은 점수 아래 오른쪽 정렬, 이름은 순위와 점수 사이 | 항목 내 요소들이 서로를 기준으로 배치되는 구조 | 6 |
| GridLayout columnSpan | layout/activity_reward.xml:19, :23, :30, :38 / ui/RewardActivity.kt:41~47 | 2열 그리드. 헤더·요약은 `columnSpan=2`, 배지 칸은 코드에서 `spec(UNDEFINED, 1f)`로 균등 폭 추가 | 배지 카드 격자 + 전체 폭 제목 구성 | 6 |
| 동적 리스트(LinearLayout addView) | ui/LeagueActivity.kt:47, :53, ui/RewardActivity.kt:47 | `removeAllViews` 후 순위마다 항목 뷰를 inflate해 `addView` | RecyclerView 금지 규칙. 10명 고정이라 재활용 없이도 충분 | 5·6 |
| setOnClickListener | ui/MainActivity.kt:60~67, ui/IntroActivity.kt:17 | 버튼 클릭 시 화면 이동 | 기본 이벤트 처리 | 7 |
| startActivity / finish() | ui/MainActivity.kt:62, :67, ui/IntroActivity.kt:23~24 | Main에서 각 화면을 `startActivity`, Intro는 Main을 띄운 뒤 `finish()` | Intro를 백스택에서 빼서 Main에서 뒤로 가기를 누르면 바로 종료 | 11 |
| styles / colors / dimens(dp·sp) | res/values/styles.xml:7, :12, res/values/colors.xml:3, res/values/dimens.xml:5, :9 | 카드·글자 스타일, 색, 간격(dp)·글자 크기(sp)를 리소스로 | 하드코딩 금지, 다크 모드·글꼴 크기 변경 대응 준비 | 9 |
| shape drawable | res/drawable/bg_card.xml:2~5, res/drawable/bg_card_me.xml:2~5 | 둥근 모서리 카드, '나' 강조 카드(테두리 강조) | 이미지 없이 XML로 카드 배경 표현 | 9 |

## 3단계 — 핵심 흐름 (결과 반영·Extra·코루틴)

| 무엇(개념) | 어디(파일:줄) | 어떻게(구현 방식) | 왜(이 기능에 쓴 이유) | 주차 |
|---|---|---|---|---|
| ActivityResultLauncher (StartActivityForResult) | ui/MainActivity.kt:39~41, :111~113, :116~125 | `registerForActivityResult(StartActivityForResult())`를 프로퍼티로 등록, `launch(intent)`로 Record 실행, 콜백에서 `RESULT_OK`와 결과 Intent 처리 | Record가 저장했는지·어떤 날을 저장했는지 Main이 돌려받아 Toast와 배지 지급에 사용 | 11 |
| setResult / finish() | ui/RecordActivity.kt:154~158 | 저장 성공 시 `setResult(RESULT_OK, Intent().putExtra(...))` 후 `finish()` | 결과를 돌려주고 화면을 닫아 Main으로 복귀. 뒤로 가기로 나가면 `RESULT_CANCELED`라 아무것도 하지 않음 | 11 |
| putExtra / getXxxExtra | ui/MainActivity.kt:64, :112, :119, :121 / ui/RecordActivity.kt:37, :156 / ui/LeagueActivity.kt:31~34 | Main→Record `Long`(날짜), Record→Main `Long`·`Boolean`(저장일·수정 여부), Main→League `String`(리그 이름) | 화면 간 필요한 최소 값만 전달. 키는 각 화면 `companion object`의 `const val`로 정의(ui/RecordActivity.kt:169~171, ui/LeagueActivity.kt:114) | 11 |
| null 안전성 `?:` (Extra 기본값) | ui/LeagueActivity.kt:31~34, ui/MainActivity.kt:118 | 리그 Extra가 없거나 잘못되면 `?: me.tier`, 결과 Intent가 없으면 `?: return` | 외부에서 잘못된 Intent로 열려도 크래시 없이 기본값으로 동작 | 3·4 |
| 코루틴 (lifecycleScope + Dispatchers.Default) | ui/MainActivity.kt:135~146, ui/LeagueActivity.kt:50~56 | `lifecycleScope.launch { withContext(Dispatchers.Default) { 순위 계산 } ; UI 갱신 }` | 순위 계산을 메인 스레드 밖에서 실행해 ANR 방지. 화면이 종료되면 lifecycleScope가 작업을 자동 취소 | 11 |
| Job 취소 | ui/MainActivity.kt:36, :134~135 | 새 계산을 시작하기 전에 이전 `rankingJob`을 `cancel()` | `onResume`이 여러 번 불려도 이전 계산 결과가 나중에 덮어쓰지 않게 함 | 11 |
| synchronized (공유 데이터 보호) | data/LeagueRepository.kt:43, :45~49 | 순위 계산(Default 스레드)과 기록 저장(메인 스레드)을 같은 lock으로 감쌈 | 계산 도중 리스트가 바뀌어 `ConcurrentModificationException`이 나는 것을 방지 | 11 |
| visibility INVISIBLE | ui/MainActivity.kt:132, layout/activity_main.xml:53 | 계산 중에는 순위 묶음을 INVISIBLE, ProgressBar를 VISIBLE로. 끝나면 반대로 | 자리를 유지해서 계산 전후로 카드 높이가 바뀌지 않게 함(GONE이면 카드가 줄었다 늘어남) | 5 |
| 입력 검증 (`toIntOrNull`, `!in`, `error`) | ui/RecordActivity.kt:132~145 | 숫자 변환 실패는 null로 받고, 범위 밖이면 `EditText.error`, 물 미선택은 Toast | 잘못된 입력으로 크래시 나거나 이상한 기록이 저장되지 않게 함 | 3·4, 5 |
| Map | ui/RecordActivity.kt:175~180 | 라디오 버튼 id → 물 잔 수 `Map<Int, Int>` | 선택된 버튼에서 값을 바로 꺼내고, 미선택(-1)이면 null이 되어 검증과 연결됨 | 3·4 |
| Toast | ui/MainActivity.kt:123, :180, ui/RecordActivity.kt:144 | 저장·수정 결과, 새 배지, 물 미선택 안내 | 사용자가 앱을 보고 있을 때 잠깐 보여 주면 되는 피드백 | 10 |
| Log.d (스레드 확인) | ui/MainActivity.kt:137 | 계산 블록 안에서 현재 스레드 이름 출력 → `DefaultDispatcher-worker-N` | 순위 계산이 실제로 메인 스레드 밖에서 도는지 Logcat으로 증명 | 11 |

## 4단계 — 이벤트·다이얼로그

| 무엇(개념) | 어디(파일:줄) | 어떻게(구현 방식) | 왜(이 기능에 쓴 이유) | 주차 |
|---|---|---|---|---|
| onTouchEvent 스와이프 | ui/SwipeFrameLayout.kt:25~54, layout/activity_intro.xml:2, ui/IntroActivity.kt:18 | FrameLayout을 상속한 커스텀 뷰에서 `onTouchEvent`를 override. DOWN에서 시작점 기록, MOVE에서 손가락을 따라 `translationX` 이동, UP에서 기준(120dp)보다 왼쪽으로 밀었으면 화면 밖으로 밀어내고 Main으로 이동, 아니면 원위치 | 시작 화면을 "밀어서 시작"하는 자연스러운 제스처. 시작하기 버튼과 같은 동작이라 둘 중 무엇을 써도 됨 | 7 |
| x vs rawX | ui/SwipeFrameLayout.kt:29, :33, :37~39 | 이동 거리는 `rawX`(화면 기준)로 계산. 비교용으로 `x`(뷰 기준) 이동 거리도 로그에 출력 | 뷰가 손가락을 따라 움직이므로 `x`는 거의 변하지 않음. 실측 로그: `dx(rawX)=-700 dx(x)=0` → rawX가 맞는 값 | 7 |
| performClick (접근성) | ui/SwipeFrameLayout.kt:44, :56 | 거의 움직이지 않은 터치는 `performClick()` 호출 | onTouchEvent를 override하면 클릭 처리가 빠져 접근성 서비스가 인식하지 못함(lint `ClickableViewAccessibility`) | 7 |
| 함수 타입 프로퍼티(콜백) | ui/SwipeFrameLayout.kt:18, ui/IntroActivity.kt:18 | `var onSwipeLeft: (() -> Unit)?`에 람다를 넣고 `?.invoke()` | 뷰는 "왼쪽으로 밀렸다"만 알리고, 무엇을 할지는 Activity가 정함 | 3·4 |
| OnBackPressedCallback (확인 다이얼로그) | ui/RecordActivity.kt:48~52, :119~129 | 입력이 저장된 기록과 다르면 "저장하지 않고 나갈까요?" AlertDialog, 같으면 바로 `finish()` | 실수로 뒤로 가서 입력을 잃는 것을 방지. 툴바 ←도 `onBackPressedDispatcher`로 보내므로 같은 확인을 거침(ui/BaseActivity.kt:37~40) | 7 |
| OnBackPressedCallback (두 번 눌러 종료) | ui/MainActivity.kt:73~83 | 2초 안에 두 번 눌러야 `finish()`, 첫 번째는 Toast 안내 | Main은 마지막 화면이라 한 번 실수로 누르면 앱이 닫힘. 시간 측정은 시계 변경 영향이 없는 `SystemClock.elapsedRealtime()` | 7 |
| data class 동등성 비교 | ui/RecordActivity.kt:20~26, :119~120 | 화면 입력과 저장된 기록을 같은 `FormState` data class로 만들어 `!=` 비교 | `equals`가 자동 생성되어 필드 5개를 한 번에 비교. 저장소 기준이라 회전 후에도 판단이 같음 | 3·4 |
| DatePickerDialog | ui/RecordActivity.kt:69~82, :84~89 | 현재 선택 날짜로 열고, `minDate`=13일 전, `maxDate`=오늘. 고르면 그날 기록이 있으면 불러옴 | 점수에 반영되는 최근 14일만 고를 수 있게 해 의미 없는 기록(미래·오래된 날짜)을 막음 | 10 |
| AlertDialog + setSingleChoiceItems | ui/LeagueActivity.kt:59~69 | 리그 3개를 라디오 목록으로 보여 주고 현재 리그를 체크. 고르면 바로 다시 그리고 닫음 | 보기 중 하나만 고르는 선택이라 단일 선택 목록이 적합. 확인 버튼 없이 한 번 터치로 끝남 | 10 |
| setOnLongClickListener | ui/LeagueActivity.kt:88~91 | 순위 카드를 길게 누르면 상세 다이얼로그, `true`를 반환해 이벤트 소비 | 짧은 터치는 스크롤과 겹치므로 "추가 정보"는 길게 누르기로 분리 | 7 |
| AlertDialog (상세 정보) | ui/LeagueActivity.kt:95~111, util/ScoreCalculator.kt:44~53 | 이번 주·지난주 평균(걸음·수면·물), 기록 일수, 점수 변화. 롤모델이면 안내 문구 추가 | 긍정 이탈자에게 "무엇이 달라졌는지" 배우게 하는 것이 이 앱의 목적 | 10 |
| MaterialAlertDialogBuilder | ui/RecordActivity.kt:123, ui/LeagueActivity.kt:62, :106 | `AlertDialog.Builder` 대신 사용(결과는 같은 `AlertDialog`) | Material 3 테마와 모양을 맞춤. 기본 Builder는 회색 버튼 영역의 구형 모양 | 10 |
| 테마 오버레이(DatePicker 색) | res/values/themes.xml:7, :12~16 | `android:datePickerDialogTheme`에 앱 색을 넣은 오버레이 지정 | 날짜 선택창의 강조색을 앱 색(초록)과 통일 | 9 |

## 5단계 — 퍼미션·알림·진동·브로드캐스트

| 무엇(개념) | 어디(파일:줄) | 어떻게(구현 방식) | 왜(이 기능에 쓴 이유) | 주차 |
|---|---|---|---|---|
| 퍼미션 선언 | AndroidManifest.xml:5~7 | `POST_NOTIFICATIONS`(위험 권한, 33+), `VIBRATE`·`RECEIVE_BOOT_COMPLETED`(일반 권한, 설치 시 자동 허용) | 알림·진동·부팅 수신에 필요 | 10 |
| ActivityResultLauncher (RequestPermission) | ui/MainActivity.kt:43~48, :159~175 | `RequestPermission()` Contract로 런처 등록, 33 미만이거나 이미 허용이면 요청 안 함, 거부 이력이 있으면(`shouldShowRequestPermissionRationale`) 이유 다이얼로그 먼저 | 3단계 화면 결과 런처와 같은 구조에 Contract만 바꿔 권한 요청 | 10 |
| 퍼미션 거부 시 동작 | ui/MainActivity.kt:47, receiver/GoalAchievedReceiver.kt:24~28, util/NotificationHelper.kt:79~87 | 거부하면 안내 Toast. 알림을 못 올리면 `post`가 false를 돌려주고 리시버가 Toast로 대신 알림. 배지 지급은 권한과 무관하게 진행 | 과제 요건: 거부해도 크래시 없이 동작. 실측: 거부 상태에서 데모 버튼 → Toast + 배지 지급 | 10 |
| Build.VERSION.SDK_INT 분기 | util/NotificationHelper.kt:29, :80, util/VibrationHelper.kt:16, :25, ui/MainActivity.kt:160 | 채널은 26+, 알림 권한은 33+, VibratorManager는 31+, VibrationEffect는 26+ | minSdk 24부터 37까지 같은 코드로 동작 | 10 |
| NotificationChannel 2개 | util/NotificationHelper.kt:28~42, WellLeagueApp.kt:11 | "리그 소식"(IMPORTANCE_DEFAULT), "목표 달성"(IMPORTANCE_HIGH, 화면 위에 뜨는 heads-up). Application에서 한 번 생성 | 사용자가 설정에서 종류별로 끄고 켤 수 있게 분리. 리시버(부팅 직후 등)가 먼저 실행돼도 채널이 있도록 Application에서 생성 | 10 |
| NotificationCompat.Builder | util/NotificationHelper.kt:51~58, :67~75 | 작은 아이콘(벡터), 제목·내용, 우선순위, `setAutoCancel(true)` | 26 미만에서도 같은 코드로 알림 생성(호환 라이브러리) | 10 |
| PendingIntent | util/NotificationHelper.kt:47~50, :63~65 | 리그 소식 → Main(`FLAG_IMMUTABLE`). 목표 달성 → `TaskStackBuilder`로 Main→Reward 백스택을 만든 PendingIntent | 알림을 누르면 관련 화면으로 이동. TaskStackBuilder 덕분에 Reward에서 뒤로 가면 Main으로 돌아옴(실측) | 10 |
| 진동 (VibratorManager / Vibrator) | util/VibrationHelper.kt:24~30 | 31+ `VibratorManager.defaultVibrator`, 그 아래는 `VIBRATOR_SERVICE`로 `Vibrator` | 31에서 Vibrator 직접 획득 방식이 deprecated되어 분기 | 10 |
| VibrationEffect | util/VibrationHelper.kt:13~22 | 26+ `VibrationEffect.createWaveform(0,120,80,220ms, 반복 없음)`, 그 아래는 deprecated `vibrate(pattern, -1)` | "두 번 톡톡" 패턴으로 목표 달성을 손끝으로 알림. 실측: 시스템 진동 기록에 이 패턴이 그대로 남음 | 10 |
| 정적 리시버 BOOT_COMPLETED | AndroidManifest.xml:51~57, receiver/BootReceiver.kt:11~15 | 매니페스트에 등록, 부팅되면 "리그 소식" 알림 | 앱을 열지 않아도 받아야 하므로 정적 등록. 실측: 재부팅 후 앱 프로세스가 이 리시버 때문에 시작되고 알림이 올라감 | 12 |
| 동적 리시버 ACTION_POWER_CONNECTED | ui/MainActivity.kt:50~52, :86~103, receiver/PowerConnectedReceiver.kt:9~15 | Main `onStart`에서 `ContextCompat.registerReceiver(..., RECEIVER_NOT_EXPORTED)`, `onStop`에서 해제. 충전 시작 시 Toast | API 26+부터 이 방송은 매니페스트 등록으로 받을 수 없음. 화면이 보일 때만 의미 있는 안내라 화면 수명에 맞춤. 실측: Main일 때 수신, 보상 화면에 있을 때는 미수신 | 12 |
| 커스텀 브로드캐스트 GOAL_ACHIEVED (보내기) | receiver/GoalAchievedReceiver.kt:36~43, ui/MainActivity.kt:68~71, ui/RecordActivity.kt:152~153 | `sendBroadcast(Intent(ACTION).setPackage(packageName).putExtra(...))`. 데모 버튼과, 저장한 걸음이 리그 목표 이상일 때 발생 | 기록 화면은 "목표를 넘었다"만 알리고, 배지·진동·알림은 리시버가 처리해 역할을 분리 | 12 |
| 커스텀 브로드캐스트 GOAL_ACHIEVED (받기) | AndroidManifest.xml:58~64, receiver/GoalAchievedReceiver.kt:16~29 | `exported=false` 정적 리시버. 배지 지급 → 진동 → 알림(권한 없으면 Toast) | 다른 앱이 보내거나 받지 못하게 비공개. 화면이 꺼져 있어도 동작 | 12 |
| 함수 타입 생성자 인자 | receiver/PowerConnectedReceiver.kt:9 | `PowerConnectedReceiver(onConnected: () -> Unit)` | 리시버는 "충전 시작"만 알리고 무엇을 보여 줄지는 화면이 정함 | 3·4 |
| 화면 재진입 시 갱신 | ui/RewardActivity.kt:22~25, :29 | 배지 그리드를 `onResume`마다 다시 그림(기존 칸 `removeViews`) | 리시버가 백그라운드에서 배지를 준 뒤 화면으로 돌아와도 최신 상태 | 11 |

## 6단계 — 리소스 정리 (다국어·다크 모드·가로 화면·셀렉터·상태 저장)

> 리소스 경로: `app/src/main/res/`

| 무엇(개념) | 어디(파일:줄) | 어떻게(구현 방식) | 왜(이 기능에 쓴 이유) | 주차 |
|---|---|---|---|---|
| strings.xml (기본 = 한국어) | values/strings.xml:2, :3 | 화면 문자열 전부를 리소스로. 이모지·기호 서식처럼 번역하지 않는 값은 `translatable="false"` | 하드코딩 금지 규칙, 언어별 리소스 교체의 기준 | 9 |
| values-en (영어) | values-en/strings.xml:2, :26, :111 | 기본 문자열과 같은 이름으로 영어 문자열 전부 + 합성 사용자 영어 이름 29개 | 기기 언어가 영어면 자동으로 영어 화면. 서식 지정자(`%1$d` 등)는 두 언어가 같도록 검사함 | 9 |
| plurals | values/strings.xml(`stat_water_value`), values-en/strings.xml, ui/MainActivity.kt:155 | 한국어는 `other` 하나, 영어는 `one`("1 cup")/`other`("4 cups"). `getQuantityString` | 영어는 수에 따라 단어가 바뀜. 한국어는 바뀌지 않아 하나로 충분 | 9 |
| 앱별 언어 설정 | xml/locales_config.xml, AndroidManifest.xml:16, :20 | `localeConfig`로 ko·en 선언 → Android 13+ 설정의 "앱 언어"에서 앱만 언어 변경 | 시스템 언어(에뮬레이터 기본 영어)를 바꾸지 않고 한국어로 시연 가능 | 9 |
| values-night (다크 모드) | values-night/colors.xml:3, :8 (values/colors.xml:3, :8과 같은 이름) | 같은 색 이름을 어두운 배경·밝은 글자용 값으로 재정의. 테마는 `DayNight`라 시스템 설정을 따름 | 레이아웃·코드는 `@color/이름`만 쓰므로 색 리소스만 바꿔 전 화면이 다크 모드 대응 | 9 |
| 화면 전용 색 분리 | values/colors.xml, values-night/colors.xml (`wl_intro_bg` 등), layout/activity_intro.xml:7 | Intro 배경은 primary 대신 전용 색. 다크에서는 짙은 초록 | 다크 모드의 primary(밝은 초록)를 배경으로 쓰면 오히려 화면이 밝아지고 상태 표시줄 아이콘이 안 보였음(실측 후 수정) | 9 |
| layout-land (League) | layout-land/activity_league.xml:24, :62 | 왼쪽 리그 정보·버튼, 오른쪽 순위 목록(weight 2:3). id·뷰 타입은 세로와 동일 | 가로에서 세로 배치를 그대로 쓰면 목록이 3개 정도만 보임. ViewBinding 클래스를 공유하려면 id·타입이 같아야 함 | 9 |
| layout-land (Main) | layout-land/activity_main.xml:20, :30, :194 | `Guideline`(62%)으로 왼쪽 스크롤 요약·오른쪽 세로 버튼 줄 | 세로 배치는 가로에서 버튼이 타일 위에 겹쳤음(실측). ConstraintLayout Guideline으로 비율 분할 | 6, 9 |
| layout-land (Intro) + layout_gravity 조합 | layout-land/activity_intro.xml:14, :46 | FrameLayout 안에서 로고 묶음 `center_vertical\|start`, 버튼 묶음 `center_vertical\|end` | 세로의 `center`/`bottom` 배치는 가로에서 겹쳤음(실측). 같은 FrameLayout에 layout_gravity만 바꿔 좌우 배치 | 6, 9 |
| color selector | color/selector_choice_text.xml, values/styles.xml:34, layout/activity_record.xml:105~138 | `state_checked`면 primary, 아니면 보조 글자색. 라디오 4개·체크박스에 `WL.Choice` 스타일로 적용 | 선택된 물 섭취량·메모 여부가 글자색으로도 드러남 | 9 |
| drawable selector | drawable/selector_standing_card.xml, drawable/selector_standing_card_me.xml, layout/item_standing.xml:5, ui/LeagueActivity.kt:85 | `state_pressed`면 눌린 카드 shape, 아니면 기본 카드 | 길게 누르기(상세 보기) 중에 카드가 눌렸다는 피드백 | 9 |
| shape drawable (카드·배지) | drawable/bg_card.xml, bg_card_me.xml, bg_card_pressed.xml, bg_badge_earned.xml, bg_chip_role_model.xml, ui/RewardActivity.kt:39, layout/item_standing.xml:56 | 둥근 모서리·테두리·배경색을 XML로. 획득 배지는 금색 테두리, 롤모델 표시는 둥근 칩 | 이미지 없이 해상도와 무관하게 선명. 다크 모드 색도 자동 적용 | 9 |
| dp / sp | values/dimens.xml:5, :9, :16, :20 | 간격·모서리·테두리 두께는 dp, 글자는 sp. shape의 테두리 두께도 `@dimen/stroke_thin/thick`로 | dp는 화면 밀도와 무관한 물리 크기, sp는 사용자 글꼴 크기 설정까지 반영 | 9 |
| onSaveInstanceState (Record) | ui/RecordActivity.kt:37~38, :55~58, :173 | DatePicker로 고른 날짜(epochDay)를 Bundle에 저장, `onCreate`에서 Extra보다 먼저 복원 | 회전하면 Activity가 다시 만들어져 Extra의 원래 날짜로 돌아가는 문제 방지. 입력칸·라디오·체크박스는 id가 있어 시스템이 자동 저장 | 11 |
| onSaveInstanceState (League) | ui/LeagueActivity.kt:31, :39~42, :115 | 다이얼로그로 바꾼 리그 이름을 저장·복원 | 회전 후 다시 "내 리그"로 돌아가지 않게 함(실측: 하이스텝 유지) | 11 |
