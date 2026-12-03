# WellLeague MVP — 모바일프로그래밍 기말과제

## 앱 개요
생활습관(걸음·수면·수분)을 기록하면 평소 걸음 수 구간으로 나뉜 동질집단 리그에서
점수 순위를 매기고, 지난주 대비 상승폭 1위를 '긍정 이탈자(롤모델)'로 선정해 배지를 준다.
- 앱 사용자 = 데모 사용자 '나' 1명. 나머지는 같은 리그의 합성 비교 대상(서버·다중 사용자 아님). 코드와 README에 명확히 표기.

## 기술 제약 (반드시 준수)
- 패키지명: com.example.welleague (하위 패키지 model / data / ui / receiver / util)
- Kotlin + XML Views + ViewBinding. Compose 사용 금지.
- 사용 금지: RecyclerView, Fragment, Room, Retrofit, Hilt, Navigation Component, Health Connect, SharedPreferences.
- 리스트는 LinearLayout에 코드로 뷰를 동적 추가해서 구현.
- 데이터는 companion object 안의 MutableList(메모리 저장). 리그 3개 × 10명(합성 사용자 + '나').
- minSdk 24, targetSdk/compileSdk 37(템플릿 기본값 유지). 상위 API는 Build.VERSION.SDK_INT 분기 또는 @RequiresApi로 처리.
- 코루틴은 lifecycleScope + Dispatchers.Default만 사용.
- Gradle/AGP/Kotlin은 안정(stable) 버전만 사용. 베타·알파 버전 금지.

## 제출·실행 요건 (교수님 PC에서 Run만 눌러 실행됨)
- 외부 서버, 네트워크, API 키, 외부 앱 연동 금지. 모든 리소스는 앱에 포함.
- 첫 실행 시 데모 사용자 '나' + 2주치 기록 자동 생성 → 입력 없이도 전 기능 확인 가능.
- 퍼미션 거부 시에도 크래시 없이 동작(Toast로 안내만).
- 앱 내 데모 버튼으로 GOAL_ACHIEVED 브로드캐스트 즉시 발생 가능.
- local.properties, build/, .gradle/, .idea/는 커밋·제출 제외. Gradle Wrapper는 포함.
- 최종 검증: 임시 폴더에 git clone 후 ./gradlew assembleDebug 통과 확인.

## 화면
Intro(FrameLayout) / Main(ConstraintLayout + LinearLayout weight) /
Record(EditText, RadioGroup, CheckBox, DatePickerDialog) /
League(RelativeLayout 항목, layout-land 별도) / Reward(GridLayout, columnSpan)

## 반드시 포함할 수업 개념
- Kotlin(3·4주차): val/var, lateinit, by lazy, when, for/in, List/Map, null 안전성(?, ?:),
  data class, open class 상속/override, object, companion object, 기본값·명명된 매개변수
- 뷰(5주차): ViewBinding, visibility(VISIBLE/INVISIBLE/GONE), inputType
- 레이아웃(6주차): Linear(weight, gravity/layout_gravity), Relative(align), Frame, Grid(columnSpan), Constraint
- 이벤트(7주차): onTouchEvent 스와이프(x/rawX), OnBackPressedCallback, setOnClickListener/LongClickListener
- 리소스(9주차): strings/colors/styles.xml, values-en, values-night(다크 모드), layout-land,
  color selector, shape drawable(카드·배지 배경), dp/sp
- 다이얼로그(10주차): Toast, AlertDialog, setSingleChoiceItems, DatePickerDialog
- 퍼미션(10주차): POST_NOTIFICATIONS를 ActivityResultLauncher(RequestPermission)로 요청(33+), VIBRATE
- 알림(10주차): NotificationChannel 2개(리그 소식 / 목표 달성), NotificationCompat.Builder, PendingIntent
- 진동(10주차): VibratorManager(31+) / Vibrator 분기, VibrationEffect
- 인텐트·생명주기(11주차): putExtra/getXxxExtra, ActivityResultLauncher(StartActivityForResult), finish(),
  onSaveInstanceState로 회전 시 입력값 유지, 순위 계산은 코루틴으로 처리(ANR 방지)
- 브로드캐스트(12주차):
    - 정적 등록: BOOT_COMPLETED (매니페스트)
    - 동적 등록: ACTION_POWER_CONNECTED (onStart 등록 / onStop 해제)
    - 커스텀: GOAL_ACHIEVED를 sendBroadcast → 배지 지급 알림

## 개발 단계
1. 데이터: model, LeagueRepository, 점수·순위·긍정 이탈자 로직 → Log.d("WL", ...)로 검증
2. 화면 뼈대: Activity 5개 + 레이아웃 + 매니페스트 + 화면 이동
3. 핵심 흐름: Record 결과 반영(ActivityResultLauncher), Extra 전달, 코루틴 순위 계산
4. 이벤트·다이얼로그
5. 퍼미션·알림·진동·브로드캐스트
6. 리소스 정리: strings, styles, values-en, values-night, layout-land, selector, shape, onSaveInstanceState
7. 문서 정리: README, 시연 가이드, 보고서용 문서 최종 점검

## 작업 규칙
- 단계별로 진행하고, 각 단계 끝에 ./gradlew assembleDebug 통과 확인 후 git 커밋.
- 하드코딩 문자열 금지(strings.xml 사용). 색상·크기도 리소스로.
- 코드 주석은 최소화.
- 각 단계 완료 시 아래 문서를 갱신.

## 문서 (보고서·발표·질의 대비)
- docs/concept-map.md — 보고서 본문용
  | 무엇(개념) | 어디(파일:줄) | 어떻게(구현 방식) | 왜(이 기능에 쓴 이유) | 주차 |
- docs/decisions.md — 모든 설계 결정 기록
  | 결정 | 선택 | 대안 | 고른 이유 | 주차 |
    - 점수 공식(가중치), 리그 구간 경계값, 긍정 이탈자 선정 및 동점 처리 규칙은 수식과 근거를 명시.
    - 비슷한 개념을 쓸 때는 비교 근거를 남길 것: gravity/layout_gravity, x/rawX,
      onKeyDown/onKeyUp/onKeyLongPress, Toast/Notification, 정적/동적 리시버, invisible/gone,
      RadioGroup/CheckBox, startActivity/ActivityResultLauncher(Contract 역할 포함).
- docs/qa-prep.md — 예상 질문과 2~3문장 답변. 질문 유형은 "왜 이걸 선택했나" 중심.
- docs/demo-guide.md — 교수님용 시연 가이드. Run부터 기능별 확인까지 순서대로,
  각 단계에 [스크린샷: 파일명] 자리 표시. 에뮬레이터 Extended Controls → Battery 조작법 포함.
- README.md — 실행 방법, 테스트한 Android Studio·에뮬레이터 버전, 데모 데이터 설명.