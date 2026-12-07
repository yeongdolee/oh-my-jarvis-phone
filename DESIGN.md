# OMJ Phone Design System

## 1. Atmosphere & Identity

OMJ Phone is a direct, quiet voice-assistant tool. Existing onboarding uses a soft
light surface over the project's established gradient, with short form labels and
one clear action. Setup screens explain the next step without promotional copy.

## 2. Color

The onboarding colors reuse `ui/theme/Color.kt`; the rest of the app uses its
Material 3 scheme from `ui/theme/Theme.kt`.

| Role | Existing token | Value | Use |
|---|---|---|---|
| Gradient start | `OnboardingGradientStart` | `#F8FAFC` | Setup screen background |
| Gradient middle | `OnboardingGradientMid` | `#4F46E5` | Existing onboarding background |
| Gradient end | `OnboardingGradientEnd` | `#E0F2FE` | Setup screen background |
| Form surface | `OnboardingSurface` | `#FFFFFF` | Input group surface |
| Border | `OnboardingBorder` | `#E2E8F0` | Neutral form separation |
| Primary text | `OnboardingTextPrimary` | `#0F172A` | Setup title and body |
| Secondary text | `OnboardingTextSecondary` | `#475569` | Hints and descriptions |
| Main app primary | `OpenClawOrange` | `#FF5722` | Existing Material 3 primary action |
| Error | `OpenClawError` | `#D32F2F` | Existing Material 3 errors |

Do not add a new color for the Hermes form; use these tokens and Material 3 roles.

## 3. Typography

Use `MaterialTheme.typography`. `Theme.kt` maps the app roles to Android's system
sans-serif through `Manrope`; setup labels and descriptions use the existing body
and label roles. No additional font family is introduced.

## 4. Spacing & Layout

Use a 4 dp base scale: 8 dp for compact gaps, 16 dp for standard form spacing,
and 24 dp for screen insets and section gaps.

Layout: First-run form - a vertical stack of title, host, port, API key, TLS,
status and one action; scroll owner: the single content `Column`; anti-patterns:
nested vertical scrolling, fixed-height content, horizontal overflow.

The form follows the existing onboarding screen's single-column structure. Inputs
remain visible and scrollable above the keyboard.

## 5. Components

### Hermes first-run form
- **Structure**: title and description, four labeled connection controls, status,
  one full-width Test Connection button.
- **Variants**: initial, validation error, testing, connection error, success.
- **Spacing**: 8/16/24 dp from Section 4.
- **States**: values persist through validation and network failure; the action is
  disabled while testing; success stores the returned model and opens Main.
- **Accessibility**: visible labels, password transformation for the API key,
  numeric keyboard for port, system focus behavior, full-width touch action.
- **Motion**: no custom motion; use Material 3 state feedback.
- **Layout**: stack; the content `Column` is the only scroll owner.

### Form controls
- Use Material 3 `OutlinedTextField`, `Switch`, and `Button`; do not create
  one-off replacement controls.
- The API key label names Bearer authentication; the TLS switch starts off.

### Conversation list — session titles
- **Primary action**: open a conversation.
- **Information order**: session title, date/time, backend type.
- **Required content**: title and existing date/time/backend metadata.
- **Left out**: no generation spinner, status badge, or new row control.
- **Layout**: one `LazyColumn` below the `TopAppBar`; each row keeps its
  existing `Card` and `Column`, with the title above date/time and backend
  metadata. The list remains the only vertical scroll owner.
- **States**:

| State | User sees | Request / write | Must not show or run | Leaves by |
|---|---|---|---|---|
| Existing session opened, no new exchange | Its stored title and date/time | None | Any automatic title request or write | User continues the conversation |
| User message awaiting reply | Its current title and date/time | The normal conversation request only | A title request before an assistant reply | Assistant reply or conversation error |
| Assistant reply persisted | Its current title and date/time | One title request to the enabled Hermes Primary, without a chat session id | OpenClaw/Gateway title requests or a visible loading state | Valid title, same-topic result, or failure |
| Same topic, unclear topic, failed/blank/invalid title | Existing title and date/time | No title write | Empty title or changed title | Next exchange |
| Clear topic change with valid title | New Korean title and the same date/time | Conditional update only if the stored title still matches the request snapshot | Emoji, over-20-codepoint title, or overwriting a newer/manual title | Next exchange |

## 6. Motion & Interaction

Use Material 3 press, focus, disabled, and progress states. Do not add entrance
animation or motion that delays testing.

## 7. Depth & Surface

Keep the existing onboarding gradient and one light form surface. Use the
existing neutral border token; add no card nesting, accent edge, or new shadow.

## 8. Accessibility Constraints & Accepted Debt

Labels remain visible while editing, host and key text wrap or scroll without
clipping, and the form scrolls when the keyboard is open. The primary action
stays full width and has a loading state. No accessibility debt is accepted.

## 9. Ideal State & Gap Ledger

- **Persona and journey**: a first-time OMJ Phone user connects the phone to a
  Hermes API server on the local network, then starts using the main screen.
- **Ideal state**: the first screen asks only for the Hermes host, port, Bearer
  key, and TLS; a failed request leaves values intact; HTTP 200 plus the model
  name saves Hermes as Primary and opens Main.

| ID | Screen / state | Gap | Evidence | Fix | Proof | Status |
|---|---|---|---|---|---|---|
| G1 | First run / success and HTTP 401 | No device or AVD is available for real-screen capture in this workspace. | Environment has no device, AVD, or installed system image. | No code workaround; keep the surface result explicitly unverified. | Run the real first-use flow when a device is available. | Unverified |
