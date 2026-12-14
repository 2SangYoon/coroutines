# Coroutine 및 이미지 그리드 앱

Kotlin과 Jetpack Compose로 구현한 네트워크 이미지 그리드 앱입니다.

- Retrofit과 kotlinx.serialization으로 JSONPlaceholder의 사진 목록을 가져옵니다.
- ViewModel의 `viewModelScope`와 Repository의 `suspend` / `withContext`로 비동기 요청을 처리합니다.
- Loading / Success / Error 상태를 표시하고 재요청을 지원합니다.
- Coil 3의 `AsyncImage`로 사진 30개를 2열 그리드에 표시합니다. 로딩·오류 대체 이미지와 접근성 설명을 제공합니다.

## 프롬프트와 구현 내용

기존 앱은 Android Studio의 Gemini로 구현했습니다. 아래에는 이번 추가 작업에서 실제로 받은 요청을 기록했습니다. 이번 추가 변경은 Codex가 작성했습니다.

| 프롬프트 | 구현한 내용 |
| --- | --- |
| “내가 진행해둔 부분이 있어서 그 부분 확인하고 교안대로 추가 구현만 진행해주면 될 것 같아” | 기존 API와 화면을 유지하고 Repository에 IO Dispatcher 주입과 `withContext`를 추가했습니다. fake 저장소, Main Dispatcher 교체 규칙, `runTest` 기반 성공·실패·재시도 테스트를 작성했습니다. |
| “README에 프롬프트와 그걸로 뭘 구현했는지 간략하게 작성해야해” | 이 README에 앱 기능과 실제 요청에 따른 추가 구현 내용을 정리했습니다. |

## 단위 테스트

`MainViewModelTest`는 실제 서버 없이 다음 세 가지를 검증합니다.

1. 정상 응답: Loading → Success 및 사진 데이터 일치
2. 네트워크 오류: Loading → Error 및 오류 메시지 일치
3. 오류 후 재시도: Error → Loading → Success

```sh
./gradlew :app:testDebugUnitTest
```

2026년 12월 14일 로컬 JVM 테스트를 실행하여 **총 4개 테스트가 통과**했습니다. 위 세 가지 ViewModel 테스트와 기존 `ExampleUnitTest` 1개를 포함하며, 실패·오류·생략은 0개입니다.

```sh
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

## 실행 화면

Pixel_8 에뮬레이터(API 37)에서 실제 이미지 표시, 스크롤, 로딩, 네트워크 오류와 복구 후 재시도를 확인했습니다. API 사진 목록 5,000개 중 상위 30개를 2열로 표시합니다.

| 정상 실행 | 스크롤 |
| --- | --- |
| ![정상 실행](docs/screenshots/01-app-success.png) | ![스크롤](docs/screenshots/02-app-scroll.png) |

| Loading | Error |
| --- | --- |
| ![Loading](docs/screenshots/07-app-loading.png) | ![Error](docs/screenshots/08-app-error.png) |

Wi-Fi를 끈 뒤 다시 요청하여 Error 화면을 확인했습니다. Wi-Fi 복구 직후의 첫 요청에는 DNS 오류가 남았으며, 연결 검증이 끝난 뒤 다시 요청해 Success로 복구되는 것을 확인했습니다.

[재시도 성공 화면](docs/screenshots/09-app-retry-success.png)

## 코드 및 테스트 결과 화면

- [Android Studio ViewModel 코드](docs/screenshots/04-code-viewmodel.jpg)
- [Android Studio Coil 코드](docs/screenshots/03-code-coil.jpg)
- [전체 테스트 4개 통과](docs/screenshots/05-tests-all.jpg)
- [ViewModel 테스트 3개 통과](docs/screenshots/06-tests-viewmodel.jpg)

## 실행 방법

1. Android Studio에서 이 저장소 폴더를 프로젝트로 엽니다.
2. Android SDK와 프로젝트에서 요구하는 JDK를 설정하고 Gradle 동기화를 실행합니다. `local.properties`는 각자의 환경에서 생성합니다.
3. 인터넷에 연결된 Android 에뮬레이터 또는 기기에서 `app`을 실행합니다.

## 제출 문서

[실행 화면, 핵심 코드와 테스트 결과를 정리한 제출용 DOCX](docs/Coroutine_이미지그리드_앱_제출보고서.docx)

실행 화면은 ADB로, 코드 화면은 Android Studio에서, 테스트 결과는 실제 Gradle HTML 보고서에서 캡처했습니다. 물리 Android 기기 실행과 개별 이미지 실패 drawable의 강제 유발 검증은 수행하지 않았습니다.
