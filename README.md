# UserDirectory

Small Android lifecycle-debugging exercise. The original baseline deliberately crashed when refresh completed after the list view was destroyed; it was not an upstream defect. The current version contains incremental fixes 1–3: the ViewModel owns refresh and retains the last successful result/ID, loading status, and errors. The Fragment observes state with its view lifecycle, so returning from details or rotating displays the current state without accessing a destroyed view.

## Setup

Open this directory in Android Studio. Use JDK 17 and install Android SDK 34. Run `./gradlew :app:assembleDebug`, then launch the app on an emulator or device (Android 6.0/API 23 or newer).

Toolchain: Android Gradle Plugin 8.2.2, Gradle 8.5, Kotlin 1.9.22, Java 17, compile/target SDK 34, min SDK 23. Dependencies: Core KTX 1.12.0, AppCompat 1.6.1, Fragment KTX 1.6.2, RecyclerView 1.3.2, Lifecycle 2.6.2, coroutines 1.7.3, Retrofit and Gson converter 2.9.0. UI uses XML layouts and View Binding, with one Activity and two Fragments.

## API

Requests use the real HTTPS `GET https://jsonplaceholder.typicode.com/users` endpoint. Details display the selected user's name and email without another request. Every successful response is followed by a cancellable 5-second processing delay and random presentation-order shuffling, preserving all user IDs and field values. No mock responses, API keys, or credentials are used.

JSONPlaceholder provides synthetic sample data: [provider documentation](https://jsonplaceholder.typicode.com/), [source and MIT software license](https://github.com/typicode/jsonplaceholder). Its software license does not guarantee hosted-service availability or unlimited access. Check endpoint connectivity before recording.

## Refresh ownership and state

- `UserListViewModel` starts initial loading once and runs refresh in `viewModelScope`. Temporary view destruction and configuration changes retain its work and state; clearing the ViewModel cancels work.
- A single `UiState` holds the last successful result, loading status, and error. Loading and error transitions preserve cached users and the completed ID. Refresh calls are main-thread-only and ignored while loading.
- `UserListFragment` observes using `viewLifecycleOwner`, renders the whole state, and forwards Refresh taps to the ViewModel. It still clears its binding and RecyclerView adapter in `onDestroyView`. No refresh coroutine holds a binding or renders completion directly.
- Expected network failures are stored in state; cancellation is rethrown. Results and state are in memory, not persisted across process death or permanent screen removal.

## Manual checks for fixes 1–3

1. Launch and wait for users to load. Confirm status shows a completed refresh ID. Open a row and use Back to return; the list view is recreated from cached data.
2. Tap Refresh, then immediately tap a cached row. Stay on details for more than five seconds after the HTTP response. Expect no crash. Logcat should show `onDestroyView` followed by operation completion and exactly one publication for that operation. Return: the new completed ID and shuffled result should appear. A shuffle may occasionally repeat an order, so use the publication ID as definitive evidence.
3. Relaunch, wait for initial loading, then refresh without navigating. Confirm another completion/publication and updated refresh ID.
4. Disable network connectivity, refresh, and confirm an error appears while cached users and the last successful ID remain. Visit details and return: the error should remain. Restore connectivity, wait for the connection, and tap Refresh to retry; restoring connectivity alone does not automatically retry. If testing on an emulator, disable both Wi-Fi and mobile data, then restore their original settings afterward.
5. Refresh, visit details, and return before processing completes. Expect Loading with the last successful ID and Refresh disabled; the original operation then completes and updates the screen.
6. Rotate during refresh. Expect the pending operation and loading state to survive, with one completion/publication and no new initial load caused by rotation.
7. Permanently remove/finish the screen during refresh. Expect cancellation when its ViewModel clears, without publishing the cancelled result or reporting cancellation as a network error. Merely backgrounding the app does not necessarily clear the ViewModel.

Filter Android Studio Logcat by `tag:UserDirectory`, or use `adb logcat -s UserDirectory:D AndroidRuntime:E`. Logs distinguish HTTP start/response, logical completion/cancellation, publication IDs, and lifecycle transitions. Elapsed times are observed with `SystemClock.elapsedRealtime()`.

Verification is manual; no automated tests are included. The historical baseline and earlier incremental checks are retained below for comparison.

## Historical baseline verification (2026-12-06)

- `./gradlew :app:assembleDebug :app:lintDebug` succeeded. Lint reports warnings, including the deliberately selected older SDK/dependency baseline; it reports no errors.
- Installed and launched on `emulator-5554`. The initial real HTTP request returned 10 users, completed in 6479 ms including processing, and published refresh ID 1.
- Opened details and returned with system Back: the same list Fragment recreated its view and displayed its cached users.
- Refreshed without navigating: ID 2 completed and published in 5254 ms.
- Refreshed and immediately opened details: the list view was destroyed; ID 3 completed in 5154 ms, then threw the intended binding `NullPointerException` before publication. The list Fragment was not destroyed before completion.
- Relaunched, loaded users, disabled Wi-Fi/mobile data, and refreshed: the request failed with `UnknownHostException`; the UI showed the error, retained all 10 cached users and last completed ID, and re-enabled Refresh. Restored both original connectivity settings and retried: the real request completed and published successfully.

These elapsed times are individual observations, not benchmarks. Rotation and overlapping-refresh behavior have not been runtime-verified.

## Historical fix 1 verification (2026-12-06)

- `./gradlew :app:assembleDebug` succeeded; installed on `emulator-5554`.
- Initial loading published operation 1.
- Refresh operation 2 completed in 5202 ms while details was open, after list `onDestroyView`. A skipped-completion diagnostic confirmed the guarded return, with no publication or binding exception. Back displayed completed ID 1. This demonstrated the publication loss that fix 2 now addresses.
- Refreshing while remaining on the list completed and published operation 3 in 5176 ms.
- Only `UserListFragment.kt` changed in application code. The guard reads the current binding after suspension and does not capture an old view across the fetch.

## Historical fix 2 verification (2026-12-06)

- `./gradlew :app:assembleDebug` succeeded; installed on `emulator-5554`.
- Operation 3 completed in 5158 ms and published once after list `onDestroyView`, while details remained visible. There was no binding exception. Back displayed completed ID 3 and the newly published shuffled order.
- Normal refresh while remaining on the list completed and published operation 4 in 5163 ms; status displayed completed ID 4 and Refresh was enabled.
- Only `UserListFragment.kt` changed in application code at this stage: publication preceded the binding guard. Loading/error retention and Fragment-scope cancellation during rotation remained pending until fix 3.

## Fix 3 verification (2026-12-06)

- `./gradlew :app:assembleDebug :app:lintDebug` succeeded; installed on `emulator-5554`.
- Returned to the list before operation 2 completed: Loading retained completed ID 1, Refresh was disabled, and operation 2 subsequently completed and published once.
- Rotated during operation 3: the Fragment was recreated, Loading retained ID 2, and the same operation completed and published once without restarting initial loading.
- Successful operations also published while the list view was absent; operation 4 completed after list `onDestroyView` and was delivered on return without a crash.
- Offline operation 8 failed with `UnknownHostException`; cached users and completed ID 7 remained. The error survived visiting details and returning. After restoring connectivity, manual retry operation 9 completed and published successfully, displaying ID 9.
- Permanently replaced the task during operation 10's post-response delay: its ViewModel cleared and the operation was cancelled without publication or a network error. The replacement ViewModel loaded and published operation 11.
- Restored the original connectivity and rotation settings. Only `UserListViewModel.kt` and `UserListFragment.kt` changed in application code. The API, delay, shuffle, and navigation behavior remain intact. Error arrival specifically while the view was absent was not separately induced; retention across view recreation was verified.

## License

Original UserDirectory code is MIT licensed; see `LICENSE`. Filenames follow the reference Android-MVVM-Boilerplate-Hilt project; the implementation here is purpose-built for this exercise.
