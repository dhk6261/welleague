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
| companion object | data/LeagueRepository.kt:16, model/Participant.kt:35, model/LeagueTier.kt:11 | 저장소 MutableList, `ME_ID` 상수, `fromAverageSteps` 팩토리 | 화면 여러 곳에서 인스턴스 없이 같은 메모리 데이터에 접근(과제 요건: companion object 안 MutableList) | 3·4 |
| object (싱글턴) | util/ScoreCalculator.kt:7, data/LeagueRanker.kt:7, data/DemoDataGenerator.kt:11, util/DateUtils.kt:5 | 상태 없는 계산 로직을 `object`로 정의 | 상태가 없으므로 인스턴스를 만들 이유가 없고, 단위 테스트에서 바로 호출 가능 | 3·4 |
| when (조건식) | model/LeagueTier.kt:12, util/ScoreCalculator.kt:25 | 평균 걸음 → 리그, 수면 시간 → 0~1 비율 | 구간 분기를 if-else 사슬보다 읽기 쉽게 표현 | 3·4 |
| for / in, 범위 | util/ScoreCalculator.kt:33, data/DemoDataGenerator.kt:44, :72, data/LeagueRepository.kt:43 | 7일 범위 `a..b`, `downTo`, `LeagueTier.entries` 순회 | 주간 합산·데모 날짜 생성·리그별 로그 | 3·4 |
| List / Map | data/DemoDataGenerator.kt:18, :29 / data/LeagueRepository.kt:35 | 리그별 걸음 구간 `Map<LeagueTier, IntRange>`, `filter`/`map`/`sortedWith` | 리그별 설정을 키로 찾고, 컬렉션 연산으로 순위 계산 | 3·4 |
| 기본값·명명된 매개변수 | data/DemoDataGenerator.kt:30, :69 / data/LeagueRepository.kt:27~28, :37 | `seed = DEFAULT_SEED`, `allowSkip = true`, `today = ...` 를 이름 붙여 호출 | 테스트에서는 날짜·시드를 주입하고, 앱에서는 기본값 사용 | 3·4 |
| val / var | 전 파일 | 모델 필드는 `val`, 바뀌는 건 `records`(MutableList)뿐 | 불변을 기본으로 두어 의도치 않은 변경을 막음 | 3·4 |
| 문자열 리소스(string-array) | res/values/strings.xml | 합성 사용자 이름·'나'·리그 이름을 리소스로 | 하드코딩 금지 규칙, 이후 values-en 대응 | 9 |
| Log.d 검증 | data/LeagueRepository.kt:32, :44, :47 | 태그 `WL`로 리그별 순위·롤모델 출력 | 화면 없이 1단계 로직을 Logcat으로 확인 | 1단계 |

> 1단계에서 아직 쓰지 않은 Kotlin 개념(`lateinit`, `by lazy`)은 2단계 Activity(ViewBinding)에서 적용한다.
