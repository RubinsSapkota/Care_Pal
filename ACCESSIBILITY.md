# Accessibility

CarePal is designed with disabled users in mind. This document describes the accessibility features and conventions used in the app.

## Touch targets

- **Minimum size:** Interactive elements (buttons, icon buttons, FABs) use a minimum touch target of **48×48 dp** so they are easy to tap for users with motor or dexterity limitations.
- Applied via `Modifier.minimumTouchTarget()` from `ui/theme/Accessibility.kt` on:
  - All back and navigation icon buttons
  - FABs (add appointment/medication, refresh news, centre map “my location”)
  - Water intake add/remove buttons
  - Delete and settings actions
  - Emergency FAB (with a larger visible size for quick access)

## Screen readers

- **Content descriptions:** Buttons and icons have clear, action-oriented `contentDescription`s (e.g. “Remove one glass of water”, “Refresh medical news”, “Delete appointment”).
- **Headings:** Section titles use `Modifier.accessibilityHeading()` so users can jump by headings (e.g. “Welcome back”, “Today’s summary”, “Water intake”).
- **Emergency FAB:** Has a full description including “Double tap to open options. Drag to move.” so behaviour is understandable without sight.

## Text-to-Speech (TTS)

- **Settings → Accessibility → Read aloud:** When enabled, the app can speak:
  - **Home:** A short summary when you open the home screen (e.g. “Hi [name]. Upcoming medicine: Paracetamol 500mg at 8:00. Next appointment: Dr Smith on Friday at 10 am.”).
  - **Emergency dialog:** When you open the emergency call dialog, it reads the options (“Call emergency services 000, or call [contact name]”).
- Uses the system default language and voice. Turn on or off in **Profile → Settings (Accessibility)**.

## Voice commands

- **Settings → Accessibility → Voice commands:** When enabled, you can say:
  - **“Add medicine”** → opens Add medicine screen.
  - **“When is my next appointment?”** / **“Next appointment”** → opens Appointments.
  - **“Call emergency”** → use the emergency FAB on screen to place the call.
  - **“Find hospital”** / **“Find nearby hospital”** → opens Medical Centres map.
- Tap **“Try voice command”** in Accessibility settings to use the microphone. The app uses Android’s SpeechRecognizer (no cloud required for recognition).
- **Permission:** Microphone (RECORD_AUDIO) is used only for voice commands.

## High contrast mode

- **Settings → Accessibility → High contrast:** When on, the app uses a high-contrast color scheme (strong borders, clearer text on background) for easier viewing. Works in both light and dark (system) theme.

## Adjustable font size

- **Settings → Accessibility → Text size:** Choose **Small**, **Medium**, **Large**, or **Extra large**. The choice is saved and applied across the app (stored in SharedPreferences).

## Typography

- Body text uses slightly increased line height for readability.
- In addition to the in-app text size (Small / Medium / Large / Extra large), the app respects system font scaling where applicable.

## Emergency access

- The emergency call FAB is larger (64 dp), easy to locate, and has explicit semantics for “Emergency call” and for the actions in the dialog (e.g. “Call emergency services (000)”, “Call [contact name]”).

## RTL and layout

- The app supports RTL (`android:supportsRtl="true"` in the manifest) for right-to-left languages.

## For developers

- Use `minimumTouchTarget()` on every `IconButton`, `FilledIconButton`, `FloatingActionButton`, and other small controls.
- Prefer `accessibilityHeading()` for section titles and screen titles.
- Always set a meaningful `contentDescription` on icons that represent actions; use `contentDescription = null` only for purely decorative icons or when the parent already provides the semantics (e.g. FAB with a single icon).
