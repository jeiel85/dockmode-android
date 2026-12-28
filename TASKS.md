# TASKS.md

# DockMode 작업 목록

## 작업 운영 원칙

- 한 번의 작업 루프에서는 가장 우선순위가 높은 작업 하나만 진행한다.
- 완료된 작업은 체크하고, 실제 검증 명령을 함께 기록한다.
- 검증하지 않은 항목은 완료 처리하지 않는다.
- 구현 중 발견한 후속 작업은 즉시 구현하지 말고 “후속 작업” 섹션에 기록한다.

## Milestone 0: 프로젝트 초기화

- [x] Android Studio / Gradle Kotlin DSL 프로젝트 생성
- [x] `PROJECT_ID.md` 기준 Repository ID `dockmode-android`, namespace/applicationId `io.jeiel85.dockmode` 설정
- [x] Kotlin, Compose, AndroidX 기본 설정
- [x] `ktlint`, `detekt` 설정
- [x] GitHub Actions CI 설정
- [x] README, AGENTS, SPEC, TECH_SPEC, TASKS, DECISIONS, HISTORY, CHANGELOG 반영

완료 기준:

- `./gradlew assembleDebug` 성공 (로컬 환경에 Gradle/Android SDK 부재 → CI에서 검증 예정)
- GitHub Actions에서 Debug APK 산출물 생성 (CI 결과 확인 필요)

## Milestone 1: 수동 대기 화면 MVP

- [x] `MainActivity` 생성
- [x] `StandbyActivity` 생성
- [x] 가로 고정 전체화면 처리 (`sensorLandscape` + `windowFullscreen`)
- [x] 시스템 바 숨김 처리 (`WindowInsetsControllerCompat`)
- [x] `FLAG_KEEP_SCREEN_ON` 적용
- [x] 현재 시간 표시 (`TickerFlow` 1초 갱신)
- [x] 날짜/요일 표시 (로케일별 포맷)
- [x] 충전 상태 감지 (`ACTION_BATTERY_CHANGED` sticky broadcast)
- [x] 다크 테마 적용 (`DockModeTheme`)

완료 기준:

- 앱 실행 후 “대기 화면 시작” 버튼으로 StandbyActivity 진입
- 가로 화면에서 시계가 1분 단위 이상 갱신
- 충전/미충전 상태가 구분되어 표시
- `testDebugUnitTest`, `assembleDebug` 성공 (CI 검증 필요)

## Milestone 2: 캘린더 연동

- [x] `READ_CALENDAR` Manifest 선언
- [x] 권한 설명 UX 작성 (HomeScreen 카드 + 영구 거부 시 시스템 설정 안내)
- [x] 런타임 권한 요청 구현 (`rememberLauncherForActivityResult`)
- [x] `CalendarRepository` 구현 (ContentResolver + IO dispatcher)
- [x] 오늘 일정 조회 구현 (자정 기준 범위 쿼리)
- [x] 다음 일정 계산 구현 (`CalendarFilters.nextEvent`)
- [x] 권한 없음/일정 없음/오류 상태 UI 구현

완료 기준:

- 권한 허용 시 오늘 일정이 표시됨 (실기기 확인 필요)
- 권한 거부 시 앱이 크래시 없이 시계 모드 유지 (UI 분기 처리 확인)
- 일정 없는 날에는 빈 상태 문구 표시
- 캘린더 이벤트 제목과 시간 외 불필요한 데이터 저장 없음 (DB 없음)

## Milestone 3: DreamService 모드

- [x] `StandbyDreamService` 구현 (Lifecycle/ViewModelStore/SavedStateRegistry owner 직접 구현)
- [x] `@xml/standby_dream` 추가 (settingsActivity → MainActivity)
- [x] Manifest 서비스 등록 (BIND_DREAM_SERVICE 권한 포함)
- [x] HomeScreen에 스크린세이버 설정 안내 추가 (`ACTION_DREAM_SETTINGS`)
- [x] DreamService에서 Compose 화면 표시 (`ComposeView` + ViewCompositionStrategy)
- [x] Dream lifecycle에서 리소스 정리 (`ViewModelStore.clear`, lifecycle ON_DESTROY)

완료 기준:

- Android 설정에서 DockMode 스크린세이버 선택 가능 (실기기 검증 필요)
- 충전/유휴 상태에서 DreamService 화면 표시 (실기기 검증 필요)
- Dream 종료 시 타이머/Flow 수집 정리
- 실제 기기 검증 결과 HISTORY에 기록 (후속 작업)

## Milestone 4: 제품 완성도

- [x] 시계 스타일 3종 (Minimal / Digital / CalendarFocus)
- [x] 야간 모드 (현재는 다크 테마 고정, 자동 전환은 후속)
- [x] 번인 방지 위치 이동 (`BurnInOffset` 1분 주기 원형 이동)
- [ ] 태블릿/폴더블 레이아웃 최적화 (후속)
- [x] 설정 저장/복원 (DataStore Preferences)
- [x] 한국어/영어 문자열 리소스 정리
- [x] 개인정보 안내 화면 (SettingsScreen 하단)

완료 기준:

- 설정값이 앱 재시작 후 유지됨 (DataStore 사용)
- 한국어/영어 문자열 누락 없음 (`MissingTranslation` 외 동시 작성)
- 장시간 화면 표시 수동 테스트 기록 (후속)

## Milestone 5: 배포 준비

- [x] Release AAB 생성 (CI 검증)
- [x] Debug APK 생성 (CI 검증)
- [x] mapping.txt 산출물 보존 (CI 워크플로 업로드 단계 존재)
- [x] GitHub Release 노트 작성 (v0.1.0)
- [x] Play Store 릴리즈 노트 초안 작성 (`play_store/release_notes/v0.1.0.txt`)
- [x] 개인정보 처리 안내 검토 + 공개 URL 노출 (`https://jeiel85.github.io/dockmode-android/privacy/`)
- [x] 앱명/패키지명/버전 일치 확인 (`versionName=0.1.0`)
- [x] Play Console 등록용 자료 일괄 작성 (`play_store/listing/` + `play_store/onboarding-checklist.md`)
- [x] 키스토어/Play App Signing 가이드 + 환경변수 기반 자동 서명 인프라 (`docs/keystore-guide.md`)
- [x] DockMode 상표·중복명 사전 리서치 (`docs/branding-research.md`)
- [x] GitHub IO 랜딩 페이지 제품 소개형 개편 (`docs/index.md`, `docs/assets/`)
- [x] README 앱 정체성/스토어 준비 자료 중심 정리
- [ ] (사용자) USPTO TSDR / KIPRIS / EUIPO / J-PlatPat 직접 조회로 상표 충돌 최종 확인
- [ ] (사용자) Play Developer 계정 등록 ($25) + Play Console에서 DockMode 앱 생성 + Play App Signing 옵트인
- [ ] (사용자) 업로드 키스토어 생성 + GitHub Actions Secrets 4종 등록
- [ ] (사용자) 첫 서명 AAB를 내부 테스트 트랙에 업로드 + 본인 기기로 검증
- [x] 정식 앱 아이콘 (512×512) 디자인 (`play_store/graphics/app-icon-512.png`)
- [x] Play Store 피처 그래픽 (1024×500) 디자인 (`play_store/graphics/feature-graphic-1024x500.png`)

완료 기준:

- `CHANGELOG.md`, `HISTORY.md`, `RELEASE.md`가 실제 산출물과 일치
- GitHub Actions 성공
- Release 산출물 크기 0이 아님

## Milestone 6: UI 디자인 리뉴얼

- [x] 외부 시안(`D:/Project/dockmode-renew`) 분석 및 정책 충돌 항목 식별
- [x] 새 컬러 팔레트/Typography를 `io.jeiel85.dockmode` 패키지로 이식
- [x] HomeScreen 카드/CTA/아이콘 디자인 갱신
- [x] SettingsScreen 카드형 시계 스타일 셀렉터 + 토글 설명 적용
- [x] StandbyScreen 디지털 패널/캘린더 리스트/야간 호박색 모드 적용
- [x] Material Icons Extended + Navigation Compose 의존성 추가
- [x] 한국어/영어 문자열 보강 (토글 설명·닫기 버튼·일정 표시 꺼짐)
- [x] 실기기(Galaxy S24)에서 새 디자인 3종 시계 스타일 전환·표시 확인
- [x] 디자인 리뉴얼 결과 스크린샷을 README/Play Store 리소스에 반영 (`docs/screenshots/`, `play_store/screenshots/`)
- [ ] 캘린더 권한 허용 상태의 standby 캡처 추가 (실제 일정 표시 케이스)
- [ ] 장시간 표시 시 번인 위험 실측

완료 기준:

- 로컬: ktlint, detekt, testDebugUnitTest, assembleDebug, lintDebug 모두 성공 (확인됨)
- CI: GitHub Actions 동일 단계 통과 (푸시 후 확인)
- 실기기: 미니멀/디지털/캘린더 포커스 3종 화면이 새 레이아웃대로 표시되고 닫기 버튼이 동작 (후속)

## Milestone 7: 대기모드 디자인 프리셋 추가 개발

- [x] 도메인 모델 설계 (`ClockStyle` 8종 확장, `StandbyThemePreset`, `StandbyWidgetType`)
- [x] DataStore 테마 설정 저장소 확장 (`SettingsRepository` 내 `selectedThemeIdKey` 추가)
- [x] Standby UI 상태 및 뷰모델 테마 정보 결합
- [x] 공용 대기모드 위젯(Time, Date, BatteryCircle, CalendarPreview, PhotoPlaceholder) 구현
- [x] 8종의 대기모드 프리셋 레이아웃 구현 및 연동
- [x] 좌우 스와이프 제스처(`detectHorizontalDragGestures`) 기반 실시간 프리셋 전환 기능 추가
- [x] 설정 화면(SettingsScreen) 가로 스크롤 LazyRow 기반 프리셋 및 테마 리디자인
- [x] ktlint/detekt 정적 검사 오류 해결 (다형성 리팩토링 적용)
- [x] 단위 테스트 및 디버그 빌드 검증

완료 기준:

- 로컬 단위 테스트 `./gradlew testDebugUnitTest` 100% 성공
- ktlint/detekt 정적 분석 `./gradlew ktlintCheck detekt` 100% 성공
- 디버그 빌드 APK 생성 `./gradlew assembleDebug` 성공

## Milestone 8: 로컬 갤러리 및 조도 센서 실연동, 태블릿 레이아웃 튜닝

- [x] 로컬 갤러리 미디어 읽기 권한 선언 및 권한 요청 런처 구성
- [x] ContentResolver 기반 로컬 사진 쿼리 및 Photo Frame 10초 주기 Crossfade 슬라이드 쇼 구현
- [x] 조도 센서(`Sensor.TYPE_LIGHT`) Lifecycle-safe flow 감지 모듈 구현
- [x] 조도 센서 자동 야간 모드 활성화 및 침실/어두움/은은함/실내 4단계 감도 설정(5, 10, 20, 50 lx) DataStore 저장 및 UI 설정 패널 구현
- [x] 실시간 조도가 감도 미만으로 떨어질 때 OLED Pure Black 테마 강제 연동 및 저휘도 모드 자동 적용
- [x] 가로 폭 600dp 이상의 태블릿/폴더블 기기용 좌우 대칭 5:5 웅장한 가로 분할 레이아웃 튜닝
- [x] detekt 복잡도(complexity 15 미만) 가이드를 지키기 위한 `SensorSensitivitySelector` 리팩토링 및 140자 개행 포맷 정비

완료 기준:

- 로컬 단위 테스트 `./gradlew testDebugUnitTest` 100% 성공
- ktlint/detekt 정적 분석 `./gradlew ktlintCheck detekt` 100% 성공
- 디버그 빌드 APK 생성 `./gradlew assembleDebug` 성공

## Milestone 9: 플레이스홀더 및 더미 완전 제거와 실 데이터 동적 렌더링

- [x] 포토 프레임 모드의 하드코딩된 임시 "Placeholder" 문구 제거 및 권한 상태별 반응형 UI 적용
- [x] 갤러리 권한 미획득 가이드 및 갤러리 이미지 부재 가이드를 위한 다국어(ko/en) 리소스 추가
- [x] 모델 및 컴포저블 상수/이름 정규화 (`StandbyWidgetType.PHOTO_FRAME`, `PhotoFramePreset`, `PhotoFrameEmptyWidget`)
- [x] 포토 프레임 하단 텍스트 정보 레이블의 실시간 상태 매핑 및 다국어 렌더링 도입
- [x] `./gradlew ktlintCheck detekt testDebugUnitTest assembleDebug` 100% 통과 검증

완료 기준:

- 갤러리 권한 획득 여부와 실제 이미지 보유 여부에 따른 반응형 빈 상태 UI가 정상 노출됨
- 한국어/영어 문자열 누락 및 하드코딩된 더미 다국어 텍스트 없음
- 모든 정적 분석, 단위 테스트 및 디버그 빌드 통과 완료

## Milestone 10: 완성도 점검 결함 수정 (v1.3.2)

- [x] 스크린세이버(`StandbyDreamService`) 실행 시 크래시 경로 제거 (권한 런처를 `StandbyActivity` 경로에서만 구성)
- [x] 스크린세이버를 화면 탭·닫기 버튼으로 종료 (`wakeUp()`)
- [x] '화면 켜짐 유지' 설정을 `StandbyActivity`에 실제 적용
- [x] 동작하지 않던 '야간 저휘도 모드' 스위치 제거 (ADR-013)
- [x] 배터리 도크 링에 실제 배터리 잔량 표시
- [x] 일정 조회 실패·불러오는 중 상태를 대기 화면에 표시
- [x] 홈 화면 캘린더 권한 카드를 화면이 다시 보일 때마다 갱신
- [x] 한국어 화면에 고정돼 있던 영어 문구를 문자열 리소스(ko/en)로 이동
- [x] 디지털 스타일에 초 표시 전용 배치 추가
- [x] 포토 프레임: 조회 예외 처리, 인덱스 범위 보호, 권한 거부 뒤 탭 무반응 수정
- [x] 조도 센서를 자동 야간 모드가 켜져 있을 때만 등록
- [x] PRIVACY·권한 정책·데이터 보안 양식·스토어 등록정보 초안을 실제 동작(사진 권한, 조도 센서, 스타일 8종)에 맞춤
- [ ] 실기기 확인: 스크린세이버 시작·탭 종료·좌우 밀기, '화면 켜짐 유지' 끔, 배터리 링, 포토 프레임 권한 흐름, 조도 센서 자동 야간 모드, 디지털 초 표시 배치

완료 기준:

- CI(`ktlintCheck detekt`, `testDebugUnitTest`, `assembleDebug`, `assembleRelease bundleRelease`) 통과
- 실기기 확인 결과를 HISTORY에 기록 (후속)

## Milestone 11: 대기 화면 재설계 (v2.0.0)

- [x] 위젯·사진·시계 세 화면과 좌우·위아래 밀기
- [x] 시계 6종, 위젯 8종, 강조색 8가지
- [x] 길게 눌러 여는 꾸미기 창, 눌러 여는 버튼 막대
- [x] 조도 센서 야간 화면(붉은 색조, 낮은 밝기)
- [x] 사진 선택 도구로 전환하고 사진 권한 제거
- [x] 세로 방향 배치, 가로 고정과 옵트아웃 제거
- [x] 1.x 설정 이전
- [x] 화면 이미지 테스트(`ScreensTest`)
- [x] 태블릿(TB320FC, 2026-12-28) 확인: 대기 화면 시작, 화면·시계 밀기, 버튼 막대, 꾸미기 창, 뒤로 가기, 조도 센서 야간 전환과 복귀
- [x] 태블릿에서 이어서 확인: 사진 선택과 재시작 뒤 유지, 가로·세로 회전, 야간 창 밝기 2% 적용
- [ ] 실기기 확인: 스크린세이버 시작·종료(adb로 켤 수 없음), 어두운 방에서 야간 밝기가 알맞은지, 밤새 켜 두기
- [x] 태블릿 확인 뒤 고친 것 다시 보기: 꾸미기 중 야간 색조 해제, 세로 볼드 가운데 배치, 홈 미리보기 동기화
- [x] 저장소의 스토어·README 스크린샷 교체
- [x] Play Console 등록정보 교체 (2026-12-28 검토 제출)

## 후속 작업 후보

- [ ] 재생 중인 음악 위젯 검토: 알림 접근 권한 필요

- [ ] 날씨 API 연동 검토: 네트워크 권한과 외부 API 승인 필요
- [x] 사진 프레임 모드 검토: 미디어 권한 정책 검토 필요 (Milestone 8 완수)
- [ ] 홈 화면 위젯 검토
- [ ] Wear OS 또는 태블릿 전용 모드 검토
- [x] 야간 모드 자동 적용(시간/조도 센서) 정책 결정 및 구현 (Milestone 8 완수)
- [x] 태블릿/폴더블 가로 분할 레이아웃 튜닝 (Milestone 8 완수)
- [ ] StandbyScreen instrumented test 추가 (Compose UI Test)
- [ ] 실기기 DreamService 검증 결과 HISTORY 기록
- [x] 앱 아이콘 디자인 정식 작업 (`play_store/graphics/app-icon-512.png`, 런처 벡터 동기화)
- [ ] Play Store 출시 전 앱명 `DockMode` 상표/중복 검토
- [x] (v2.0.0) 포토 프레임 사진 접근 방식 결정: 사진 권한 유지(Play Console의 사진·동영상 권한 선언 요구 확인) 또는 Photo Picker로 전환
- [x] (v2.0.0) 화면을 어둡게 하는 야간 저휘도 기능을 다시 넣을지 결정 (ADR-013)
- [x] (v2.0.0) 대기 화면에 '다음 일정'을 표시할지 결정 (`StandbyUiState.nextEvent`는 계산만 하고 화면에 쓰지 않음)
- [x] (v2.0.0) 시계 12/24시간 표기를 시스템 설정에 맞출지 결정 (현재 항상 24시간제)
- [x] (v2.0.0) 포토 프레임이 읽는 사진 수 상한 검토 (현재 기기의 모든 사진 URI를 메모리에 올림)
- [x] Play Console 스토어 등록정보를 `play_store/listing/`의 새 문구로 교체
- [x] (v2.0.0) 쓰이지 않는 코드·문자열 정리 (`settings_clock_style_minimal`/`_digital`/`_calendar`, `standby_next_event_label`, `action_cancel`, `action_grant`, `BatteryStateRepository.currentChargingState()`)
- [x] `window.statusBarColor`/`navigationBarColor` deprecation 대응 (WindowInsetsController 기반 대체)
- [ ] 새 디자인 라이트 모드 경로 검증 (현재 dark 기본값)
- [x] 리뉴얼 디자인 스크린샷을 README/Play Store 리소스에 반영
- [ ] Play Console 거부 시 스크린샷 정확히 2:1 비율로 패딩하여 재업로드
- [x] (v2.0.0) 대기 화면 프리셋을 세로 방향·임의 창 크기에 맞게 고친 뒤 `StandbyActivity`의 `PROPERTY_COMPAT_ALLOW_RESTRICTED_RESIZABILITY` 옵트아웃 제거 (targetSdk 37 전까지, ADR-012)
- [ ] Android 16 실기기에서 targetSdk 36 동작 확인: 홈·설정 화면 시스템 바 여백, 대기 화면 컷아웃 겹침, 뒤로 가기 제스처(설정→홈, 대기 화면→홈), 스크린세이버 뒤로 가기 종료, 태블릿·폴더블에서 대기 화면 가로 고정 유지
