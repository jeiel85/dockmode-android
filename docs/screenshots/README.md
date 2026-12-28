# DockMode 화면 캡처

README와 랜딩 페이지가 쓰는 이미지입니다. 화면 이미지 테스트(`ScreensTest`)가 앱의 실제 화면 코드를 그린 결과이며, 기기에서 찍은 것이 아닙니다.

| 파일 | 화면 | 원본 이름 |
|---|---|---|
| `clock-bold.png` | 볼드 시계 | `face-Bold-phone.png` |
| `clock-sky.png` | 하늘 시계, 해 질 녘 | `face-Sky-dusk.png` |
| `widgets.png` | 아날로그·달력 위젯 | `widgets-Analog-phone.png` |
| `night.png` | 야간 화면 | `night-widgets.png` |
| `home.png` | 홈 | `home-phone.png` |

## 다시 만들기

`./gradlew testDebugUnitTest`를 실행하면 `app/build/screens/`에 모든 화면이 저장됩니다. CI에서는 `dockmode-screens` 산출물로 받습니다. 화면이 바뀌면 위 표의 원본을 이 폴더에 복사합니다.
