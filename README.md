# Notes

A small Android app for creating notes with image attachments.
Originally built with XML layouts and SQLite, then modernized using
ArchItera-generated tickets and Codex.

<details open>
<summary><strong>After refactoring</strong></summary>

### What changed

- Migrated the notes list and editor to Jetpack Compose.
- Integrated the existing zoomable image viewer into Compose.
- Moved SQLite access behind a repository interface.
- Introduced ViewModels for screen state and background operations.
- Updated the build toolchain and Android SDK configuration.
- Added edge-to-edge layouts and refreshed the UI.
- Replaced attachment indicators with image thumbnails.
- Added automatic saving when leaving the editor.
- Configured Spotless for Kotlin formatting.

The existing SQLite schema was retained.

### How it was done

[ArchItera](https://github.com/ElenaIbr/architera) analyzed the repository
and generated modernization plans and tickets. These tickets were
passed to Codex in Android Studio.

Codex investigated implementation details, resolved gaps in the tickets,
and implemented the changes. For the Compose migration, it also used
an Android Studio migration skill provided by Google.

I reviewed the results, tested the app, and made small UI adjustments.
Further changes—including autosave, image thumbnails, and small UI improvements.

### Verification

Builds, unit tests, and instrumented tests were run during the migration.
Individual stages also included emulator checks for note operations,
navigation, and attachments.

<img width="180" alt="Notes after refactoring" src="https://github.com/user-attachments/assets/bf2f98dc-5d41-41e6-9ce1-0e998574efdb" />

</details>

<details>
<summary><strong>Initial version · 2022</strong></summary>

The original app used XML layouts, Activities, a RecyclerView adapter,
and direct SQLite access.

It supported creating, editing, searching, deleting, and sharing notes,
as well as attaching and viewing images.

[Original release and APK](https://github.com/ElenaIbr/Notes/releases/tag/Notes)

<h3>Before</h3>

<p>
  <img width="160" alt="Original notes list" src="https://user-images.githubusercontent.com/87421176/161433349-e8004b0a-0ff1-4a0e-aa53-e1cef633ba43.png">
  <img width="160" alt="Original note editor" src="https://user-images.githubusercontent.com/87421176/161433352-846808a6-9975-431e-87d1-879427f66b3b.png">
</p>

<p>
  <img width="160" alt="Original attachment screen" src="https://user-images.githubusercontent.com/87421176/161433355-5034941d-f876-4607-b057-0119f1a60cfb.png">
  <img width="160" alt="Original delete dialog" src="https://user-images.githubusercontent.com/87421176/161433358-4cedefee-7045-452b-b85c-0c96a4fe608a.png">
</p>

</details>
