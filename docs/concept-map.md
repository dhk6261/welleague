# 개념 지도 (보고서 본문용)

> 경로 기준: `app/src/main/java/com/example/welleague/` (아래 표에서는 생략)
> 줄 번호는 마지막 갱신 단계의 커밋 기준이다. 단계가 끝날 때마다 다시 맞춘다.

## 1단계 — 데이터 계층

| 무엇(개념) | 어디(파일:줄) | 어떻게(구현 방식) | 왜(이 기능에 쓴 이유) | 주차 |
|---|---|---|---|---|
| data class | model/DailyRecord.kt:3, model/LeagueStanding.kt:3 | 하루 기록과 순위 결과를 `data class`로 정의 | `equals`/`copy`/`toString`이 자동 생성되어 값 비교(테스트의 결정성 검사)와 로그 출력이 쉬움 | 3·4 |
| null 안전성 `?` (기본값) | model/DailyRecord.kt:8 | `note: String? = null` | 메모는 선택 입력이라 없을 수 있음을 타입으로 표현 | 3·4 |
| null 안전성 `?:`, `?.` | util/ScoreCalculator.kt:34, :41 / data/LeagueRanker.kt:27 | 기록 없는 날은 `?: continue`, `?.steps ?: 0`. 롤모델 없음은 `?.participant?.id` | 기록 누락일과 "롤모델 없음"을 NPE 없이 처리 | 3·4 |
| open class 상속 / override | model/Participant.kt:3, :9, :18, :21, :28, :33 | `Participant`(open) ← `SyntheticUser`, `MeUser`. `MeUser`가 `isMe`를 override, 공통 `toString` override | '나'와 합성 사용자는 점수 계산을 똑같이 받고 구분 표시만 달라야 함 | 3·4 |
| companion object | data/LeagueRepository.kt:17, :21, model/Participant.kt:35, model/LeagueTier.kt:11 | 저장소 MutableList, `ME_ID` 상수, `fromAverageSteps` 팩토리 | 화면 여러 곳에서 인스턴스 없이 같은 메모리 데이터에 접근(과제 요건: companion object 안 MutableList) | 3·4 |
| object (싱글턴) | util/ScoreCalculator.kt:7, data/LeagueRanker.kt:7, data/DemoDataGenerator.kt:11, util/DateUtils.kt:5 | 상태 없는 계산 로직을 `object`로 정의 | 상태가 없으므로 인스턴스를 만들 이유가 없고, 단위 테스트에서 바로 호출 가능 | 3·4 |
| when (조건식) | model/LeagueTier.kt:12, util/ScoreCalculator.kt:25 | 평균 걸음 → 리그, 수면 시간 → 0~1 비율 | 구간 분기를 if-else 사슬보다 읽기 쉽게 표현 | 3·4 |
| for / in, 범위 | util/ScoreCalculator.kt:33, data/DemoDataGenerator.kt:44, :72, data/LeagueRepository.kt:65 | 7일 범위 `a..b`, `downTo`, `LeagueTier.entries` 순회 | 주간 합산·데모 날짜 생성·리그별 로그 | 3·4 |
| List / Map | data/DemoDataGenerator.kt:18, :29 / data/LeagueRepository.kt:40 | 리그별 걸음 구간 `Map<LeagueTier, IntRange>`, `filter`/`map`/`sortedWith` | 리그별 설정을 키로 찾고, 컬렉션 연산으로 순위 계산 | 3·4 |
| 기본값·명명된 매개변수 | data/DemoDataGenerator.kt:30, :69 / data/LeagueRepository.kt:32~33, :42 | `seed = DEFAULT_SEED`, `allowSkip = true`, `today = ...` 를 이름 붙여 호출 | 테스트에서는 날짜·시드를 주입하고, 앱에서는 기본값 사용 | 3·4 |
| val / var | 전 파일 | 모델 필드는 `val`, 바뀌는 건 `records`(MutableList)뿐 | 불변을 기본으로 두어 의도치 않은 변경을 막음 | 3·4 |
| 문자열 리소스(string-array) | res/values/strings.xml | 합성 사용자 이름·'나'·리그 이름을 리소스로 | 하드코딩 금지 규칙, 이후 values-en 대응 | 9 |
| Log.d 검증 | data/LeagueRepository.kt:37, :66, :69 | 태그 `WL`로 리그별 순위·롤모델 출력 | 화면 없이 1단계 로직을 Logcat으로 확인 | 1단계 |

## 2단계 — 화면 뼈대

> 레이아웃 경로: `app/src/main/res/layout/`

| 무엇(개념) | 어디(파일:줄) | 어떻게(구현 방식) | 왜(이 기능에 쓴 이유) | 주차 |
|---|---|---|---|---|
| lateinit | ui/MainActivity.kt:27, ui/IntroActivity.kt:9, ui/RecordActivity.kt:27 | `private lateinit var binding` 선언 후 `onCreate`에서 inflate | 바인딩은 `onCreate` 전에는 만들 수 없지만 이후로는 절대 null이 아니므로, nullable(`?`)로 두고 매번 `!!`·`?.`를 쓰는 것보다 의도가 분명 | 3·4 |
| by lazy | ui/LeagueActivity.kt:23, ui/RewardActivity.kt:13, :14 | `private val binding by lazy { ...inflate(layoutInflater) }`, 잠금 배지 투명도 | 처음 접근할 때 한 번만 생성되고 `val`로 고정됨. `lateinit`과 비교해 보여 주려고 두 방식을 화면별로 나눠 씀 | 3·4 |
| ViewBinding | 모든 ui/*Activity.kt, ui/LeagueActivity.kt:66, ui/RewardActivity.kt:27 | `ActivityXxxBinding.inflate`, 항목은 `ItemStandingBinding.inflate(inflater, parent, false)` | `findViewById` 형변환·오타로 인한 런타임 오류를 컴파일 타임에 막음 | 5 |
| visibility VISIBLE/GONE | ui/RecordActivity.kt:41, ui/LeagueActivity.kt:77, layout/activity_record.xml:142, layout/item_standing.xml:58 | 메모 체크 시 입력칸 GONE↔VISIBLE, 롤모델 표시는 해당자만 VISIBLE | 안 보일 때 자리도 차지하지 않아야 하는 요소라 INVISIBLE이 아닌 GONE | 5 |
| inputType | layout/activity_record.xml:66, :82, :140 | 걸음 `number`, 수면 `numberDecimal`, 메모 `textMultiLine` | 입력값에 맞는 키패드를 띄워 잘못된 입력을 원천 차단 | 5 |
| open class 상속 / override (Activity) | ui/BaseActivity.kt:11, :12, :14, :37 / ui/MainActivity.kt:26 | 공통 부모 `BaseActivity`(edge-to-edge, 툴바, Up 처리). Intro·Main은 `showUpButton`을 false로 override | 5개 화면에 같은 코드를 반복하지 않음 | 3·4 |
| null 안전성 `?.let ?:` | ui/MainActivity.kt:110~112, ui/BaseActivity.kt:20 | 오늘 기록이 없으면 "—", 툴바 없는 화면(Intro)은 건너뜀 | 기록 누락·선택 인자를 NPE 없이 처리 | 3·4 |
| FrameLayout | layout/activity_intro.xml:2 | 로고 묶음 `layout_gravity=center`, 하단 버튼 묶음 `layout_gravity=bottom` | 겹쳐 놓고 위치만 지정하면 되는 단순 화면에 가장 가벼운 레이아웃 | 6 |
| gravity / layout_gravity | layout/activity_intro.xml:13~14, :44~45 | 같은 LinearLayout에 `layout_gravity`(부모 안에서 나의 위치)와 `gravity`(내 안에서 자식 정렬)를 함께 씀 | 두 속성의 차이를 한 뷰에서 보여 줌 | 6 |
| ConstraintLayout | layout/activity_main.xml:2, :28, :70, :82, :159, :169 | 툴바→카드→제목→타일 순으로 위에서 아래로 연결, 버튼 줄은 화면 아래에 고정 | 중첩 없이 위·아래 기준을 동시에 잡음 | 6 |
| LinearLayout weight | layout/activity_main.xml:88, :111, :133, :178~195, layout/activity_record.xml:102~123 | 타일·버튼·라디오를 `width=0dp, weight=1`로 균등 분할 | 화면 폭과 관계없이 1:1:1 비율 유지 | 6 |
| RelativeLayout align | layout/item_standing.xml:14~15, :24~25, :33~34, :44~45, :52~53 | 순위는 왼쪽 세로 중앙, 점수는 오른쪽 위, 상승폭은 점수 아래 오른쪽 정렬, 이름은 순위와 점수 사이 | 항목 내 요소들이 서로를 기준으로 배치되는 구조 | 6 |
| GridLayout columnSpan | layout/activity_reward.xml:19, :23, :30, :38 / ui/RewardActivity.kt:35~41 | 2열 그리드. 헤더·요약은 `columnSpan=2`, 배지 칸은 코드에서 `spec(UNDEFINED, 1f)`로 균등 폭 추가 | 배지 카드 격자 + 전체 폭 제목 구성 | 6 |
| 동적 리스트(LinearLayout addView) | ui/LeagueActivity.kt:41, :47, ui/RewardActivity.kt:41 | `removeAllViews` 후 순위마다 항목 뷰를 inflate해 `addView` | RecyclerView 금지 규칙. 10명 고정이라 재활용 없이도 충분 | 5·6 |
| setOnClickListener | ui/MainActivity.kt:41~48, ui/IntroActivity.kt:17 | 버튼 클릭 시 화면 이동 | 기본 이벤트 처리 | 7 |
| startActivity / finish() | ui/MainActivity.kt:43, :48, ui/IntroActivity.kt:23~24 | Main에서 각 화면을 `startActivity`, Intro는 Main을 띄운 뒤 `finish()` | Intro를 백스택에서 빼서 Main에서 뒤로 가기를 누르면 바로 종료 | 11 |
| styles / colors / dimens(dp·sp) | res/values/styles.xml, colors.xml, dimens.xml | 카드·글자 스타일, 색, 간격(dp)·글자 크기(sp)를 리소스로 | 하드코딩 금지, 다크 모드·글꼴 크기 변경 대응 준비 | 9 |
| shape drawable | res/drawable/bg_card.xml, bg_card_me.xml | 둥근 모서리 카드, '나' 강조 카드(테두리 강조) | 이미지 없이 XML로 카드 배경 표현 | 9 |

## 3단계 — 핵심 흐름 (결과 반영·Extra·코루틴)

| 무엇(개념) | 어디(파일:줄) | 어떻게(구현 방식) | 왜(이 기능에 쓴 이유) | 주차 |
|---|---|---|---|---|
| ActivityResultLauncher (StartActivityForResult) | ui/MainActivity.kt:31~33, :69~71, :74~83 | `registerForActivityResult(StartActivityForResult())`를 프로퍼티로 등록, `launch(intent)`로 Record 실행, 콜백에서 `RESULT_OK`와 결과 Intent 처리 | Record가 저장했는지·어떤 날을 저장했는지 Main이 돌려받아 Toast와 배지 지급에 사용 | 11 |
| setResult / finish() | ui/RecordActivity.kt:145~149 | 저장 성공 시 `setResult(RESULT_OK, Intent().putExtra(...))` 후 `finish()` | 결과를 돌려주고 화면을 닫아 Main으로 복귀. 뒤로 가기로 나가면 `RESULT_CANCELED`라 아무것도 하지 않음 | 11 |
| putExtra / getXxxExtra | ui/MainActivity.kt:45, :70, :77, :79 / ui/RecordActivity.kt:36, :147 / ui/LeagueActivity.kt:31~33 | Main→Record `Long`(날짜), Record→Main `Long`·`Boolean`(저장일·수정 여부), Main→League `String`(리그 이름) | 화면 간 필요한 최소 값만 전달. 키는 각 화면 `companion object`의 `const val`로 정의(ui/RecordActivity.kt:160~162, ui/LeagueActivity.kt:108) | 11 |
| null 안전성 `?:` (Extra 기본값) | ui/LeagueActivity.kt:31~33, ui/MainActivity.kt:76 | 리그 Extra가 없거나 잘못되면 `?: me.tier`, 결과 Intent가 없으면 `?: return` | 외부에서 잘못된 Intent로 열려도 크래시 없이 기본값으로 동작 | 3·4 |
| 코루틴 (lifecycleScope + Dispatchers.Default) | ui/MainActivity.kt:93~104, ui/LeagueActivity.kt:44~50 | `lifecycleScope.launch { withContext(Dispatchers.Default) { 순위 계산 } ; UI 갱신 }` | 순위 계산을 메인 스레드 밖에서 실행해 ANR 방지. 화면이 종료되면 lifecycleScope가 작업을 자동 취소 | 11 |
| Job 취소 | ui/MainActivity.kt:28, :92~93 | 새 계산을 시작하기 전에 이전 `rankingJob`을 `cancel()` | `onResume`이 여러 번 불려도 이전 계산 결과가 나중에 덮어쓰지 않게 함 | 11 |
| synchronized (공유 데이터 보호) | data/LeagueRepository.kt:43, :45~49 | 순위 계산(Default 스레드)과 기록 저장(메인 스레드)을 같은 lock으로 감쌈 | 계산 도중 리스트가 바뀌어 `ConcurrentModificationException`이 나는 것을 방지 | 11 |
| visibility INVISIBLE | ui/MainActivity.kt:90, layout/activity_main.xml:53 | 계산 중에는 순위 묶음을 INVISIBLE, ProgressBar를 VISIBLE로. 끝나면 반대로 | 자리를 유지해서 계산 전후로 카드 높이가 바뀌지 않게 함(GONE이면 카드가 줄었다 늘어남) | 5 |
| 입력 검증 (`toIntOrNull`, `!in`, `error`) | ui/RecordActivity.kt:125~138 | 숫자 변환 실패는 null로 받고, 범위 밖이면 `EditText.error`, 물 미선택은 Toast | 잘못된 입력으로 크래시 나거나 이상한 기록이 저장되지 않게 함 | 3·4, 5 |
| Map | ui/RecordActivity.kt:165~170 | 라디오 버튼 id → 물 잔 수 `Map<Int, Int>` | 선택된 버튼에서 값을 바로 꺼내고, 미선택(-1)이면 null이 되어 검증과 연결됨 | 3·4 |
| Toast | ui/MainActivity.kt:81, :118, ui/RecordActivity.kt:137 | 저장·수정 결과, 새 배지, 물 미선택 안내 | 사용자가 앱을 보고 있을 때 잠깐 보여 주면 되는 피드백 | 10 |
| Log.d (스레드 확인) | ui/MainActivity.kt:95 | 계산 블록 안에서 현재 스레드 이름 출력 → `DefaultDispatcher-worker-N` | 순위 계산이 실제로 메인 스레드 밖에서 도는지 Logcat으로 증명 | 11 |

## 4단계 — 이벤트·다이얼로그

| 무엇(개념) | 어디(파일:줄) | 어떻게(구현 방식) | 왜(이 기능에 쓴 이유) | 주차 |
|---|---|---|---|---|
| onTouchEvent 스와이프 | ui/SwipeFrameLayout.kt:25~54, layout/activity_intro.xml:2, ui/IntroActivity.kt:18 | FrameLayout을 상속한 커스텀 뷰에서 `onTouchEvent`를 override. DOWN에서 시작점 기록, MOVE에서 손가락을 따라 `translationX` 이동, UP에서 기준(120dp)보다 왼쪽으로 밀었으면 화면 밖으로 밀어내고 Main으로 이동, 아니면 원위치 | 시작 화면을 "밀어서 시작"하는 자연스러운 제스처. 시작하기 버튼과 같은 동작이라 둘 중 무엇을 써도 됨 | 7 |
| x vs rawX | ui/SwipeFrameLayout.kt:29, :33, :37~39 | 이동 거리는 `rawX`(화면 기준)로 계산. 비교용으로 `x`(뷰 기준) 이동 거리도 로그에 출력 | 뷰가 손가락을 따라 움직이므로 `x`는 거의 변하지 않음. 실측 로그: `dx(rawX)=-700 dx(x)=0` → rawX가 맞는 값 | 7 |
| performClick (접근성) | ui/SwipeFrameLayout.kt:44, :56 | 거의 움직이지 않은 터치는 `performClick()` 호출 | onTouchEvent를 override하면 클릭 처리가 빠져 접근성 서비스가 인식하지 못함(lint `ClickableViewAccessibility`) | 7 |
| 함수 타입 프로퍼티(콜백) | ui/SwipeFrameLayout.kt:18, ui/IntroActivity.kt:18 | `var onSwipeLeft: (() -> Unit)?`에 람다를 넣고 `?.invoke()` | 뷰는 "왼쪽으로 밀렸다"만 알리고, 무엇을 할지는 Activity가 정함 | 3·4 |
| OnBackPressedCallback (확인 다이얼로그) | ui/RecordActivity.kt:46~50, :112~122 | 입력이 저장된 기록과 다르면 "저장하지 않고 나갈까요?" AlertDialog, 같으면 바로 `finish()` | 실수로 뒤로 가서 입력을 잃는 것을 방지. 툴바 ←도 `onBackPressedDispatcher`로 보내므로 같은 확인을 거침(ui/BaseActivity.kt:37~40) | 7 |
| OnBackPressedCallback (두 번 눌러 종료) | ui/MainActivity.kt:50~60 | 2초 안에 두 번 눌러야 `finish()`, 첫 번째는 Toast 안내 | Main은 마지막 화면이라 한 번 실수로 누르면 앱이 닫힘. 시간 측정은 시계 변경 영향이 없는 `SystemClock.elapsedRealtime()` | 7 |
| data class 동등성 비교 | ui/RecordActivity.kt:19~25, :112~113 | 화면 입력과 저장된 기록을 같은 `FormState` data class로 만들어 `!=` 비교 | `equals`가 자동 생성되어 필드 5개를 한 번에 비교. 저장소 기준이라 회전 후에도 판단이 같음 | 3·4 |
| DatePickerDialog | ui/RecordActivity.kt:62~75, :77~82 | 현재 선택 날짜로 열고, `minDate`=13일 전, `maxDate`=오늘. 고르면 그날 기록이 있으면 불러옴 | 점수에 반영되는 최근 14일만 고를 수 있게 해 의미 없는 기록(미래·오래된 날짜)을 막음 | 10 |
| AlertDialog + setSingleChoiceItems | ui/LeagueActivity.kt:53~63 | 리그 3개를 라디오 목록으로 보여 주고 현재 리그를 체크. 고르면 바로 다시 그리고 닫음 | 보기 중 하나만 고르는 선택이라 단일 선택 목록이 적합. 확인 버튼 없이 한 번 터치로 끝남 | 10 |
| setOnLongClickListener | ui/LeagueActivity.kt:82~85 | 순위 카드를 길게 누르면 상세 다이얼로그, `true`를 반환해 이벤트 소비 | 짧은 터치는 스크롤과 겹치므로 "추가 정보"는 길게 누르기로 분리 | 7 |
| AlertDialog (상세 정보) | ui/LeagueActivity.kt:89~105, util/ScoreCalculator.kt:44~53 | 이번 주·지난주 평균(걸음·수면·물), 기록 일수, 점수 변화. 롤모델이면 안내 문구 추가 | 긍정 이탈자에게 "무엇이 달라졌는지" 배우게 하는 것이 이 앱의 목적 | 10 |
| MaterialAlertDialogBuilder | ui/RecordActivity.kt:116, ui/LeagueActivity.kt:56, :100 | `AlertDialog.Builder` 대신 사용(결과는 같은 `AlertDialog`) | Material 3 테마와 모양을 맞춤. 기본 Builder는 회색 버튼 영역의 구형 모양 | 10 |
| 테마 오버레이(DatePicker 색) | res/values/themes.xml:7, :12~16 | `android:datePickerDialogTheme`에 앱 색을 넣은 오버레이 지정 | 날짜 선택창의 강조색을 앱 색(초록)과 통일 | 9 |
