# Shared UID A/B test

Both APKs use the same `android:sharedUserId` and are built in one Gradle invocation, so they receive the same debug signing certificate.

## First test
1. Install both APKs.
2. Open each app and confirm the displayed UID is identical and the package list contains both `com.personal.abuid.a` and `com.personal.abuid.b`.
3. Start the heartbeat in B and leave it running.
4. Add only `com.personal.abuid.a` to AppList Hider's hidden list.
5. Check whether B remains visible in the launcher, opens, and continues logging `AbUidProbeB` heartbeat messages.

Do not use production apps with shared UIDs for this test.
