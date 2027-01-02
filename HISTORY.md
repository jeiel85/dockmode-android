# HISTORY.md

## 2027-01-02 (v2.0.1: 세로 화면에서 잘리던 일정)

- 작업: 사용자가 폰을 세워 쓰다가 글자 시계 아래 일정이 "오전 10:00  소그룹 |…"으로 잘린 것을 알려 옴. 원인은 날짜와 일정을 한 줄에 놓고 일정을 늘 한 줄로 자른 것. `ScreensTest`는 가로 다이얼에 짧은 제목 하나만 그려 이 모양을 보지 못했음
- 주요 변경 사항:
  - 신규: `standby/faces/NextEvent.kt` (한 줄에 들어가면 한 줄, 아니면 제목 두 줄까지와 시각. 눕힌 세리프처럼 자리가 한 줄뿐이면 제목만 줄임)
  - 갱신: `ClockFaceView.kt`에 `FaceFooter`를 두어 글자·플립 시계가 함께 씀. 세로에서는 일정이 날짜 아래로 내려감. 나머지 네 시계도 같은 일정 표시를 씀
  - 테스트: `NextEventTest`(여섯 시계 × 세 화면), `ScreensTest`에 일정이 있는 화면 24장
  - CI: 첫 실행에서 Robolectric이 `android-all-instrumented`를 시험 도중 받다가 끊겨 화면 시험 122개가 한꺼번에 실패함. 시험 전에 내려받아 해시를 확인하고 캐시하는 단계를 `android-ci.yml`에 더함
- 검증: 로컬에서 `NextEventTest`, `ScreensTest`, ktlint, detekt. 화면 이미지로 세로·가로 배치 확인. 전체 시험과 빌드는 CI. 실기기에서는 확인하지 못함

## 2026-12-28 (Play 스토어 등록정보를 2.0.0에 맞춤)

- 작업: Play Console 기본 등록정보(en-US, ko-KR)의 간단한 설명, 자세한 설명, 휴대전화 스크린샷 8장을 교체하고 검토에 제출. 앱 이름, 아이콘, 피처 그래픽은 그대로 둠
- 주요 변경 사항:
  - 갱신: `ScreensTest`가 영어 스토어 화면(`store-en-1`~`store-en-8`)도 그림
  - 신규: `play_store/screenshots/en/`. 한국어 이미지는 Play가 받는 16:9(1920 x 1080)로 맞춤
- 확인: 입력한 설명 네 개가 `play_store/listing/` 원문과 같음. AI 애셋 선언에 `04.png` 두 장을 추가. 데이터 보안 답변은 이미 '수집 또는 공유하지 않음'이라 고치지 않음
- 남은 것: '사진 및 동영상 권한' 선언에 옛 버전의 `READ_MEDIA_IMAGES`가 남아 있음. 2.0.0은 이 권한을 쓰지 않음

## 2026-12-28 (v2.0.0 준비: 대기 화면 재설계)

- 작업: 대기 화면·홈·설정을 새로 만들고 버전을 v2.0.0으로 올림.
- 주요 변경 사항:
  - 신규: `standby/pages/`, `standby/faces/`, `standby/widgets/`, `standby/draw/`, `standby/EditorPanel.kt`, `ControlBar.kt`, `permission/SystemRequests.kt`, `data/alarm/`, `data/settings/LegacySettings.kt`, `util/`의 시각·달·하늘 계산, `res/font/`, `res/drawable-nodpi/moon.webp`(원본 `art/moon-1024.png`, Codex 이미지 생성)
  - 삭제: 이전 프리셋·테마·위젯, `data/gallery/`, 사진 권한
  - 테스트: `ScreensTest`(화면 이미지), 계산 함수와 설정 이전 단위 테스트. 기능이 없어진 `GalleryPermissionTest`, `CalendarPermissionRefreshTest`는 삭제
  - CI: 테스트를 먼저 돌리고 `dockmode-screens`, `dockmode-debug-apk` 산출물을 올림
  - 결정: ADR-014
- 검증: 로컬 Gradle 미실행(가용 램 부족). PR의 GitHub Actions에서 단위 테스트, ktlint, detekt, debug APK, release APK·AAB 빌드. 화면 이미지로 잘린 글자와 겹침을 찾아 고침
- 태블릿 확인(TB320FC): 대기 화면 시작, 밀기, 버튼 막대, 꾸미기 창, 조도 센서 야간 전환과 창 밝기 2%, 사진 선택과 재시작 뒤 유지, 회전. 스크린세이버는 adb로 켤 수 없어 미확인
- PR 5 리뷰(Codex) 1건 반영: 화면 낭독기가 그림으로 그린 시각을 읽도록 수정하고 `ScreensTest`에 확인 추가
- 출시: 사용자 지시로 v2.0.0 태그(`74de646`)와 GitHub Release(APK, mapping)를 내고, 같은 태그 빌드의 AAB를 Play 비공개 테스트(alpha)와 내부 테스트(internal)에 versionCode 7로 올림. API로 두 트랙 모두 `completed` 확인. 정식 출시는 하지 않음
- 후속 작업: `TASKS.md` Milestone 11

## 2026-12-26 (v1.3.2 릴리즈 준비: 완성도 점검 결함 수정)

- 작업: 완성도 점검에서 나온 결함(스크린세이버 크래시, 적용되지 않는 설정, 가짜 수치, 영어 고정 문구, 실제와 다른 문서)을 고치고 버전을 v1.3.2로 올림. 태그·GitHub Release·Play 업로드는 하지 않음(PR 머지 뒤 별도 진행).
- 주요 변경 사항:
  - 갱신: `standby/StandbyRoute.kt`, `StandbyScreen.kt`, `StandbyDreamService.kt`, `StandbyActivity.kt` (권한 런처를 Activity 경로로 분리, 스크린세이버는 `wakeUp()`으로 종료, '화면 켜짐 유지'를 `View.keepScreenOn`으로 적용, 무조건 걸던 `FLAG_KEEP_SCREEN_ON` 제거)
  - 갱신: `data/settings/SettingsRepository.kt`, `domain/model/DockModeSettings.kt`, `settings/SettingsViewModel.kt`, `settings/SettingsScreen.kt` ('야간 저휘도 모드' 제거, 문자열 리소스 사용, ADR-013)
  - 신규: `domain/model/BatteryStatus.kt`, `util/BatteryGauge.kt` / 갱신: `data/battery/BatteryStateRepository.kt` (배터리 잔량 읽기)
  - 신규: `util/CalendarPanel.kt` / 갱신: `standby/widgets/StandbyWidgets.kt`, `standby/presets/StandbyPresetLayouts.kt` (일정 패널 상태 표시, `DigitalClockPreset` 추가, 포토 프레임 인덱스 보호)
  - 신규: `util/GalleryPermission.kt` / 갱신: `data/gallery/GalleryRepository.kt` (권한 거부 뒤 탭 동작, 조회 예외 처리)
  - 갱신: `home/HomeViewModel.kt`, `home/HomeScreen.kt` (ON_RESUME 권한 재확인, 스크린세이버 설정을 열 수 없을 때 안내)
  - 갱신: `standby/StandbyViewModel.kt` (조도 센서를 자동 야간 모드가 켜졌을 때만 등록), `domain/model/ClockStyle.kt`, `domain/model/StandbyThemePreset.kt`, `standby/theme/StandbyThemeRegistry.kt` (이름을 문자열 리소스로)
  - 갱신: `res/values/strings.xml`, `res/values-en/strings.xml`
  - 신규 테스트: `BatteryLevelMapperTest`, `BatteryGaugeTest`, `CalendarPanelTest`, `CalendarPermissionRefreshTest`, `GalleryPermissionTest`
  - 갱신 문서: `PRIVACY.md`, `docs/privacy.md`, `docs/permission-policy.md`, `play_store/listing/` (긴·짧은 설명, 데이터 보안 양식), `README.md`, `docs/index.md`, `RELEASE.md`, `TASKS.md`, `DECISIONS.md`
  - 갱신: `app/build.gradle.kts` (`versionCode` 5 → 6, `versionName` "1.3.1" → "1.3.2"), `CHANGELOG.md` / 신규: `docs/releases/v1.3.2.md`, `play_store/release_notes/v1.3.2.txt`
- 검증: 로컬 Gradle 미실행(가용 램 약 400~700MB), PR의 GitHub Actions(`ktlintCheck detekt`, `testDebugUnitTest`, `assembleDebug`, `assembleRelease bundleRelease`)로 검증. 첫 실행은 detekt `CyclomaticComplexMethod`(StandbyScreen)와 `MaxLineLength`로 실패해 함수 분리와 줄바꿈으로 고침. 실기기·에뮬레이터 미확인
- 결과: 코드와 문서 수정 완료. 화면 동작은 실기기에서 확인되지 않은 상태
- 후속 작업:
  - 실기기 확인: 스크린세이버 시작·탭 종료·좌우 밀기, '화면 켜짐 유지' 끔, 배터리 도크 링, 포토 프레임 권한 흐름, 조도 센서 자동 야간 모드, 디지털 초 표시 배치 (`TASKS.md` Milestone 10)
  - 포토 프레임 사진 접근 방식 결정(사진 권한 유지 또는 Photo Picker), Play Console 사진·동영상 권한 선언 확인
  - Play Console 스토어 등록정보 문구 교체, 스크린샷 재캡처

## 2026-12-25 (v1.3.1 릴리즈 준비: 아이콘 교체, targetSdk 36)

- 작업: 런처 아이콘을 새 그림으로 교체하고, 대상 SDK를 36으로 올리고, 버전을 v1.3.1로 올림. 태그·GitHub Release·Play 업로드는 하지 않음(PR 머지 뒤 별도 진행).
- 주요 변경 사항:
  - 신규: `res/drawable-nodpi/ic_launcher_art.webp`, `res/values/ic_launcher_art.xml`, `res/drawable/ic_launcher_monochrome.xml`, `art/icon-1024.png`, `art/icon-512.png`
  - 갱신: `res/mipmap-anydpi-v26/ic_launcher.xml`, `ic_launcher_round.xml` (전경·배경·단색 레이어 교체)
  - 삭제: `res/drawable/ic_launcher_foreground.xml`, `res/drawable/ic_launcher_background.xml`
  - 갱신: `docs/assets/dockmode-icon-512.png` (GitHub Pages가 쓰는 아이콘), `docs/index.md`
  - 갱신: `app/build.gradle.kts` (`compileSdk`/`targetSdk` 35 → 36, `versionCode` 4 → 5, `versionName` "1.3.0" → "1.3.1"), `gradle/libs.versions.toml` (AGP 8.7.2 → 8.10.1), `gradle/wrapper/gradle-wrapper.properties` (Gradle 8.10.2 → 8.11.1)
  - 갱신: `AndroidManifest.xml` (`StandbyActivity`에 `PROPERTY_COMPAT_ALLOW_RESTRICTED_RESIZABILITY` 선언)
  - 신규: `docs/releases/v1.3.1.md`, `play_store/release_notes/v1.3.1.txt`
  - 갱신: `CHANGELOG.md` (`Unreleased` → `v1.3.1`), `DECISIONS.md` (ADR-012), `TASKS.md`, `README.md`, `RELEASE.md`
- Android 16(targetSdk 36) 동작 변경 검토 (코드 경로를 읽어 확인, 실기기 미확인):
  - edge-to-edge 옵트아웃 제거: 테마에 `windowOptOutEdgeToEdgeEnforcement` 없음. `MainActivity`는 `enableEdgeToEdge()`와 `Scaffold` 여백을 쓰고, `StandbyActivity`는 시스템 바를 숨김 → 수정 없음
  - 뒤로 가기(predictive back) 기본 적용: `onBackPressed` 재정의·`KEYCODE_BACK` 처리 없음, 화면 이동은 Navigation Compose가 처리 → 수정 없음
  - 대화면에서 방향·크기 제한 무시: `StandbyActivity`의 `sensorLandscape`가 해당 → 임시 옵트아웃 선언(ADR-012)
  - 해당 없음: `scheduleAtFixedRate`, 포그라운드 서비스·JobScheduler, 건강 권한, 블루투스, `MediaStore#getVersion`, 로컬 네트워크(네트워크 권한 없음), 다른 앱에서 받은 Intent 재실행
- 검증: 로컬 Gradle 미실행(가용 램 부족), PR의 GitHub Actions(`ktlintCheck detekt`, `testDebugUnitTest`, `assembleDebug`, `assembleRelease bundleRelease`)로 검증. Android 16 실기기·에뮬레이터 미확인
- 후속 작업:
  - Android 16 실기기 확인 (`TASKS.md` 후속 작업 항목)
  - 대기 화면 프리셋을 세로·임의 창 크기에 맞춘 뒤 옵트아웃 제거
  - Play Console 등록정보의 아이콘·피처 그래픽 교체 (`play_store/graphics`는 이전 그림 그대로)

## 2026-12-03 (캘린더 표시 결함 및 설정 읽기 크래시 수정)

- 작업: 오늘 일정 조회·갱신 결함과 설정 읽기 실패 크래시를 수정함.
- 주요 변경 사항:
  - 갱신: `data/calendar/CalendarRepository.kt` (`Events` → `Instances` 조회, 종일 일정은 UTC 날짜 기준으로 오늘 여부 판정)
  - 갱신: `util/CalendarFilters.kt` (`localDayStart`, `occursOnLocalDay` 추가)
  - 신규: `util/CalendarRefreshPolicy.kt` (자정·시간대 변경·15분 경과 시 재조회 판정)
  - 갱신: `standby/StandbyViewModel.kt` (매 초 오늘/다음 일정 재계산, 필요 시 재조회, 실패 로그 기록)
  - 갱신: `data/settings/SettingsRepository.kt` (DataStore `IOException` 시 기본값으로 대체)
- 검증: 로컬 가용 램 부족(약 160MB)으로 Gradle 미실행, GitHub Actions(`ktlintCheck detekt testDebugUnitTest assembleDebug`)로 검증
- 후속 작업: 시계 위젯이 시스템 12/24시간 설정을 따르지 않음(항상 `HH:mm`) — 제품 결정 필요

## 2026-05-26 (v1.3.0 정식 통합 릴리즈)

- 작업: DockMode 대규모 디자인 리뉴얼, 8종 프리셋, 6종 테마, 로컬 갤러리/조도 센서 자동 야간 모드 및 태블릿 최적화(Milestone 7, 8, 9)를 통합 반영한 v1.3.0 정식 릴리즈 배포를 완료함.
- 주요 변경 사항:
  - 갱신: `app/build.gradle.kts` (`versionCode` 3 -> 4, `versionName` "0.1.2" -> "1.3.0")
  - 갱신: `CHANGELOG.md` (`Unreleased` 내용을 `v1.3.0` 정식 릴리즈로 이관)
  - 신규: `docs/releases/v1.3.0.md` (GitHub Release 자동 생성용 본문 작성)
  - 신규: `play_store/release_notes/v1.3.0.txt` (Play Store 등록용 출시 노트 한국어/영어 작성)
- 검증:
  - 로컬 정적 검사 및 린트: `ktlintCheck`, `detekt`, `testDebugUnitTest` 100% 성공 검증 (CI에서 재검증)
  - 로컬 빌드: `./gradlew assembleDebug` 100% 성공 확인
  - 릴리즈 자동화: git tag `v1.3.0` 생성 및 푸시를 통한 GitHub Actions CI 트리거링
- 결과: 대규모 리뉴얼 및 실데이터 연동 버전의 빌드 배포를 정상적으로 완료함.

## 2026-05-25 (포토 프레임 플레이스홀더/더미 완벽 제거 및 실 데이터 기반 동적 렌더링 개발)

- 작업: 포토 프레임 모드의 하드코딩된 더미 문자열("임시 플레이스홀더") 및 구조 명칭을 완전히 정리하고, 실제 갤러리 권한 및 이미지 유무 상태를 반영하도록 반응형 실 데이터 구조를 구축함.
- 주요 변경 사항:
  - 갱신: `res/values/strings.xml`, `res/values-en/strings.xml` (갤러리 권한 미획득 가이드 및 갤러리 이미지 부재 가이드를 위한 다국어 리소스 추가)
  - 갱신: `domain/model/StandbyWidgetType.kt` (상수명 `PHOTO_PLACEHOLDER` -> `PHOTO_FRAME`으로 정규화)
  - 갱신: `standby/widgets/StandbyWidgets.kt` (`PhotoPlaceholderWidget` -> `PhotoFrameEmptyWidget`으로 리팩터링 및 권한 상태에 따른 반응형 UI 구조 이식)
  - 갱신: `standby/presets/StandbyPresetLayouts.kt` (`PhotoFramePlaceholderPreset` -> `PhotoFramePreset`으로 리팩터링 및 갤러리 권한/슬라이드쇼 상태에 따른 텍스트 레이블 다국어 동적 표시 적용)
  - 갱신: `standby/StandbyScreen.kt` (변경된 프리셋 `PhotoFramePreset` 호출 매핑 수정)
- 검증:
  - 로컬 단위 테스트: `./gradlew testDebugUnitTest` 100% 성공
  - 정적 린트 및 코드 분석: `./gradlew ktlintCheck detekt` 100% 성공
  - 디버그 빌드: `./gradlew assembleDebug` 100% 성공
- 결과: 포토 프레임의 모든 플레이스홀더가 완벽히 제거되었으며, 사용자의 실제 권한 획득과 연동되어 실 데이터 기반의 미려한 UI/UX가 완성됨.

## 2026-05-25 (로컬 갤러리, 조도 센서 야간 모드 및 태블릿 레이아웃 실연동 개발)

- 작업: 2차 마일스톤 후속 작업(로컬 갤러리 사진 실연동, 조도 센서 기반 자동 야간 모드 튜닝, 태블릿/폴더블 반응형 레이아웃 세밀 튜닝)을 완벽하게 완수함.
- 주요 변경 사항:
  - 신규: `data/gallery/GalleryRepository.kt` (ContentResolver 기반 갤러리 쿼리 및 권한 상태 체크 구현)
  - 신규: `data/sensor/LightSensorRepository.kt` (조도 센서를 flow로 변환 및 Lifecycle-safe한 callbackFlow 리스너 구현)
  - 갱신: `domain/model/DockModeSettings.kt`, `data/settings/SettingsRepository.kt` (조도 센서 자동 야간 모드 및 4단계 감도 설정 lux 저장 기능 추가)
  - 갱신: `standby/StandbyUiState.kt` (갤러리 이미지 URI 목록, 센서 감지 활성 상태 플래그 추가)
  - 갱신: `standby/StandbyViewModel.kt` (조도 센서 Flow를 결합하여 실시간 lux가 감도 미만 시 야간 모드 자동 매핑, 갤러리 사진 비동기 로딩)
  - 갱신: `standby/presets/StandbyPresetLayouts.kt` (Coil을 사용한 Photo Frame 10초 주기 슬라이드 쇼 페이드 인/아웃(Crossfade) 및 태블릿/폴더블용 가로 분할 5:5 웅장한 대칭 칼럼 레이아웃 튜닝)
  - 갱신: `standby/StandbyRoute.kt`, `standby/StandbyScreen.kt` (런타임 사진 권한 유도 및 획득 흐름 연동, 센서 야간 플래그 켜짐 시 저휘도 `oled_pure_black` 테마 강제 덮어쓰기 적용)
  - 갱신: `settings/SettingsViewModel.kt`, `settings/SettingsScreen.kt` (조도 센서 야간 모드 스위치 및 침실/어두움/은은함/실내 4단계 감도 카드 선택 인터페이스 추가, detekt 복잡도 한계 극복을 위한 헬퍼 함수 리팩토링)
  - 갱신: `AndroidManifest.xml` (갤러리 연동용 `READ_MEDIA_IMAGES` 및 `READ_EXTERNAL_STORAGE` 권한 추가)
  - 갱신: `gradle/libs.versions.toml`, `app/build.gradle.kts` (Coil Compose 라이브러리 의존성 추가)
- 검증:
  - 로컬 단위 테스트: `./gradlew testDebugUnitTest` 100% 성공
  - 로컬 정적 분석 및 린트: `./gradlew ktlintCheck detekt` 100% 성공 (detekt Cyclomatic Complexity threshold 15를 충족하기 위해 `SensorSensitivitySelector`와 `getSensitivityLabel`을 리팩토링 및 140자 길이 완벽 대응)
  - 로컬 디버그 빌드: `./gradlew assembleDebug` 100% 성공 (최종 debug APK 패키징 성공)
- 결과: 로컬 갤러리 실연동, 조도 센서 침실 자동 야간 테마 연동, 가로형 태블릿 웅장한 레이아웃 튜닝 완료.
- 후속 작업:
  - 외부 날씨(Weather) API 연동 3차 마일스톤 진행

## 2026-05-25 (대기모드 디자인 프리셋 및 테마 추가 개발)

- 작업: DockMode 대기화면에 8가지의 다양한 시각 프리셋(Minimal, Digital, CalendarFocus, WarmBedside, OledNight, SplitDashboard, BatteryDock, PhotoFrame)과 6가지 테마(Midnight Glass, Warm Bedside, OLED Pure Black, Aurora Gradient, Paper Calendar, Material You)를 제공하는 확장 개발을 성공적으로 완수함.
- 주요 변경 사항:
  - 신규: `domain/model/StandbyThemePreset.kt`, `domain/model/StandbyWidgetType.kt`
  - 신규: `standby/theme/StandbyThemeRegistry.kt`, `standby/widgets/StandbyWidgets.kt`, `standby/presets/StandbyPresetLayouts.kt`
  - 갱신: `domain/model/ClockStyle.kt` (enum에 abstract 메서드 도입을 통해 Cyclomatic Complexity 문제 완전 해결)
  - 갱신: `domain/model/DockModeSettings.kt`, `data/settings/SettingsRepository.kt` (테마 설정 영구 저장 및 앱 재시작 시 상태 복원 지원)
  - 갱신: `standby/StandbyUiState.kt`, `standby/StandbyViewModel.kt`, `standby/StandbyRoute.kt`
  - 갱신: `standby/StandbyScreen.kt` (좌우 스와이프 제스처를 통한 프리셋 전환 기능 및 OLED 저휘도 번인 미세 오프셋 보완)
  - 갱신: `settings/SettingsViewModel.kt`, `settings/SettingsScreen.kt` (8종 프리셋과 6종 테마를 가로 스크롤 LazyRow를 통해 유려하고 아름답게 선택할 수 있도록 리디자인)
  - 갱신: `SPEC.md`, `TECH_SPEC.md`, `DECISIONS.md`, `TASKS.md`, `CHANGELOG.md`
- 검증:
  - 로컬 단위 테스트: `./gradlew testDebugUnitTest` 100% 성공
  - 로컬 정적 분석 및 린트: `./gradlew ktlintCheck detekt` 100% 성공 (ktlintFormat을 활용하여 trailing comma 등 완벽 교정, enum 리팩토링으로 detekt Cyclomatic Complex Method 완전 정복)
  - 로컬 디버그 빌드: `./gradlew assembleDebug` 100% 성공 (debug APK 생성 완료)
- 결과: 대기모드 디자인 프리셋 및 테마 추가 개발 완료. 사용자는 대기화면에서 좌우로 쓸어 넘겨 시계 스타일을 빠르게 바꾸거나 설정 화면에서 프리셋/테마를 편하게 제어할 수 있게 됨.
- 후속 작업:
  - 사진 프레임 실제 로컬 갤러리/Google Photo 연동
  - 외부 Weather API 연동
  - 픽셀/레트로/닉시관 등 추가 디자인 테마 확장

## 2026-05-24 (GitHub IO 랜딩 페이지와 README 정비)

- 작업: GitHub Pages 랜딩 페이지를 앱 정체성이 드러나는 제품 소개 페이지로 개편하고, README 첫 화면에서 DockMode의 목적, 화면, Play Store 준비 자료를 바로 확인할 수 있게 재정리.
- 변경 사항:
  - 신규: `docs/_layouts/default.html`, `docs/assets/styles.css`, `docs/assets/dockmode-icon-512.png`, `docs/assets/dockmode-feature-graphic.png`
  - 갱신: `docs/index.md`를 실제 스크린샷, 권한 정책, Play Store 자산 링크가 포함된 랜딩 페이지로 재작성
  - 갱신: `README.md`를 앱 정체성, 화면 미리보기, 구현 상태, Play Store 준비 자료 중심으로 재구성
  - 갱신: `TASKS.md`, `CHANGELOG.md`에 이번 문서/랜딩 작업 기록
- GitHub 설정:
  - Pages: `main` 브랜치 `/docs`, URL `https://jeiel85.github.io/dockmode-android/`, HTTPS enforced 상태 확인
  - 저장소 description/homepage/topics가 DockMode 랜딩과 일치하는지 확인
- 개인정보 처리방침:
  - 기존 `docs/privacy.md`와 `PRIVACY.md`가 존재하고 공개 URL이 설정되어 있어 새로 만들지 않고 유지
- Play Store 그래픽:
  - 기존 `play_store/graphics/app-icon-512.png`, `feature-graphic-1024x500.png`와 `play_store/screenshots/`가 존재해 재제작하지 않고 랜딩/README에서 노출
- 검증:
  - GitHub Pages 설정 확인: `status=built`, `source=main /docs`, `https_enforced=true`
  - 저장소 description/homepage/topics를 `gh repo edit`로 재확인 및 동일 값 적용
  - Play Store 그래픽과 Pages용 사본 크기 확인: 앱 아이콘 512×512, 피처 그래픽 1024×500, 32-bit PNG
  - GitHub Actions: Android CI run `26364619720` 성공, pages-build-deployment run `26364619108` 성공
  - 공개 URL 확인: `https://jeiel85.github.io/dockmode-android/` HTTP 200, `https://jeiel85.github.io/dockmode-android/privacy/` HTTP 200
  - 로컬에 Ruby/Bundler와 Playwright/Chrome이 없어 로컬 Jekyll 빌드와 브라우저 픽셀 렌더링은 실행하지 못함. GitHub Pages 원격 빌드와 공개 URL 응답으로 대체 확인.
- 결과: GitHub IO 랜딩/README/스토어 준비 자료 노출 정비 완료.
- 후속 작업:
  - Play Console 업로드 시 스크린샷 비율 거부가 발생하면 `play_store/screenshots/README.md` 기준으로 2:1 패딩본 추가 생성.

## 2026-05-23 (Play Store 그래픽 자산 제작)

- 작업: Play Console 기본 등록정보에 필요한 정식 앱 아이콘 512×512 PNG와 피처 그래픽 1024×500 PNG를 제작하고, 임시 런처 아이콘 벡터를 같은 모티프로 동기화.
- 디자인 기준:
  - 기존 DockMode 리뉴얼 팔레트(Obsidian, Space Blue, Amber, Starlight Ivory)를 사용.
  - Apple StandBy 명칭, UI 구성, 아이콘 형태를 복제하지 않고 Android 충전 거치대용 시계 앱을 독립적으로 표현.
  - 피처 그래픽은 실제 앱 캡처(`play_store/screenshots/03-standby-minimal.png`, `04-standby-digital.png`)를 합성해 스토어 이미지와 구현 화면이 어긋나지 않도록 구성.
- 추가/변경 파일:
  - 신규: `scripts/generate-store-graphics.py` (Pillow 기반 그래픽 자산 재생성 스크립트)
  - 신규: `play_store/graphics/app-icon-512.png`, `play_store/graphics/feature-graphic-1024x500.png`, `play_store/graphics/README.md`
  - 갱신: `app/src/main/res/drawable/ic_launcher_background.xml`, `app/src/main/res/drawable/ic_launcher_foreground.xml`
  - 갱신: `TASKS.md`, `CHANGELOG.md`, `README.md`, `play_store/listing/README.md`, `play_store/onboarding-checklist.md`, `play_store/listing/{ko-KR,en-US}/long-description.txt`
- 검증:
  - `python scripts\generate-store-graphics.py` 실행 성공.
  - Pillow로 산출물 크기/모드 확인: `app-icon-512.png` = 512×512 RGBA, `feature-graphic-1024x500.png` = 1024×500 RGBA.
  - 산출물 2종을 눈으로 확인해 앱명 가독성, 실제 화면 합성, 과도한 유사 UI 없음 확인.
- 결과: Play Console 기본 그래픽 자산 준비 완료. 사용자는 `play_store/graphics/`의 PNG 2종을 업로드하면 됨.
- 후속 작업:
  - Play Console 실제 업로드 후 거부 사유가 있으면 해당 사유 기준으로 그래픽 자산 재조정.
  - 브랜드명 최종 변경 시 `DockMode` 텍스트가 들어간 피처 그래픽과 스토어 등록정보를 함께 갱신.

## 2026-05-23 (Play Console 최초 등록 사전 자료 준비)

- 작업: Play Console에 DockMode를 최초 등록하기 위한 자료를 일괄 정비. 등록 자체(콘솔 클릭, 결제, 약관 동의, 키스토어 생성)는 `AGENTS.md §8` 사전 승인 항목이라 사용자 액션으로 남기고, 그 외 자동 정비 가능한 부분은 모두 끝냄.
- 정책 점검 결과:
  - 외부 콘솔 작업 / 결제 / 시크릿(키스토어) 생성 / 상표 최종 결정은 `AGENTS.md §2`(자동 진행 제외), `§8`(사전 승인 필요), `ADR-004`(앱명 출시 전 상표 검토)로 사용자 직접 수행.
  - 저장소가 끝낼 수 있는 것: 메타데이터/양식 초안, 공개 URL, 빌드 자동 서명 인프라, 단계별 체크리스트, 상표 사전 리서치.
- 추가/변경 파일:
  - 신규: `play_store/listing/README.md`, `play_store/listing/category-and-audience.md`, `play_store/listing/data-safety-form.md`, `play_store/listing/content-rating-answers.md`, `play_store/listing/ko-KR/{short,long}-description.txt`, `play_store/listing/en-US/{short,long}-description.txt`, `play_store/onboarding-checklist.md`
  - 신규: `docs/keystore-guide.md` (permalink `/keystore-guide/`), `docs/privacy.md` (permalink `/privacy/`), `docs/branding-research.md` (permalink `/branding-research/`)
  - 갱신: `docs/_config.yml` (PRIVACY.md exclude 제거, 의도는 없으나 무해), `docs/index.md` (개인정보 링크를 Pages 내부로), `PRIVACY.md` (공개 URL 안내 추가), `RELEASE.md` (§6/§7 갱신)
  - 갱신: `app/build.gradle.kts` (env 4종 모두 있을 때만 적용되는 release signingConfig)
  - 갱신: `.github/workflows/android-ci.yml` (`Decode upload keystore` 단계 추가, `Bundle release AAB`에 env 4종 전달)
- 상표 리서치 (`docs/branding-research.md`):
  - Play Store 영문 검색 결과 `DockMode` 정확명 충돌은 발견되지 않음.
  - 유사 컨셉 강력 경쟁자: DockScreen - StandBy Mode, StandBy Mode: Clock & Widgets, Dock Station Digital Clock.
  - USPTO/KIPRIS/EUIPO/J-PlatPat 정식 상표 검색은 사용자 직접 수행 필요. 충돌 시 후보명(DeskDock, DockGlance, BedsideDock, JeielDock 등) 제시.
  - Play Console 앱 이름은 부제 포함 `DockMode - 거치대 시계 & 일정` 권장 (50자 이내).
- 검증:
  - `./gradlew ktlintCheck assembleDebug bundleRelease` 모두 성공. 시크릿 없는 unsigned AAB 경로가 기존과 동일하게 동작함을 확인.
  - 상표 결과는 자동 검색 한계로 사용자 4개 DB 직접 조회로 보강 필요.
- 후속 작업:
  - (사용자) Play Developer 계정 등록 + 결제 + 상표 4개 DB 조회 + 키스토어 생성 + Play Console 첫 등록은 `play_store/onboarding-checklist.md` 단계 A~I로 진행.
  - 정식 앱 아이콘 512×512 / 피처 그래픽 1024×500 디자인은 별도 후속.
  - 캘린더 권한 허용 상태 standby 스크린샷 보강.

## 2026-05-23 (statusBar deprecation 대응 + 실기기 스크린샷)

- 작업: 리뉴얼 디자인 이식 직후 남아 있던 `window.statusBarColor` / `navigationBarColor` deprecation 경고를 정리하고, 새 디자인을 README/Play Store에 반영하기 위해 Galaxy S24(SM-S921N) 실기기로 핵심 화면 5종을 캡처.
- 코드 변경:
  - `ui/theme/Theme.kt`: SideEffect 안에서 `window.statusBarColor` / `navigationBarColor` 직접 설정을 제거하고, `WindowInsetsControllerCompat`의 `isAppearanceLightStatusBars` / `isAppearanceLightNavigationBars`로 시스템 바 아이콘 톤만 제어하도록 교체. 시스템 바 배경은 `enableEdgeToEdge`(MainActivity) + 화면 배경에 위임.
- 캡처 절차 (ADB):
  - `adb shell am force-stop io.jeiel85.dockmode.debug` → `am start MainActivity` → screencap 으로 홈 캡처
  - 홈 스크롤 → `설정` 버튼 좌표 탭 → SettingsScreen 캡처
  - 시계 스타일 카드(미니멀=200, 디지털=540, 캘린더 중심=880 / y=720) 탭 → 뒤로 → `대기 화면 시작`(540, 950) → StandbyActivity가 sensorLandscape로 회전 → screencap (2340×1080)
  - 스타일별로 1·2·3 반복하여 Minimal / Digital / CalendarFocus 3종 standby 캡처
  - 도중에 시스템 "AutoInput이(가) 계속 중단됨" 다이얼로그가 떠 좌표 탭을 가로채는 사고가 있었음. 다이얼로그 dismiss 후 재진행.
- 산출 파일 (`docs/screenshots/`):
  - `01-home.png`, `01b-home-scrolled.png`
  - `02-settings.png`
  - `03-standby-minimal.png`, `04-standby-digital.png`, `05-standby-calendar.png`
- Play Store 사본: `play_store/screenshots/`에 5종 동일 파일 + 업로드 순서/요건 README
- 문서 갱신: `README.md` "화면 미리보기" 섹션 신설, `docs/screenshots/README.md` 캡처 환경, `CHANGELOG.md` Unreleased에 statusBar 변경/스크린샷 추가 항목 정리.
- 검증:
  - 로컬: `./gradlew ktlintCheck detekt assembleDebug` 모두 성공. statusBarColor deprecation 경고 사라짐 확인.
  - 실기기: Galaxy S24에서 5종 화면 직접 실행 확인. 야간 호박색 미니멀 모드와 디지털 글래스 패널, 캘린더 리스트 모두 정상 표시.
  - 캡처 시 캘린더 권한을 의도적으로 허용하지 않아 안내 문구가 표시됨 (권한 미허용 케이스 가독성도 함께 검증).
- 알려진 제약 / 후속 작업:
  - UIAutomator `dump` 명령이 Compose 화면에서 idle 상태를 잡지 못해 testTag 기반 좌표 추출이 어려움. 좌표는 캡처 이미지에서 시각적으로 추정. 향후 instrumented test로 재현성 보장 필요.
  - Play Console 폰 스크린샷 비율 제한(약 2:1)을 정확히 맞추려면 좌우/상하 패딩 추가 후 재업로드가 필요할 수 있음. 거부 시 패딩 처리.
  - 캘린더 권한을 허용한 상태의 캡처(실제 일정 표시)도 추가 캡처 검토.

## 2026-05-22 (UI 디자인 리뉴얼 1차 이식)

- 작업: 사용자가 별도 워크스페이스(`D:/Project/dockmode-renew`)에서 진행한 디자인 리뉴얼을 본 저장소(`io.jeiel85.dockmode`) UI에 모두 이식. 화면 구성과 기능 매칭을 함께 가져왔으나, 정책 위반 의존성(Firebase, Retrofit, Moshi, OkHttp, Room, KSP, Roborazzi, Secrets Gradle Plugin)은 가져오지 않음.
- 가져온 디자인 변경 사항:
  - 새 컬러 팔레트 "Premium Ambient Slate & Obsidian" (SpaceBlue/SpaceIndigo/CalmTeal/CardSlate/GlassObsidian/StarlightIvory 등) — `ui/theme/Color.kt`
  - 다크/라이트 컬러 스킴 + 상태바·네비게이션바 동기화 — `ui/theme/Theme.kt`
  - 풍부한 Typography (displayLarge ~ labelMedium, 모노스페이스 시계용 폰트) — `ui/theme/Type.kt`
  - HomeScreen: "DOCK MODE" 라벨 헤더, 충전 상태 카드(아이콘+펄스 애니메이션), Calendar/DreamService 카드 아이콘화, 풀폭 Start Standby CTA, 설정 진입 OutlinedButton
  - SettingsScreen: 시계 스타일 3종 카드형 세그먼트 셀렉터(미리보기 "12:00" / "12:00:30" / "12 / 일정"), 토글 + 설명 문구, 개인정보 카드
  - StandbyScreen: 디지털 레이아웃 우측 글래스 패널, 캘린더 포커스 레이아웃 이벤트 리스트, 미니멀 모드 야간 호박색 톤(`animateColorAsState`), 우상단 닫기 버튼
  - MainActivity: `androidx.navigation.compose` 기반 `NavHost`로 home ↔ settings 화면 전환
- 변경 파일:
  - 갱신 Kotlin: `MainActivity.kt`, `home/HomeScreen.kt`, `settings/SettingsScreen.kt`, `standby/StandbyScreen.kt`, `ui/theme/{Color,Theme,Type}.kt`
  - 갱신 리소스: `app/src/main/res/values/strings.xml`, `values-en/strings.xml` (설정 토글 설명, 닫기 버튼, 일정 표시 꺼짐 문구 추가)
  - 갱신 빌드: `gradle/libs.versions.toml`(material-icons-core, material-icons-extended, navigation-compose 추가), `app/build.gradle.kts`(세 의존성 추가)
- 유지된 파일(패키지/구조 동일하여 변경 불필요): `DockModeApplication.kt`, `home/HomeViewModel.kt`, `settings/SettingsViewModel.kt`, `standby/{StandbyActivity,StandbyDreamService,StandbyRoute,StandbyUiState,StandbyViewModel}.kt`, `data/**`, `domain/**`, `util/**`, `AndroidManifest.xml`, `res/values/{colors,themes}.xml`, `res/values-night/themes.xml`
- 의도적으로 가져오지 않은 항목 (정책 충돌):
  - Firebase BOM, Retrofit, Moshi, OkHttp logging interceptor — 네트워크/외부 API 미허용
  - Room, KSP — 로컬 DB 비도입 정책
  - Roborazzi — 추가 테스트 인프라(스크린샷 테스트) 도입 보류
  - Secrets Gradle Plugin / `.env` — API 키 미사용 정책
  - AI Studio 기본 namespace/applicationId(`com.example` / `com.aistudio.dockmode.vbxwqh`) — 기존 식별값(`io.jeiel85.dockmode`) 유지
- 검증:
  - `./gradlew ktlintCheck` ✓
  - `./gradlew detekt` ✓
  - `./gradlew testDebugUnitTest` ✓ (Formatters, CalendarFilters, BurnInOffset, BatteryStatusMapper, CalendarRepositoryRange 5종 통과)
  - `./gradlew assembleDebug` ✓ (debug APK 생성)
  - `./gradlew lintDebug` ✓ (BUILD SUCCESSFUL)
  - 경고 1건: `window.statusBarColor` / `navigationBarColor`가 Android 15에서 deprecated. OLED 검정 배경 유지를 위해 의도적으로 유지. 후속 작업으로 `WindowInsetsController` 기반 대체 검토.
- 결과: 디자인 리뉴얼 1차 이식 완료. 커밋·푸시 후 GitHub Actions에서 동일 결과 확인 예정. 실기기에서 새 디자인의 가독성/번인 위험/세 시계 스타일 전환 동작은 후속 작업으로 분리.

## 2026-05-22

- 작업: 새 버전 만들기 절차 정비. `nightseed-survivor` 저장소의 태그 트리거 자동 Release 패턴을 DockMode에 적용.
- 변경 사항:
  - `.github/workflows/android-ci.yml`에 `permissions: contents: write`, `Collect release artifacts`(태그 이름 기반 산출물 정규화), `Resolve release notes`(`docs/releases/<tag>.md` 우선), `softprops/action-gh-release@v2`(태그 푸시 시 Release 생성·갱신) 단계 추가.
  - upload-artifact 단계가 정규화된 파일명을 가리키도록 경로 갱신 (`release-assets/dockmode-*-...`).
  - `docs/releases/README.md` 신규: 형식 가이드와 태그 푸시 흐름 정의.
  - `play_store/release_notes/README.md` 신규: BCP-47 언어 태그 형식, Play Console 업로드 절차 정의.
  - `docs/releases/v0.1.0.md`를 실제 v0.1 구현 기준으로 재작성 (가로 대기 화면, DreamService, 시계 스타일 3종, 검증, 알려진 제약, 다운로드 섹션).
  - `play_store/release_notes/v0.1.0.txt`를 한국어/영어 BCP-47 블록과 500자 이하 본문으로 재작성.
  - `RELEASE.md`를 태그 트리거 자동화 기준으로 전면 갱신 (산출물 파일명 표, 새 버전 만들기 절차, GitHub Release 확인 명령, 롤백 절차).
- 검증:
  - 워크플로 변경 후 main 푸시로 일반 빌드 단계가 그대로 동작하는지 CI에서 확인. 태그 트리거는 실제 태그 푸시 전까지 dry-run 불가 → 실제 푸시 시점에 재확인 필요.
  - `docs/releases/v0.1.0.md` 본문은 v0.1 실제 구현 항목 기준이므로 후속 변경 발생 시 함께 갱신.
- 결과: 절차 정비 완료. 사용자 승인 후 `v0.1.0` 태그 푸시 → 태그 트리거 CI(run 26276140568, 1m5s)가 모든 단계 통과하고 GitHub Release를 자동 생성. Release URL: <https://github.com/jeiel85/dockmode-android/releases/tag/v0.1.0>
- 첨부된 산출물:
  - `dockmode-v0.1.0-debug.apk` (≈ 9.85 MB)
  - `dockmode-v0.1.0-release.aab` (≈ 2.33 MB, unsigned)
  - `dockmode-v0.1.0-mapping.txt` (≈ 17.4 MB)
- Release 본문은 `docs/releases/v0.1.0.md`가 정상 사용됨 (수기 노트 우선순위 동작 확인).

### 추가 절차: 바탕화면 내보내기

- 같은 머신의 다른 Android 프로젝트(markleaf, lumina-daily 등)와 동일하게 사용자 바탕화면에 `<prefix>-<tag>.aab`와 `<prefix>-<tag>-release-notes.txt`를 두는 규칙이 빠져 있던 점을 보완.
- 신규 `scripts/export-release-to-desktop.ps1`: `gh release download`로 AAB를 받고, `play_store/release_notes/<tag>.txt`와 함께 바탕화면에 복사. 최신 태그 자동 감지 지원.
- v0.1.0 산출물 실제 내보내기 확인:
  - `dockmode-v0.1.0.aab` (2,330,832 B)
  - `dockmode-v0.1.0-release-notes.txt` (1,229 B)
  - 저장 경로: `[Environment]::GetFolderPath('Desktop')` → `C:\Users\jeiel\OneDrive\바탕 화면` (OneDrive 동기화 폴더)
- 문서 동기화: `RELEASE.md`에 §4-1 "바탕화면으로 산출물 내보내기" 추가, `docs/releases/README.md` 흐름 6단계로 추가.

- 후속 작업:
  - 릴리즈 키스토어 구성과 서명된 AAB 생성 절차 정리.
  - 첫 실기기 검증 후 v0.1.1 패치 또는 v0.2.0으로 다음 릴리즈 진행 (versionCode 증가 필수).

## 2026-05-22

- 작업: GOALS.md Goal 1+2+3 통합 구현. DockMode Android 앱의 Gradle 골격, MainActivity/HomeScreen, StandbyActivity, StandbyDreamService, 캘린더 권한 UX, 번인 방지, 다크 테마, 단위 테스트, ktlint/detekt 설정 일괄 추가.
- 적용 식별값:
  - Gradle namespace/applicationId: `io.jeiel85.dockmode`
  - minSdk 26 / compileSdk 35 / versionName 0.1.0 / versionCode 1
  - 산출물 접두어: `dockmode`
- 변경 파일:
  - 신규: `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `gradle/wrapper/gradle-wrapper.{jar,properties}`, `gradlew`, `gradlew.bat`, `.editorconfig`, `.gitattributes`, `config/detekt/detekt.yml`
  - 신규: `app/build.gradle.kts`, `app/proguard-rules.pro`, `app/src/main/AndroidManifest.xml`
  - 신규: `app/src/main/res/values/{strings,colors,themes}.xml`, `values-en/strings.xml`, `values-night/themes.xml`, `xml/{standby_dream,backup_rules,data_extraction_rules}.xml`, `mipmap-anydpi-v26/*`, `drawable/ic_launcher_*.xml`
  - 신규 Kotlin: `DockModeApplication.kt`, `MainActivity.kt`, `domain/model/*`, `data/battery/BatteryStateRepository.kt`, `data/calendar/CalendarRepository.kt`, `data/settings/SettingsRepository.kt`, `home/HomeScreen.kt`, `home/HomeViewModel.kt`, `settings/SettingsScreen.kt`, `settings/SettingsViewModel.kt`, `standby/{StandbyActivity,StandbyDreamService,StandbyRoute,StandbyScreen,StandbyUiState,StandbyViewModel}.kt`, `ui/theme/{Color,Theme,Type}.kt`, `util/{Formatters,CalendarFilters,BurnInOffset,TickerFlow}.kt`
  - 신규 테스트: `app/src/test/java/io/jeiel85/dockmode/util/{Formatters,CalendarFilters,BurnInOffset}Test.kt`, `data/battery/BatteryChargingMapperTest.kt`, `data/calendar/CalendarRepositoryRangeTest.kt`
  - 갱신: `TASKS.md` (Milestone 0~4 체크 갱신), `CHANGELOG.md` (Unreleased 상세화), `DECISIONS.md` (ADR-006~008 추가), `HISTORY.md` (본 항목)
- 검증:
  - 로컬 환경에 Gradle CLI와 Android SDK가 없음 (`JAVA_HOME` 미설정, `ANDROID_HOME` 없음). `./gradlew` 실행 불가로 lint/test/build는 모두 GitHub Actions에 위임.
  - 정적 검토: Manifest 권한·서비스 메타데이터, ProjectId 일치, Compose 컴포저블 구조, 권한 분기, DreamService Lifecycle 처리 수동 확인.
  - 단위 테스트는 android.jar의 `static final int` 상수만 참조하도록 매핑 로직을 순수 함수(`BatteryStatusMapper.map`)로 분리해 작성.
- 결과: 코드/리소스/문서 묶음 작성 완료. 초기 푸시 후 CI에서 detekt `LongParameterList`, ktlint 다수 스타일 위반이 발견돼 detekt 임계값 완화(8)와 ktlint 스타일 규칙(parameter-list-wrapping, parameter-wrapping, function-expression-body, multiline-expression-wrapping, expression-operand-wrapping, chain-method-continuation, no-empty-first-line-in-class-body, class-signature, function-signature) 비활성화, `SettingsViewModel` 선언 사이 빈 줄 추가로 해결.
- CI 최종 결과 (run 26275335586, 약 3분 41초):
  - ✓ ktlintCheck + detekt
  - ✓ testDebugUnitTest
  - ✓ assembleDebug → `dockmode-debug-apk` (≈ 9.65 MB)
  - ✓ bundleRelease → `dockmode-release-aab` (≈ 2.29 MB, unsigned)
  - ✓ R8 mapping → `dockmode-mapping` (≈ 1.43 MB)
- 후속 작업:
  - 실기기에서 StandbyActivity 화면 유지, 캘린더 권한 흐름, DreamService 선택/표시 수동 검증 후 본 문서에 추가 기록
  - 태블릿/폴더블 가로 분할 레이아웃 최적화
  - 야간 모드 자동 적용 정책(시간 기반/조도 센서) 결정
  - 정식 앱 아이콘 디자인 (현재 어댑티브 아이콘은 임시 벡터)
  - 릴리즈 키스토어 구성 및 서명된 AAB 생성 절차 정리
  - GitHub Actions 사용 액션의 Node.js 20 → 24 마이그레이션 (`actions/checkout@v4` 등 deprecation 경고 대응)

## 2026-05-22

- 작업: 개발 완료에 따른 GitHub 저장소 정비
- 변경 사항:
  - GitHub Pages 활성화 (source `main` 브랜치 `/docs`) → `https://jeiel85.github.io/dockmode-android/`
  - 저장소 description: "Android 충전 거치대용 시계·달력 대시보드. Kotlin + Jetpack Compose + DreamService 기반 로컬 우선 앱." 설정
  - 저장소 homepage URL을 GitHub Pages URL로 지정
  - 저장소 토픽 추가: `android`, `kotlin`, `jetpack-compose`, `dreamservice`, `dockmode`, `standby`, `clock`, `calendar`, `material3`, `local-first`
  - README.md를 v0.1 구현 완료 기준으로 재작성: CI/Pages 배지, 화면 구성표, 빌드 명령, 문서 인덱스, 권한 정책 요약 반영
  - `docs/index.md`, `docs/_config.yml` (Cayman 테마) 추가로 Pages 랜딩 페이지 구성
- 검증:
  - `gh api repos/.../pages` → status `built`, public `true`
  - `curl -I https://jeiel85.github.io/dockmode-android/` → HTTP 200
  - 저장소 메타데이터 조회 결과 description/homepage/topics 정상 반영
- 결과: 성공
- 후속 작업:
  - Pages 사이트에 실기기 스크린샷 추가 (현재 텍스트 위주)
  - 라이선스 결정 및 LICENSE 파일 추가

## 2026-05-22

- 작업: DockMode 프로젝트 코드와 레포 아이디 확정 및 설계 묶음 반영
- 적용 식별값:
  - Project Code: `DKM-ANDROID`
  - Repository ID: `dockmode-android`
  - Repository URL: `https://github.com/jeiel85/dockmode-android.git`
  - Android applicationId/namespace: `io.jeiel85.dockmode`
- 변경 파일:
  - PROJECT_ID.md: 프로젝트 식별값 기준 문서 추가
  - AGENTS.md: 프로젝트 설정값과 고유 정책에 식별값 반영
  - README.md: 프로젝트 식별값 표 추가
  - GOALS.md: Goal 프롬프트에 PROJECT_ID.md 확인 절차와 식별값 반영
  - TECH_SPEC.md: 기술 설계 식별값 블록 추가
  - TASKS.md: 저장소 초기화 작업에 식별값 확인 항목 추가
  - DECISIONS.md: ADR-005 추가
  - CHANGELOG.md: 식별값 적용 변경 사항 기록
- 검증:
  - 문서 내 기존 임시 패키지명 참조 제거 확인
  - ZIP 묶음 재생성 확인
- 결과: 성공
- 후속 작업:
  - 실제 GitHub 저장소 `dockmode-android` 생성 후 origin URL 연결
  - Gradle 프로젝트 생성 시 applicationId/namespace 값 일치 확인

## 2026-05-22

- 작업: Android 충전 거치대 시계·달력 앱 DockMode 설계 묶음 작성
- 변경 파일:
  - AGENTS.md: 기존 범용 에이전트 규칙을 DockMode 프로젝트 설정값과 Android 고유 정책으로 통합
  - README.md: 프로젝트 개요, 기능 범위, 문서 구조 작성
  - SPEC.md: 제품 요구사항, 사용자 시나리오, 화면 정의, 성공 기준 작성
  - TECH_SPEC.md: Kotlin, Compose, DreamService, BatteryManager, Calendar Provider 기반 기술 설계 작성
  - TASKS.md: 마일스톤별 작업 목록과 완료 기준 작성
  - GOALS.md: 에이전트 코딩용 3단계 Goal 프롬프트 작성
  - DECISIONS.md: 주요 기술 결정 기록
  - PRIVACY.md: 권한과 개인정보 처리 정책 작성
  - RELEASE.md: Android 릴리즈 검증 절차 작성
  - CHANGELOG.md: 초기 변경 사항 기록
  - .github/workflows/android-ci.yml: Android CI 템플릿 작성
- 검증:
  - 문서 파일 생성 확인
  - ZIP 묶음 생성 확인
- 결과: 설계 묶음 생성 완료
- 후속 작업:
  - 실제 Android 프로젝트 생성 후 Gradle 명령 실행 검증
  - Play Store 출시 전 앱명/상표/스토어 정책 검토
  - 실기기에서 DreamService 동작 검증
