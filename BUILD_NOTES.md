# Build and verification notes

- SDK: `com.kieronquinn.smartspacer:sdk-plugin:1.1.2`
- minSdk 29, compileSdk 35, targetSdk 35.
- Smartspacer Target declaration uses the documented permission/action.
- `getSmartspaceTargets` reads only cached/local data; weather networking is isolated in WorkManager.
- The greeting and history card are separate `SmartspaceTarget` objects returned by the same provider.

Potential follow-up work before public distribution:
- Verify SDK imports and `Config` constructor against SDK 1.1.2 in Android Studio.
- Add a broadcast receiver or OEM-specific bridge for Bedtime Mode if the target phone exposes one.
- Expand the date-checked history source notes and add citations/URLs per fact.
- Add a permission rationale screen and an explicit fallback when no last-known location exists.
