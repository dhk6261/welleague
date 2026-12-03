# 시연 가이드 (교수님용)

> Android Studio에서 Run부터 기능별 확인까지 순서대로 따라가는 가이드. 스크린샷은 `docs/screenshots/`에 있다.
> 아무것도 입력하지 않아도 첫 실행에 데모 데이터('나' + 합성 29명, 14일치)가 자동 생성된다. 데이터는 메모리에만 있어 앱을 완전히 종료하면 처음 상태로 돌아간다.

## 빠른 확인표

| 수업 개념 | 확인할 곳 |
|---|---|
| 데이터·점수·순위·긍정 이탈자 | 1절(Logcat), 2절 리그 순위 |
| ViewBinding, visibility, inputType, 5가지 레이아웃 | 2절 |
| ActivityResultLauncher, putExtra/getXxxExtra, finish, 코루틴 | 3절 |
| onTouchEvent(x/rawX), OnBackPressedCallback, Click/LongClick | 4-1, 4-2, 4-5절 |
| Toast, AlertDialog, setSingleChoiceItems, DatePickerDialog | 3절, 4-2 ~ 4-5절 |
| POST_NOTIFICATIONS(허용/거부), 알림 채널·PendingIntent, 진동 | 0절 4번, 5-1, 5-2절 |
| 브로드캐스트: 커스텀 GOAL_ACHIEVED / 동적 POWER_CONNECTED / 정적 BOOT_COMPLETED | 5-1 / 5-3 / 5-4절 |
| values-en, values-night, layout-land, selector, shape, onSaveInstanceState | 6절 |

## 0. 실행

1. Android Studio에서 프로젝트 폴더를 연다. Gradle Sync가 끝날 때까지 기다린다.
2. 에뮬레이터를 선택하고 **Run ▶**을 누른다. 테스트 환경은 Medium Phone, API 36이다. 앱별 언어 설정과 알림 권한 확인을 위해 **Android 13(API 33) 이상** 에뮬레이터를 권장한다.
   [스크린샷: 00_run.png]
3. **언어 확인**: 에뮬레이터 시스템 언어가 영어면 앱도 영어로 표시된다(values-en). 이 가이드의 한국어 화면으로 보려면 **Settings → Apps → (See all apps) → WellLeague → Language → 한국어** 또는 **Settings → System → Languages → App languages → WellLeague**(Android 13+ 앱별 언어)로 바꾼다. 시스템 언어는 바꾸지 않아도 된다. 영어 화면 확인은 6-1절.
4. Intro에서 시작하면 Main에서 **알림 권한 요청**이 뜬다. 처음 시연은 **Allow(허용)**를 권장한다(거부 시 동작은 5-2절에서 확인).
   [스크린샷: 21_permission_dialog.png]

## 1. 데모 데이터 확인 (Logcat)

1. 하단 **Logcat** 탭을 열고 필터에 `tag:WL`을 입력한다.
2. 앱이 시작되면 다음이 출력된다.
   - `demo data created: 30 participants, me=STEPUP`
   - 리그 3개(WARMUP / STEPUP / HIGHSTEP)별 10명의 순위, 이번 주·지난주 점수, 상승폭
   - 리그마다 `*ROLE MODEL*` 표시 1명(상승폭 1위)
3. 확인할 점: 스텝업 리그에서 '나'는 4위, 롤모델은 6위 채원(+23.0)이다. **순위 1위와 롤모델이 다를 수 있다**는 설계 의도를 보여 준다.
   [스크린샷: 01_logcat_standings.png]
   (스크린샷 아래쪽의 `BOOT_COMPLETED received`, `swipe end: dx(rawX)=… dx(x)=0`, `ranking on DefaultDispatcher-worker-N`은 각각 5-4절·4-1절·3절에서 다루는 로그다.)

> 날짜는 실행일 기준 최근 14일로 생성되므로 언제 실행해도 같은 순위가 나온다(고정 시드).

## 2. 화면 이동

1. **Intro**: 초록 배경 시작 화면. 하단에 "데모 사용자 '나' 1명 · 다른 참가자는 비교용 합성 데이터" 안내가 있다. **시작하기**를 누른다(밀어서 시작하는 방법은 4절).
   [스크린샷: 02_intro.png]
2. **Main**: 내 리그(스텝업 리그), 순위(4위 / 10명), 이번 주 점수, 오늘의 걸음·수면·물 타일이 보인다.
   [스크린샷: 03_main.png]
3. **리그 순위** 버튼: 10명의 순위 카드가 보인다. '나'는 초록 테두리 카드, 6위 채원에게 "⭐ 롤모델" 표시가 있다. 툴바의 ← 버튼으로 Main에 돌아온다.
   [스크린샷: 04_league.png]
4. **보상** 버튼: 2열 배지 격자(첫 기록·목표 달성·상위권·롤모델). 아직 모두 미획득이라 흐리게 보인다.
   [스크린샷: 05_reward.png]
5. **기록하기** 버튼: 걸음(숫자 키패드), 수면(소수점 키패드), 물(라디오 4개), "메모 남기기" 체크박스가 있다. 체크하면 메모 입력칸이 나타나고, 해제하면 자리까지 사라진다(GONE).
   [스크린샷: 06_record.png]
6. Main에서 뒤로 가기를 눌러도 Intro로 돌아가지 않는다(Intro는 `finish()`됨). 실수로 닫히지 않도록 2초 안에 두 번 눌러야 종료된다(4-2절).

## 3. 기록 저장과 순위 반영

1. Main에서 **기록하기**를 누른다. 오늘 날짜와 함께 기존 오늘 기록(6,383보 · 6.4시간 · 4잔)이 미리 채워져 있다.
   [스크린샷: 07_record_prefilled.png]
2. 걸음 수 칸을 지우고 **저장**을 누르면 "걸음 수를 입력하세요" 오류가 표시되고 저장되지 않는다.
   [스크린샷: 08_record_validation.png]
3. 걸음 `10000`, 수면 `8`, 물 **8잔 이상**을 입력·선택하고 **저장**한다.
   [스크린샷: 09_record_filled.png]
4. 저장 직후 **진동(톡-톡)**과 함께 "🎯 걸음 목표 달성!" 알림이 화면 위에 뜬다(스텝업 리그 목표 10,000보 달성 → GOAL_ACHIEVED, 5절 참고). Main으로 돌아오면 Toast가 차례로 뜬다: "… 기록을 수정했어요" → "새 배지 획득: 첫 기록" → "새 배지 획득: 상위권".
   - 순위가 **4위 → 2위**, 점수가 76.7 → **81.6점(+6.6)**으로 바뀌고, 오늘의 기록 타일도 10,000보 · 8.0시간 · 8잔으로 바뀐다.
   - 순위가 계산되는 동안 카드 안에 진행 표시가 잠깐 보인다(카드 높이는 그대로).
   [스크린샷: 10_main_saved_toast.png] [스크린샷: 11_main_badge_toast.png]
5. **보상**: "첫 기록", "목표 달성", "상위권" 배지가 선명하게 바뀌고 "3 / 4개 획득"이 표시된다.
   [스크린샷: 12_reward_earned.png]
6. **리그 순위**: '나'가 2위로 올라가 있다.
   [스크린샷: 13_league_after_record.png]
7. Logcat(`tag:WL`)에 `ranking on DefaultDispatcher-worker-N`이 찍힌다. 순위 계산이 메인 스레드가 아닌 백그라운드 스레드에서 실행됨을 보여 준다.
   [스크린샷: 01_logcat_standings.png] (맨 아래 줄)

> 기록 화면에서 저장하지 않고 뒤로 가기를 누르면(RESULT_CANCELED) Toast도 배지도 없다.
> 데이터는 메모리에만 있으므로 앱 프로세스를 종료했다가(Android Studio의 **Stop ■** 후 다시 **Run ▶**) 실행하면 처음 상태(4위)로 돌아간다. 뒤로 가기로 화면만 닫으면 프로세스가 남아 있어 데이터도 유지된다.

## 4. 이벤트와 다이얼로그

### 4-1. 스와이프로 시작 (onTouchEvent, x/rawX)
1. Main에서 뒤로 가기를 2초 안에 두 번 눌러 앱을 닫고, 앱 아이콘으로 다시 실행해 Intro 화면을 띄운다.
2. 화면 가운데를 **왼쪽으로 조금만** 민다. 화면이 손가락을 따라오다가 손을 떼면 제자리로 돌아온다.
3. 이번에는 **왼쪽으로 길게**(화면 폭의 1/3 이상) 민다. 화면이 밀려 나가며 Main으로 이동한다.
   [스크린샷: 39_intro_swiping.png] (밀고 있는 도중. Intro 화면 전체가 손가락을 따라 왼쪽으로 움직인다)
4. Logcat(`tag:WL`)에서 `swipe end: dx(rawX)=-700 dx(x)=0` 같은 줄을 확인한다. 화면이 손가락을 따라 움직이기 때문에 뷰 기준인 `x`로는 이동 거리가 거의 0이고, 화면 기준인 `rawX`가 실제 이동 거리다.
   [스크린샷: 01_logcat_standings.png] (아래에서 둘째 줄 `dx(rawX)=-817 dx(x)=0`)

> 에뮬레이터에서는 마우스로 누른 채 끌면 된다.

### 4-2. 뒤로 가기 (OnBackPressedCallback)
1. Main에서 뒤로 가기를 한 번 누르면 "뒤로 버튼을 한 번 더 누르면 종료돼요" Toast가 뜨고 앱은 그대로다.
   [스크린샷: 14_main_back_toast.png]
2. 2초 안에 한 번 더 누르면 앱이 종료된다. 다시 실행한다.
3. **기록하기**에서 아무것도 바꾸지 않고 뒤로 가기 → 확인 없이 바로 Main으로 돌아간다.
4. 다시 **기록하기**에서 물 섭취량을 바꾼 뒤 뒤로 가기(또는 툴바 ←) → "저장하지 않고 나갈까요?" 다이얼로그. **계속 작성**은 머무르고, **나가기**는 저장하지 않고 닫는다.
   [스크린샷: 17_record_leave_dialog.png]

### 4-3. 날짜 선택 (DatePickerDialog)
1. 기록하기에서 **날짜 선택**을 누른다. 오늘 이후 날짜는 흐리게 막혀 있고, 이전 달로 넘기면 13일 전까지만 고를 수 있다.
   [스크린샷: 15_record_datepicker.png]
2. 이전 날짜(예: 이틀 전)를 고르고 OK를 누르면 날짜가 바뀌고 그날의 기존 기록이 채워진다.
   [스크린샷: 16_record_other_day.png]

### 4-4. 리그 변경 (setSingleChoiceItems)
1. **리그 순위**에서 오른쪽 위 **리그 변경**을 누른다. 현재 리그(스텝업)가 체크된 단일 선택 목록이 뜬다.
   [스크린샷: 18_league_chooser.png]
2. **하이스텝 리그**를 누르면 바로 닫히고 하이스텝 리그 순위가 표시된다(1위 우진이 롤모델).
   [스크린샷: 19_league_highstep.png]

### 4-5. 참가자 상세 (setOnLongClickListener)
1. 스텝업 리그에서 6위 **채원** 카드를 길게 누른다.
2. 이번 주·지난주 평균(걸음·수면·물), 기록 일수, 점수 변화(50.8 → 73.8, +23.0)와 롤모델 안내가 표시된다. 지난주 5일 → 이번 주 7일 기록으로, 꾸준한 기록이 상승폭에 크게 기여했음을 볼 수 있다.
   [스크린샷: 20_league_detail.png]

## 5. 퍼미션·알림·진동·브로드캐스트

> Logcat 필터 `tag:WL`을 켜 두면 각 리시버가 받은 내용이 한 줄씩 찍힌다.

### 5-1. 목표 달성 브로드캐스트 (GOAL_ACHIEVED, 알림 허용 상태)
1. Main 아래쪽 **🎯 데모: 목표 달성 이벤트 보내기**를 누른다(입력 없이 즉시 발생).
2. 진동(톡-톡)과 함께 "🎯 걸음 목표 달성!" heads-up 알림이 뜬다. 처음이면 "'목표 달성' 배지를 받았어요", 이미 받았으면 "오늘도 목표를 해냈어요".
   [스크린샷: 25_goal_headsup.png]
3. 알림창을 내려 알림을 누르면 **보상** 화면이 열리고 "목표 달성" 배지가 획득 상태다. 뒤로 가기를 누르면 앱이 닫히지 않고 Main으로 돌아온다.
   [스크린샷: 26_reward_from_notification.png]
4. Logcat: `GOAL_ACHIEVED received: steps=10000 target=10000 newBadge=false`. 3절에서 이미 "목표 달성" 배지를 받았으므로 `false`다(처음 받을 때는 `true`).
5. 기록하기에서 걸음을 리그 목표(스텝업 10,000) 이상으로 저장해도 같은 브로드캐스트가 자동으로 발생한다.

> 진동은 에뮬레이터에서 느낄 수 없다. 실제 기기에서 확인하거나, 터미널에서 `adb shell dumpsys vibrator_manager`를 실행하면 `com.example.welleague`의 진동 기록(0·120·80·220ms 패턴)을 볼 수 있다.

### 5-2. 알림 권한을 거부했을 때
> **준비**: 0절에서 허용했다면 거부 상태로 되돌려야 한다. 에뮬레이터에서 앱을 삭제(앱 아이콘 길게 누르기 → App info → Uninstall)한 뒤 Android Studio에서 다시 **Run ▶** 한다. 권한을 바꾸면 앱 프로세스가 재시작되어 데이터도 초기 상태로 돌아간다(메모리 저장).

1. 처음 실행 시 권한 창에서 **Don't allow(허용 안 함)**를 누르면 "알림이 꺼져 있어요…" Toast가 뜨고 앱은 그대로 동작한다.
   [스크린샷: 23_permission_denied_toast.png]
2. 이 상태에서 데모 버튼을 누르면 알림 대신 "🎯 걸음 목표 달성! (10,000보 / 목표 10,000보)" Toast가 뜨고, 배지는 그대로 지급된다.
   [스크린샷: 24_goal_toast_fallback.png]
3. Android Studio에서 **Stop ■** 후 다시 **Run ▶** 하면(앱 프로세스 재시작), 시스템 창 대신 앱이 **"알림을 허용해 주세요"** 설명 다이얼로그를 먼저 보여 준다(rationale). 한 번 거부한 이력이 있을 때만 나타난다.
   [스크린샷: 22_permission_rationale.png]
4. **허용하기** → 시스템 권한 창에서 **Allow**를 누른다. 다음 5-4절의 부팅 알림을 보려면 권한이 허용되어 있어야 한다.

### 5-3. 충전 연결 (동적 리시버 ACTION_POWER_CONNECTED)
에뮬레이터 툴바의 **⋯ / ⋮ (Extended Controls)** 버튼 → **Battery**를 연다. (Android Studio 안에 에뮬레이터가 열려 있으면 Running Devices 툴바 오른쪽 끝의 ⋮, 별도 창이면 오른쪽 세로 툴바 맨 아래의 ⋯)
1. **Charger connection**을 **None**으로 바꾼다(충전 해제).
2. Main 화면이 보이는 상태에서 **Charger connection**을 **AC charger**로 바꾼다 → "충전을 시작했어요…" Toast.
   [스크린샷: 27_power_toast.png]
3. **보상** 화면으로 이동한 뒤 1~2를 반복한다 → Toast가 뜨지 않는다. Main이 `onStop`에서 리시버를 해제했기 때문이다.
4. 터미널을 쓴다면 같은 동작: `adb shell dumpsys battery unplug` → `adb shell dumpsys battery set ac 1`, 끝나면 `adb shell dumpsys battery reset`.

### 5-4. 부팅 알림 (정적 리시버 BOOT_COMPLETED)
1. 앱을 한 번 이상 실행한 상태(설치 직후 한 번도 실행하지 않은 앱은 부팅 방송을 받지 못함)에서 에뮬레이터를 재부팅한다: 에뮬레이터 툴바의 **전원(⏻) 버튼을 길게** 눌러 나오는 메뉴에서 **Restart**, 또는 터미널에서 `adb reboot`.
2. 부팅이 끝나고 잠시(최대 1~2분) 기다리면 "WellLeague 리그 소식 — 새로운 하루예요. 이번 주 리그 순위와 롤모델을 확인해 보세요." 알림이 온다. 누르면 Main이 열린다.
   [스크린샷: 28_boot_notification.png]
3. Logcat: `BOOT_COMPLETED received: league news posted=true`. 앱을 열지 않았는데도 시스템이 이 리시버 때문에 앱 프로세스를 시작한 것이다.
   [스크린샷: 01_logcat_standings.png] (아래에서 셋째 줄)

> 앱 언어를 설정 앱에서 한국어로 바꿔 두었다면 재부팅 후에도 유지되어 알림이 한국어로 온다.

> 부팅 직후 에뮬레이터가 느려 "System UI isn't responding" 창이 뜰 수 있다. **Wait**를 누르면 된다(앱과 무관).

## 6. 리소스 (다국어·다크 모드·가로 화면·상태 저장)

### 6-1. 영어 (values-en)
1. 앱 언어를 **English**로 두거나(Settings → Apps → WellLeague → Language), 시스템 언어가 영어인 상태에서 실행한다.
2. 모든 문자열이 영어로 바뀌고 합성 사용자 이름도 영어(James, Chloe…)가 된다. 순위와 점수는 한국어일 때와 같다(고정 시드).
   [스크린샷: 29_main_en.png] [스크린샷: 30_league_en.png]
3. Main의 물 타일은 "4 cups"처럼 수량에 맞게 표시된다(plurals).
4. 확인이 끝나면 앱 언어를 다시 **한국어**로 바꾼다(이후 절의 스크린샷은 한국어 기준).

### 6-2. 다크 모드 (values-night)
1. 알림창을 내려 빠른 설정의 **Dark theme**를 켜거나, Settings → Display → Dark theme를 켠다.
2. 앱이 바로 어두운 색으로 바뀐다. Intro는 짙은 초록, 카드·글자·순위 화살표도 어두운 배경에 맞는 색이 된다.
   [스크린샷: 31_intro_dark.png] [스크린샷: 32_main_dark.png] [스크린샷: 33_league_dark.png]
3. 보상 화면의 획득 배지는 금색 테두리 카드(shape)로 표시된다.
   [스크린샷: 34_reward_dark.png]
4. 확인이 끝나면 Dark theme를 다시 끈다(켜 둔 채 진행해도 동작은 같다).

### 6-3. 가로 화면 (layout-land)
에뮬레이터 오른쪽 툴바의 **회전 버튼(⟲/⟳)**으로 화면을 돌린다(시스템의 자동 회전이 꺼져 있으면 화면 하단 내비게이션 바에 나타나는 회전 아이콘을 누른다).
1. **Intro**: 왼쪽에 로고, 오른쪽에 시작 버튼.
   [스크린샷: 35_intro_land.png]
2. **Main**: 왼쪽에 요약 카드·오늘의 기록(스크롤 가능), 오른쪽에 버튼 세로 배치.
   [스크린샷: 36_main_land.png]
3. **리그 순위**: 왼쪽에 리그 정보·리그 변경 버튼, 오른쪽에 순위 목록.
   [스크린샷: 37_league_land_dark.png]

### 6-4. 회전해도 상태 유지 (onSaveInstanceState)
1. 리그 순위에서 **리그 변경 → 하이스텝 리그**로 바꾼 뒤 화면을 회전한다 → 하이스텝 리그가 그대로 표시된다(내 리그로 돌아가지 않음).
   [스크린샷: 37_league_land_dark.png] (하이스텝 리그로 바꾼 뒤 회전한 화면)
2. 기록하기에서 **날짜 선택**으로 다른 날을 고르고, 물 섭취량을 바꾸고, 메모를 체크해 글자를 입력한 뒤 회전했다가 다시 세로로 돌린다 → 날짜·입력값·라디오·체크박스·메모가 모두 유지된다.
   [스크린샷: 38_record_after_rotation.png]
3. 라디오 버튼과 체크박스는 선택되면 글자가 초록으로 바뀐다(color selector). 순위 카드를 길게 누르는 동안 카드 배경이 살짝 어두워진다(drawable selector).
