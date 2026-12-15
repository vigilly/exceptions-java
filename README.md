# exceptions-java

Vigilly exceptions client for Java — a thin, branded wrapper around the MIT-licensed
[`sentry-java`](https://github.com/getsentry/sentry-java) SDK. It presets the transport to
Vigilly's [Observe](https://vigilly.dev) ingest endpoint and exposes a focused `dev.vigilly` API
for capturing exceptions and messages, recording breadcrumbs, and attaching context.

It is the Java sibling of `vigilly/exceptions-js`.

## Why a wrapper

The Sentry client SDKs are MIT-licensed and already speak the exact envelope protocol Vigilly's
ingest accepts. Rather than fork them, this library **depends on `io.sentry:sentry`** and:

- presets the **transport** so events go to Vigilly's ingest path, not Sentry's;
- exposes a small, branded `dev.vigilly.Vigilly` surface (init / capture / breadcrumbs / context);
- ships **errors only** — performance tracing, profiling, metrics and logs are out of scope
  (use the OSS OTLP/Prometheus/Datadog exporters Observe already accepts for those).

The `io.sentry` runtime dependency stays visible. Full white-labeling (a rebranded fork) is
possible later — MIT permits it — if required.

## Installation

Published to Maven Central as `dev.vigilly:exceptions-java`. Requires Java 17 or newer.

**Gradle (Kotlin DSL)**

<!-- x-release-please-start-version -->
```kotlin
dependencies {
    implementation("dev.vigilly:exceptions-java:0.1.0")
}
```
<!-- x-release-please-end -->

**Gradle (Groovy DSL)**

<!-- x-release-please-start-version -->
```groovy
dependencies {
    implementation 'dev.vigilly:exceptions-java:0.1.0'
}
```
<!-- x-release-please-end -->

**Maven**

<!-- x-release-please-start-version -->
```xml
<dependency>
  <groupId>dev.vigilly</groupId>
  <artifactId>exceptions-java</artifactId>
  <version>0.1.0</version>
</dependency>
```
<!-- x-release-please-end -->

## Quick start

Initialize once at startup. Copy the DSN, environment and service name from the service's
**Send data** panel in Vigilly Observe:

```java
import dev.vigilly.Vigilly;
import dev.vigilly.VigillyOptions;

Vigilly.init(new VigillyOptions("https://<publicKey>@vigilly.dev/<projectId>")
        .setEnvironment("production")
        // Routes this app's exceptions to its own component in Vigilly.
        .setTag("service.name", "checkout-api"));
```

Tags set on `VigillyOptions` are added to every event, whichever thread captures it.
Uncaught exceptions are reported automatically; caught ones are sent with
`Vigilly.captureException(e)`. Unlike the plain Sentry snippet, there is no traces sample rate:
this client sends errors only.

## Usage

```java
import dev.vigilly.Vigilly;
import dev.vigilly.VigillyLevel;

public class App {
    public static void main(String[] args) {
        Vigilly.init("https://<publicKey>@vigilly.dev/<projectId>");

        Vigilly.setTag("region", "eu-west-1");
        Vigilly.addBreadcrumb("starting work", "lifecycle");

        try {
            riskyWork();
        } catch (Exception e) {
            String eventId = Vigilly.captureException(e);
            System.out.println("reported as " + eventId);
        }

        Vigilly.captureMessage("checkpoint reached", VigillyLevel.INFO);

        // On shutdown, flush any buffered events.
        Vigilly.close();
    }
}
```

Or configure via `VigillyOptions`:

```java
import dev.vigilly.Vigilly;
import dev.vigilly.VigillyOptions;

Vigilly.init(new VigillyOptions("https://<publicKey>@vigilly.dev/<projectId>")
        .setEnvironment("production")
        .setRelease("app@1.4.2")
        .setTag("service.name", "checkout-api")
        .setDebug(false));
```

## DSN format

```
https://<publicKey>@vigilly.dev/<projectId>
```

- `<publicKey>` — the project's public key. It **identifies the service** at the ingest endpoint and
  is sent as DSN auth in the `X-Sentry-Auth` header.
- `vigilly.dev` — the Vigilly Observe ingest host, used as-is. The DSN host is the env host
  (`vigilly.dev` in prod, also `staging.vigilly.dev` / `local.vigilly.dev`) — **not** a per-service
  subdomain.
- `<projectId>` — present for Sentry-DSN-format compatibility. It is echoed into the ingest path but
  is not used to resolve the service (the public key is).

The underlying SDK would derive the ingest URL `https://vigilly.dev/api/<projectId>/envelope/`.
Vigilly's ingest lives one segment deeper, so this client rewrites every request — preserving the DSN
host as-is — to:

```
https://vigilly.dev/api/observe/<projectId>/envelope/
```

DSN public-key authentication (the `X-Sentry-Auth` header) is preserved unchanged.

## Supported surface

| Capability | Method |
| --- | --- |
| Initialize | `Vigilly.init(dsn)` / `Vigilly.init(VigillyOptions)` |
| Tags on every event | `VigillyOptions.setTag(k, v)` |
| Capture an exception | `Vigilly.captureException(Throwable)` |
| Capture a message | `Vigilly.captureMessage(String[, VigillyLevel])` |
| Breadcrumbs | `Vigilly.addBreadcrumb(message[, category])` |
| Tags / extras | `Vigilly.setTag(k, v)`, `Vigilly.setExtra(k, v)` |
| User context | `Vigilly.setUser(id, email, username)`, `Vigilly.clearUser()` |
| Flush / shutdown | `Vigilly.flush(timeoutMillis)`, `Vigilly.close()` |
| Status | `Vigilly.isEnabled()` |

**Out of scope:** performance tracing, profiling, metrics and logs. Use the OSS OTLP / Prometheus /
Datadog exporters (already accepted by Vigilly Observe) for those signals.

## Building

```bash
./gradlew build      # compile + test + jars
./gradlew test       # run unit tests only
```

Requires a JDK 17 or newer to run Gradle; the library is compiled to Java 17 bytecode.

## Releasing

Releases are cut by [release-please](https://github.com/googleapis/release-please) from
[Conventional Commits](https://www.conventionalcommits.org/) (`feat:`, `fix:`, `feat!:` …) on `main`:

1. Every push to `main` updates an open release PR that bumps `version.txt` (and the version in
   `Vigilly.java` and this README) and writes `CHANGELOG.md`.
2. Merging the release PR tags `vX.Y.Z`, creates the GitHub Release and runs the `publish`
   workflow, which builds, signs and publishes to Maven Central through the
   [Sonatype Central Portal](https://central.sonatype.com/). The version is downloadable from
   Maven Central 10–30 minutes later.

The publish workflow needs these repository secrets (Settings → Secrets and variables → Actions)
and fails with an explicit error if any is missing:

| Secret | Value |
| --- | --- |
| `CENTRAL_USERNAME` | Central Portal user token, "username" part (central.sonatype.com → View Account → Generate User Token) |
| `CENTRAL_PASSWORD` | Central Portal user token, "password" part |
| `MAVEN_GPG_PRIVATE_KEY` | ASCII-armored private signing key: `gpg --export-secret-keys --armor <keyId>` |
| `MAVEN_GPG_PASSPHRASE` | Passphrase of that key |

The key's public half must be on a public key server (e.g. `keys.openpgp.org`) so Maven Central can
verify the signatures. A failed publish can be retried from Actions → publish → Run workflow with
the release tag (e.g. `v0.1.0`); only existing GitHub Releases are accepted.

CI (`ci` workflow) builds on JDK 17 and 21 and rehearses the publication with a throwaway key on
every pull request.

## License & attribution

Released under the [MIT License](LICENSE).

This library wraps the MIT-licensed Sentry Java SDK (`io.sentry:sentry`). See [NOTICE](NOTICE) for
attribution. Vigilly is not affiliated with or endorsed by Sentry.
