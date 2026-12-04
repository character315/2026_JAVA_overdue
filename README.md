# 2026_JAVA_overdue'

# Desktop Pet – Study & Break Companion

Java Swing을 기반으로 데스크톱 펫, 뽀모도로 타이머, 러닝 미니게임을 결합한 데스크톱 애플리케이션입니다.

장시간 컴퓨터를 사용하는 학생들이 집중 시간과 휴식 시간을 효율적으로 관리하고, 캐릭터와의 상호작용 및 미니게임을 통해 학습 중 적절한 휴식을 취할 수 있도록 개발했습니다.

## 1. Project Overview

본 프로젝트는 다음 세 가지 기능으로 구성됩니다.

- **Desktop Pet**: 바탕화면에서 사용자와 상호작용하는 캐릭터
- **Pomodoro Timer**: 집중 및 휴식 시간 관리, 학습 기록 저장
- **Runner Game**: 장애물 회피 및 코인 수집 방식의 러닝 미니게임

각 기능을 독립적인 모듈로 구성하고, 데스크톱 펫의 우클릭 메뉴를 통해 다른 기능에 접근할 수 있도록 통합했습니다.

## 2. Main Features

### Desktop Pet

- 투명한 배경의 GIF 캐릭터 표시
- 마우스 클릭을 통한 캐릭터 상호작용
- 드래그를 통한 캐릭터 위치 이동
- 화면 경계 및 멀티 모니터 처리
- 우클릭 메뉴를 통한 상태 변경
- 일정 시간 동안 사용자 활동이 없을 경우 자동 수면
- 뽀모도로 타이머의 상태에 따른 캐릭터 애니메이션 변경
- 뽀모도로 타이머 및 러닝 미니게임 실행

### Pomodoro Timer

- 집중 시간 및 휴식 시간 설정
- 타이머 시작, 일시정지, 재개 및 초기화
- 집중 및 휴식 상태 전환
- H2 Database를 활용한 학습 기록 관리
- Listener를 활용한 데스크톱 펫 상태 연동

### Runner Game

- Space 키를 이용한 캐릭터 점프
- 장애물 회피
- 코인 수집 및 점수 획득
- 충돌 감지 및 게임 종료
- 최종 점수 표시

## 3. Development Environment

| Category | Technology |
|---|---|
| Language | Java |
| GUI | Java Swing, AWT |
| Database | H2 Database |
| IDE | Eclipse |
| Version Control | Git, GitHub |
| Architecture | MVC |
| Design Pattern | Observer Pattern |
| State Management | Finite State Machine (FSM) |

## 4. Project Structure

통합 프로젝트의 주요 패키지 및 클래스 구성은 다음과 같습니다.

```text
DesktopPetProject/
├── src/
│   ├── pet/
│   │   ├── PetApplication.java
│   │   ├── PetController.java
│   │   ├── PetModel.java
│   │   ├── PetState.java
│   │   ├── PetView.java
│   │   └── PetMovementHandler.java
│   │
│   ├── Pomodoro/
│   │   ├── DatabaseManager.java
│   │   ├── PomodoroTimer.java
│   │   ├── TimerFrame.java
│   │   └── TimerListener.java
│   │
│   ├── game/
│   │   ├── MyFrame.java
│   │   ├── GameController.java
│   │   ├── GameManager.java
│   │   ├── GamePanel.java
│   │   ├── Dog.java
│   │   ├── Coin.java
│   │   └── Obstacle.java
│   │
│   ├── Music/
│   ├── img/
│   └── images/
│
└── lib/
```

## 5. Software Architecture

### MVC Architecture

데스크톱 펫은 상태 데이터, 화면 표시, 이벤트 처리의 책임을 분리하기 위해 MVC 구조를 기반으로 설계했습니다.

| Class | Responsibility |
|---|---|
| PetApplication | 프로그램 실행 및 객체 생성 |
| PetModel | 현재 펫 상태 저장 및 관리 |
| PetState | 펫의 상태 종류 정의 |
| PetView | GUI, 이미지 및 메뉴 구성 |
| PetController | 상태 전환, 타이머, 이벤트 및 외부 모듈 연동 |
| PetMovementHandler | 마우스 드래그 및 화면 좌표 처리 |

```mermaid
flowchart TD
    A[PetApplication] --> M[PetModel]
    A --> V[PetView]
    A --> C[PetController]

    U[User Input] --> C
    C -->|Update State| M
    C -->|Update Animation| V
    C --> H[PetMovementHandler]
    H -->|Move Window| V
    H -->|Activity Callback| C

    P[PomodoroTimer] -->|TimerListener| C
    C -->|Open| T[TimerFrame]
    C -->|Open| G[MyFrame]
```

PetApplication에서 Model
