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

PetApplication에서 Model과 View를 생성한 후 Controller의 생성자로 전달합니다. Controller는 사용자 입력과 타이머 이벤트를 처리하며, Model의 상태와 View의 애니메이션을 함께 갱신합니다.

드래그 및 화면 경계 계산은 PetMovementHandler로 분리하여 Controller의 책임을 줄였습니다.

## 6. Pet State Management

펫의 상태는 enum을 기반으로 한 유한 상태 머신(Finite State Machine)을 사용하여 관리합니다.

| State | Description | Duration |
|---|---|---|
| IDLE | 기본 상태 | 사용자 활동이 없으면 60초 후 수면 |
| TEMP_DANCE | 클릭에 의한 일시적 댄스 | 3초 |
| DANCE | 메뉴를 통한 지속적 댄스 | 다른 상태로 전환할 때까지 |
| SLEEP | 수면 상태 | 다른 상태로 전환할 때까지 |

```mermaid
stateDiagram-v2
    [*] --> IDLE
    IDLE --> TEMP_DANCE: Left Click
    TEMP_DANCE --> IDLE: After 3 seconds
    TEMP_DANCE --> TEMP_DANCE: Left Click
    IDLE --> SLEEP: 60 seconds of inactivity
    SLEEP --> TEMP_DANCE: Left Click
    IDLE --> DANCE: Dance Menu
    DANCE --> IDLE: Idle Menu
    DANCE --> SLEEP: Sleep Menu
    SLEEP --> IDLE: Idle Menu
```

위 다이어그램은 대표적인 상태 전환을 나타냅니다. 메뉴 선택 및 뽀모도로 상태 변경에 의한 추가적인 전환도 가능합니다.

TEMP_DANCE와 DANCE는 동일한 애니메이션을 사용하지만 지속 시간과 상태 전환 규칙이 다르므로 별도의 상태로 정의했습니다.

상태 전환 시 기존 타이머를 중지하고 새로운 상태에 필요한 타이머만 실행하여 이전 상태의 타이머가 현재 상태에 영향을 주는 것을 방지합니다.

## 7. Design Principles & Patterns

### Single Responsibility Principle (SRP)

각 클래스의 책임을 분리하여 코드의 유지보수성을 높였습니다.

- PetModel: 상태 데이터 관리
- PetView: 화면 표시
- PetController: 이벤트 및 상태 전환 제어
- PetMovementHandler: 위치 이동 및 좌표 계산

### Dependency Injection (DI)

PetApplication에서 객체를 생성하고 PetController의 생성자로 전달하는 생성자 주입 방식을 사용했습니다.

```java
PetModel model = new PetModel();
PetView view = new PetView();

PetController controller =
    new PetController(model, view);
```

이를 통해 객체 생성과 실제 제어 로직을 분리했습니다.

### Observer Pattern

뽀모도로 타이머와 데스크톱 펫의 상태 연동에 Listener 기반의 Observer 구조를 적용했습니다.

PetController는 TimerListener를 등록하고, 뽀모도로 타이머의 상태가 변경될 때 이벤트를 전달받습니다.

| Pomodoro State | Pet Action |
|---|---|
| IDLE | 기본 상태로 전환 |
| FOCUS | 기본 상태로 전환 |
| BREAK | 수면 상태로 전환 |
| PAUSED | 기존 상태 유지 |

펫이 타이머의 상태를 반복적으로 확인하는 Polling 방식 대신 이벤트 기반의 연동 방식을 사용했습니다.

### Callback

Runnable 인터페이스와 메서드 참조를 활용하여 클래스 간 결합도를 낮췄습니다.

```java
PetMovementHandler movement =
    new PetMovementHandler(
        view, this::resetIdleTimer
    );
```

PetMovementHandler는 Controller의 구체적인 동작을 직접 호출하지 않고 전달받은 콜백을 실행합니다.

## 8. Java Programming Concepts

프로젝트에 적용한 주요 Java 프로그래밍 개념은 다음과 같습니다.

| Concept | Implementation |
|---|---|
| Encapsulation | private 필드, getter 및 setter |
| Inheritance | JFrame, MouseAdapter 상속 |
| Polymorphism | Runnable 및 Listener 타입 활용 |
| Interface | Runnable, TimerListener |
| Overriding | 마우스 및 타이머 이벤트 메서드 재정의 |
| Anonymous Class | MouseAdapter, TimerListener 구현 |
| Lambda Expression | 이벤트 처리 및 타이머 콜백 |
| Method Reference | 메뉴 동작 및 콜백 연결 |
| Enum | 펫의 상태 정의 |
| Exception | 잘못된 실행 환경 및 리소스 오류 처리 |
| Thread | Swing Event Dispatch Thread |
| Event Handling | MouseListener, ActionListener |
| Dependency Injection | 생성자 주입 |

### Event Dispatch Thread (EDT)

Swing GUI 관련 작업을 EDT에서 처리하도록 구현했습니다.

```java
public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> createPet());
}
```

Controller에서도 GUI 관련 명령을 EDT에서 실행하도록 관리합니다.

또한 Thread.sleep()으로 GUI 이벤트 처리를 차단하는 대신 javax.swing.Timer를 활용하여 시간에 따른 상태 전환을 구현했습니다.

## 9. Getting Started

### Prerequisites

- JDK
- Eclipse IDE
- H2 Database JDBC Driver
- 프로젝트에서 사용하는 외부 라이브러리

### Installation & Execution

1. GitHub 저장소를 Clone하거나 ZIP 파일로 다운로드합니다.
2. Eclipse에서 DesktopPetProject를 Import합니다.
3. 프로젝트의 Java Build Path 및 외부 라이브러리 설정을 확인합니다.
4. 이미지 및 기타 리소스 파일이 올바른 경로에 있는지 확인합니다.
5. `pet.PetApplication.java`를 실행합니다.

```text
Run As → Java Application
```

## 10. How to Use

| Operation | Action |
|---|---|
| 펫 좌클릭 | 일시적 댄스 |
| 펫 드래그 | 위치 이동 |
| 펫 우클릭 | 기능 메뉴 표시 |
| 기본 | 기본 상태로 전환 |
| 댄스 | 지속적 댄스 |
| 휴식 | 수면 상태로 전환 |
| 뽀모도로 타이머 | 타이머 창 열기 |
| 러닝 미니게임 | 게임 창 열기 |
| 종료 | 데스크톱 펫 종료 |
| 게임 중 Space 키 | 캐릭터 점프 |

## 11. Future Improvements

- Controller의 타이머 관리 및 외부 모듈 연동 책임 세분화
- 펫 상태 전환 규칙 확장
- 캐릭터 및 애니메이션 커스터마이징
- 모듈 간 추가적인 상호작용
- 상태 전환 및 이벤트 처리에 대한 테스트 확대

## 12. Team Project

2026 Java Programming Team Project

- Desktop Pet Development
- Pomodoro Timer & Database Development
- Runner Game Development
- Module Integration

Ewha Womans University · 2026
