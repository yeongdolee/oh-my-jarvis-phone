# Voice session title device QA

Checked: 2026-12-07

No Android target was available for the requested live voice and session-list checks:

- `adb devices -l` exited 0 and printed only `List of devices attached`; no physical device was listed.
- `emulator -list-avds` exited 0 and returned no AVDs.

The new-session “안녕” flow, same-topic follow-up, topic-change follow-up, opening existing `test1` and legacy “음성 세션” rows, and the continued-session title behavior were not run. The session-list title and date/time subtitle were not visually checked. No device action log or screenshot could be captured without a connected device or AVD. These UI scenarios remain unverified; unit-test and build results are separate evidence.
