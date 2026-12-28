# DockMode

[![Android CI](https://github.com/jeiel85/dockmode-android/actions/workflows/android-ci.yml/badge.svg?branch=main)](https://github.com/jeiel85/dockmode-android/actions/workflows/android-ci.yml)
[![GitHub Pages](https://img.shields.io/badge/landing-jeiel85.github.io%2Fdockmode--android-2ea44f)](https://jeiel85.github.io/dockmode-android/)
[![Latest Release](https://img.shields.io/github/v/release/jeiel85/dockmode-android?include_prereleases&label=release)](https://github.com/jeiel85/dockmode-android/releases)
[![License](https://img.shields.io/badge/license-TBD-lightgrey)](#라이선스)

Android 충전 거치대용 시계·위젯·사진 액자 앱입니다.

DockMode는 충전 스탠드에 올려둔 휴대전화와 태블릿을 시계, 위젯, 사진 액자로 바꿔 줍니다. Kotlin + Jetpack Compose로 만든 Android 네이티브 앱이고, 충전 중 자동 실행은 Android 스크린세이버(`DreamService`)로 제공합니다.

> 현재 `DockMode`는 작업용 앱명입니다. Play Store 정식 출시 전 상표, 중복 앱명, 스토어 정책 검토를 별도로 완료해야 합니다.

- 랜딩 페이지: <https://jeiel85.github.io/dockmode-android/>
- 개인정보 처리방침: <https://jeiel85.github.io/dockmode-android/privacy/>
- 릴리즈: <https://github.com/jeiel85/dockmode-android/releases>

## 무엇을 하나

- **위젯**: 아날로그, 디지털, 달, 세계 시각, 달력, 오늘 일정, 배터리, 다음 알람 가운데 골라 두 칸에 놓습니다.
- **사진**: 직접 고른 사진이 30초마다 넘어갑니다.
- **시계**: 볼드, 다이얼, 하늘, 플립, 세리프, 글자 6종.
- **야간 화면**: 방이 어두워지면 붉고 어두운 화면으로 바뀝니다.

좌우로 밀면 화면이, 위아래로 밀면 시계나 위젯이 바뀝니다. 한 번 누르면 버튼이 나오고, 길게 누르면 꾸미기 창이 열립니다.

## 화면 미리보기

| 볼드 | 하늘 |
|---|---|
| <img src="docs/screenshots/clock-bold.png" alt="볼드 시계" width="400"/> | <img src="docs/screenshots/clock-sky.png" alt="하늘 시계" width="400"/> |

| 위젯 | 야간 화면 |
|---|---|
| <img src="docs/screenshots/widgets.png" alt="아날로그 시계와 달력 위젯" width="400"/> | <img src="docs/screenshots/night.png" alt="붉은 야간 화면" width="400"/> |

캡처는 화면 이미지 테스트(`ScreensTest`)가 그린 것이며 원본은 [docs/screenshots/](docs/screenshots/)에 있습니다.

## 현재 구현

| 영역 | 상태 |
|---|---|
| 대기 화면 | `StandbyActivity`. 전체화면, 가로·세로, 화면 켜 두기(끌 수 있음) |
| 스크린세이버 | `StandbyDreamService`. 앱에서 시작한 화면과 같음 |
| 일정 | `READ_CALENDAR` 허용 시 Android Calendar Provider로 오늘 일정 조회 |
| 배터리·알람 | `ACTION_BATTERY_CHANGED`와 시스템의 완충 예상 시간, `AlarmManager`의 다음 알람 시각 |
| 사진 | 시스템 사진 선택 도구. 사진 권한 없음 |
| 야간 화면 | 조도 센서. 끔·자동·항상, 바뀌는 밝기 4단계 |
| 설정 저장 | Jetpack DataStore Preferences. 1.x 설정을 이어받음 |
| 다국어 | 한국어 기본, 영어 필수 리소스 |
| 품질 확인 | ktlint, detekt, 단위 테스트, 화면 이미지 테스트, debug APK, release AAB를 GitHub Actions에서 실행 |

자세한 진행 상태는 [TASKS.md](TASKS.md)를 참고하세요.

## Play Store 준비 자료

| 항목 | 파일 |
|---|---|
| 앱 아이콘 512 x 512 | [play_store/graphics/app-icon-512.png](play_store/graphics/app-icon-512.png) |
| 피처 그래픽 1024 x 500 | [play_store/graphics/feature-graphic-1024x500.png](play_store/graphics/feature-graphic-1024x500.png) |
| 휴대전화 스크린샷 | [play_store/screenshots/](play_store/screenshots/) |
| 한국어/영어 등록정보 | [play_store/listing/](play_store/listing/) |
| 개인정보 처리방침 URL | <https://jeiel85.github.io/dockmode-android/privacy/> |
| 온보딩 체크리스트 | [play_store/onboarding-checklist.md](play_store/onboarding-checklist.md) |

그래픽 자산은 `scripts/generate-store-graphics.py`로 재생성할 수 있습니다.

```powershell
python scripts\generate-store-graphics.py
```

## 프로젝트 식별값

| 항목 | 값 |
|---|---|
| Project Code | `DKM-ANDROID` |
| Repository ID | `dockmode-android` |
| Repository URL | `https://github.com/jeiel85/dockmode-android.git` |
| Android Application ID | `io.jeiel85.dockmode` |
| Android Namespace | `io.jeiel85.dockmode` |
| Artifact Prefix | `dockmode` |
| Min SDK | 26 |
| Compile SDK | 36 |

## 기술 스택

| 영역 | 선택 |
|---|---|
| 언어 | Kotlin 2.0 |
| UI | Jetpack Compose, Material 3 |
| 아키텍처 | MVVM + Repository + StateFlow |
| 설정 저장 | Jetpack DataStore Preferences |
| 일정 데이터 | Android Calendar Provider |
| 충전 상태 | BatteryManager |
| 스크린세이버 | DreamService |
| 빌드 | Gradle Kotlin DSL, AGP 8.10, compileSdk/targetSdk 36 |
| 정적 분석 | ktlint, detekt |
| CI | GitHub Actions |

## 빠른 시작

사전 조건:

- JDK 17
- Android SDK Platform 36
- Android Studio Koala 이상 권장

```bash
git clone https://github.com/jeiel85/dockmode-android.git
cd dockmode-android
./gradlew assembleDebug
```

자주 쓰는 검증 명령:

```bash
./gradlew ktlintCheck
./gradlew detekt
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew bundleRelease
```

## 권한과 개인정보

- `READ_CALENDAR` 권한은 사용자가 캘린더를 연결할 때만 요청합니다.
- 사진 권한은 쓰지 않습니다. 고른 사진의 주소만 설정에 저장합니다.
- 캘린더 이벤트 제목과 시간은 화면 표시 목적 외 저장하지 않습니다.
- 네트워크 권한, 광고 SDK, 분석 SDK, crash reporting SDK, 로그인 기능은 포함하지 않습니다.
- 공개 개인정보 처리방침은 [GitHub Pages 개인정보 처리방침](https://jeiel85.github.io/dockmode-android/privacy/)입니다.

## 문서

| 파일 | 역할 |
|---|---|
| [SPEC.md](SPEC.md) | 제품 요구사항과 사용자 흐름 |
| [TECH_SPEC.md](TECH_SPEC.md) | 기술 아키텍처와 컴포넌트 설계 |
| [TASKS.md](TASKS.md) | 마일스톤, 완료 기준, 후속 작업 |
| [DECISIONS.md](DECISIONS.md) | 기술적 결정과 근거 |
| [RELEASE.md](RELEASE.md) | 빌드, 서명, 릴리즈 절차 |
| [CHANGELOG.md](CHANGELOG.md) | 사용자에게 공개 가능한 변경 요약 |
| [HISTORY.md](HISTORY.md) | 작업 과정, 검증, 결과 기록 |
| [AGENTS.md](AGENTS.md) | AI 코딩 에이전트 작업 규칙 |

## 주의 사항

DockMode는 충전 연결만으로 백그라운드에서 Activity를 강제 실행하지 않습니다. 자동 대기 화면은 사용자가 Android 스크린세이버로 선택한 `DreamService` 흐름을 따릅니다. 날씨, 외부 캘린더 API, 계정 로그인, 광고, 분석은 별도 승인 전까지 추가하지 않습니다.

## 글꼴

Pretendard, Big Shoulders, Gloock, Outfit을 씁니다. 모두 SIL Open Font License이며 원문은 [docs/licenses/](docs/licenses/)에 있습니다.

## 라이선스

앱 코드의 라이선스는 아직 지정되지 않았습니다. 외부에서 코드를 재사용하기 전에 저장소 소유자에게 문의하세요.
