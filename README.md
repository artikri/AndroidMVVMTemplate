# UserDirectory

Small Android lifecycle-debugging exercise. The original baseline deliberately crashed when refresh completed after the list view was destroyed; it was not an upstream defect. The current version contains only fix 1 (candidate A): a nullable-binding guard prevents that crash, but completion/publication is skipped while the list view is absent. Refresh ownership and retained loading/error state have not been fixed in this version.

## Setup

Open this directory in Android Studio. Use JDK 17 and install Android SDK 34. Run `./gradlew :app:assembleDebug`, then launch the app on an emulator or device (Android 6.0/API 23 or newer).

Toolchain: Android Gradle Plugin 8.2.2, Gradle 8.5, Kotlin 1.9.22, Java 17, compile/target SDK 34, min SDK 23. Dependencies: Core KTX 1.12.0, AppCompat 1.6.1, Fragment KTX 1.6.2, RecyclerView 1.3.2, Lifecycle 2.6.2, coroutines 1.7.3, Retrofit and Gson converter 2.9.0. UI uses XML layouts and View Binding, with one Activity and two Fragments.

## API

Requests use the real HTTPS `GET https://jsonplaceholder.typicode.com/users` endpoint. Details display the selected user's name and email without another request. Every successful response is followed by a cancellable 5-second processing delay. No mock responses, API keys, or credentials are used.

JSONPlaceholder provides synthetic sample data: [provider documentation](https://jsonplaceholder.typicode.com/), [source and MIT software license](https://github.com/typicode/jsonplaceholder). Its software license does not guarantee hosted-service availability or unlimited access. Check endpoint connectivity before recording.

## Manual checks for fix 1

1. Launch and wait for users to load. Confirm status shows a completed refresh ID. Open a row and use Back to return; the list view is recreated from cached data.
2. Tap Refresh, then immediately tap a cached row. Stay on details for more than five seconds after the HTTP response. Expect no crash. Logcat should show `onDestroyView` followed by operation completion, but no publication for that operation. Return: the last completed ID and list order should remain from the earlier successful publication. This demonstrates the still-unfixed result-publication issue.
3. Relaunch, wait for initial loading, then refresh without navigating. Confirm another completion/publication and updated refresh ID.
4. Disable network connectivity, refresh, and confirm an error appears and the cached list remains. Restore connectivity and retry. If testing on an emulator, disable both Wi-Fi and mobile data. Restore the original connectivity settings afterward.
5. Refresh, visit details, and return before processing completes without refreshing again. The original operation may publish once a view exists again; loading state is still view-local in this version.

Filter Android Studio Logcat by `tag:UserDirectory`, or use `adb logcat -s UserDirectory:D AndroidRuntime:E`. Logs distinguish HTTP start/response, logical completion/cancellation, publication IDs, and lifecycle transitions. Elapsed times are observed with `SystemClock.elapsedRealtime()`.

Verification is manual; no automated tests are included. This is the first incremental fix, not the final solution.

## Historical baseline verification (2026-12-06)

- `./gradlew :app:assembleDebug :app:lintDebug` succeeded. Lint reports warnings, including the deliberately selected older SDK/dependency baseline; it reports no errors.
- Installed and launched on `emulator-5554`. The initial real HTTP request returned 10 users, completed in 6479 ms including processing, and published refresh ID 1.
- Opened details and returned with system Back: the same list Fragment recreated its view and displayed its cached users.
- Refreshed without navigating: ID 2 completed and published in 5254 ms.
- Refreshed and immediately opened details: the list view was destroyed; ID 3 completed in 5154 ms, then threw the intended binding `NullPointerException` before publication. The list Fragment was not destroyed before completion.
- Relaunched, loaded users, disabled Wi-Fi/mobile data, and refreshed: the request failed with `UnknownHostException`; the UI showed the error, retained all 10 cached users and last completed ID, and re-enabled Refresh. Restored both original connectivity settings and retried: the real request completed and published successfully.

These elapsed times are individual observations, not benchmarks. Rotation and overlapping-refresh behavior have not been runtime-verified.

## Fix 1 verification (2026-12-06)

- `./gradlew :app:assembleDebug` succeeded; installed on `emulator-5554`.
- Initial loading published operation 1.
- Refresh operation 2 completed in 5202 ms while details was open, after list `onDestroyView`. A skipped-completion diagnostic confirmed the guarded return, with no publication or binding exception. Back displayed completed ID 1. The current guard returns silently; compare completion and publication logs to observe the result loss.
- Refreshing while remaining on the list completed and published operation 3 in 5176 ms.
- Only `UserListFragment.kt` changed in application code. The guard reads the current binding after suspension and does not capture an old view across the fetch.

## License

Original UserDirectory code is MIT licensed; see `LICENSE`. Filenames follow the reference Android-MVVM-Boilerplate-Hilt project; the implementation here is purpose-built for this exercise.
