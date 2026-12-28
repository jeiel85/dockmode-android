---
title: DockMode
description: Android 충전 거치대를 시계, 위젯, 사진 액자로 바꾸는 앱입니다.
---

<div class="page-shell">
  <section class="hero">
    <div class="hero-inner">
      <div class="topbar">
        <a class="brand" href="{{ '/' | relative_url }}">
          <img src="{{ '/assets/dockmode-icon-512.png' | relative_url }}" alt="">
          <span>DockMode</span>
        </a>
        <nav class="nav" aria-label="주요 링크">
          <a href="https://github.com/jeiel85/dockmode-android">GitHub</a>
          <a href="https://github.com/jeiel85/dockmode-android/releases">Release</a>
          <a href="{{ '/privacy/' | relative_url }}">Privacy</a>
        </nav>
      </div>

      <p class="eyebrow">Android dock clock</p>
      <h1>DockMode</h1>
      <p class="hero-copy">
        충전 거치대에 올려 둔 휴대전화와 태블릿을 시계, 위젯, 사진 액자로 바꿉니다.
        밤에는 붉고 어두운 화면이 됩니다. 인터넷에 연결하지 않습니다.
      </p>
      <div class="actions">
        <a class="button primary" href="https://github.com/jeiel85/dockmode-android/releases">릴리즈 보기</a>
        <a class="button" href="https://github.com/jeiel85/dockmode-android">소스 보기</a>
        <a class="button" href="{{ '/privacy/' | relative_url }}">개인정보 처리방침</a>
      </div>
    </div>
  </section>

  <section class="section compact" aria-label="핵심 특징">
    <div class="feature-grid">
      <div class="feature">
        <strong>시계 6종</strong>
        <p>볼드, 다이얼, 하늘, 플립, 세리프, 글자. 위아래로 밀어 바꿉니다.</p>
      </div>
      <div class="feature">
        <strong>위젯 8종</strong>
        <p>달력, 오늘 일정, 배터리, 달, 세계 시각 등을 두 칸에 놓습니다.</p>
      </div>
      <div class="feature">
        <strong>스크린세이버 모드</strong>
        <p>Android DreamService를 사용해 시스템 표준 충전 대기 화면 흐름에 맞춥니다.</p>
      </div>
      <div class="feature">
        <strong>로컬 우선 개인정보</strong>
        <p>광고, 분석, 로그인, 네트워크 권한 없이 필요한 데이터를 기기 안에서 처리합니다.</p>
      </div>
    </div>
  </section>

  <section class="section" aria-label="화면 미리보기">
    <h2>실제 화면</h2>
    <p class="lead">대기 화면을 좌우로 밀면 위젯, 사진, 시계가 차례로 나옵니다.</p>
    <div class="screens">
      <div>
        <div class="phone-pair">
          <img src="{{ '/screenshots/home.png' | relative_url }}" alt="DockMode 홈 화면">
        </div>
        <p class="shot-caption">홈: 시계와 색을 고르고 바로 시작합니다.</p>
      </div>
      <div class="wide-shots">
        <img src="{{ '/screenshots/clock-bold.png' | relative_url }}" alt="볼드 시계">
        <img src="{{ '/screenshots/clock-sky.png' | relative_url }}" alt="해 질 녘의 하늘 시계">
        <img src="{{ '/screenshots/widgets.png' | relative_url }}" alt="아날로그 시계와 달력 위젯">
        <img src="{{ '/screenshots/night.png' | relative_url }}" alt="붉은 야간 화면">
        <p class="shot-caption">볼드 시계, 하늘 시계, 위젯, 야간 화면.</p>
      </div>
    </div>
  </section>

  <section class="policy">
    <div class="section">
      <h2>권한은 작게, 화면은 분명하게</h2>
      <p class="lead">
        DockMode는 캘린더를 연결할 때만 <code>READ_CALENDAR</code> 권한을 요청합니다. 사진 권한은 쓰지 않고, 직접 고른 사진만
        읽습니다. 일정과 사진을 외부 서버로 보내지 않습니다. 네트워크 권한과 광고·분석 SDK가 없습니다.
      </p>
      <div class="actions">
        <a class="button primary" href="{{ '/privacy/' | relative_url }}">개인정보 처리방침 열기</a>
        <a class="button" href="https://github.com/jeiel85/dockmode-android/blob/main/play_store/listing/data-safety-form.md">Data Safety 초안</a>
      </div>
    </div>
  </section>

  <section class="section" aria-label="Play Store 준비 자료">
    <h2>Play Store 준비 자료</h2>
    <div class="asset-grid">
      <div class="asset">
        <img src="{{ '/assets/dockmode-icon-512.png' | relative_url }}" alt="DockMode 앱 아이콘">
        <strong>앱 아이콘</strong>
        <p><code>art/icon-512.png</code> · 512 x 512 PNG</p>
      </div>
      <div class="asset">
        <img src="{{ '/assets/dockmode-feature-graphic.png' | relative_url }}" alt="DockMode 피처 그래픽">
        <strong>피처 그래픽</strong>
        <p><code>play_store/graphics/feature-graphic-1024x500.png</code> · 1024 x 500 PNG</p>
      </div>
      <div class="asset">
        <img src="{{ '/screenshots/widgets.png' | relative_url }}" alt="DockMode Play Store 스크린샷 예시">
        <strong>스크린샷 세트</strong>
        <p><code>play_store/screenshots/</code> · 1919 x 1080 PNG 8장</p>
      </div>
    </div>
  </section>

  <section class="section" aria-label="문서 링크">
    <h2>문서</h2>
    <div class="doc-grid">
      <a class="doc-link" href="https://github.com/jeiel85/dockmode-android/blob/main/SPEC.md">
        제품 설계서
        <span>사용자 시나리오, 화면 정의, 성공 기준</span>
      </a>
      <a class="doc-link" href="https://github.com/jeiel85/dockmode-android/blob/main/TECH_SPEC.md">
        기술 설계서
        <span>Kotlin, Compose, Calendar Provider, DreamService 구조</span>
      </a>
      <a class="doc-link" href="https://github.com/jeiel85/dockmode-android/blob/main/RELEASE.md">
        릴리즈 절차
        <span>빌드, 서명, GitHub Release, Play Store 체크리스트</span>
      </a>
    </div>
  </section>

  <footer>
    DockMode는 Apple StandBy 화면을 복제하지 않고, Android 정책과 네이티브 API를 기준으로 만든 독립 앱입니다.
  </footer>
</div>
