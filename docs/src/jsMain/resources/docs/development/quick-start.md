---
sidebar_position: 1
---

# Development quick start

## Requirements

- JDK 21 or newer; the Gradle wrapper is checked in (9.4.1).
- Node and npm are downloaded and driven by the Kotlin Gradle plugin — there is no `npm install` step
  to remember, and `kotlin.js.yarn=false` keeps npm as the package manager.
- Chromium is downloaded by Playwright the first time a browser test runs.

## Build, test, publish

```bash
./gradlew build                         # compile, Detekt, browser tests
./gradlew :ktjs-dockview:jsBrowserTest          # the wrapper's browser tests only
./gradlew :demo:e2eTest                 # Playwright against the bundled demo page
./gradlew :docs:docusaurusBuild         # this documentation site
./gradlew pagesSite                     # documentation at /, demo at /demo/, Dokka at /api/
```

`build` does not run the demo's end-to-end suite or assemble the Pages site: both need a browser and
are part of CI as separate steps.

## Develop

```bash
./gradlew :docs:docusaurusStart          # dev server for this site
./gradlew :demo:jsBrowserDevelopmentRun  # dev server for the demo page
```

Docusaurus watches the site directory, so Markdown edits reload; Kotlin changes need
`./gradlew :docs:docusaurusSite` first, because the site imports the compiled module.

### When the demo dev server fails

`jsBrowserDevelopmentRun` runs webpack as an external process. When that process exits with a
non-zero code, the Kotlin Gradle plugin can only report `Error occurred. See log for details.`:
whatever webpack printed was forwarded as progress lines, and the default console erases the progress
area when the task ends. Rerun with a plain console to keep them:

```bash
./gradlew :demo:jsBrowserDevelopmentRun --console=plain
```

If the plain console stays empty too, run the command Gradle runs and read its stderr directly; the
generated package is under `build/js/packages/<module>-demo`:

```bash
cd build/js/packages/ktjs-dockview-demo
node ../../node_modules/webpack/bin/webpack.js serve --config webpack.config.js
```

For any suspicious startup failure, try a fresh daemon before anything else: `./gradlew --stop`, then
rerun. A long-lived daemon carries stale state from the previous build.

## Where things live

| Path | Contents |
| --- | --- |
| `package.json` | the only place npm versions are declared (Dependabot maintains it) |
| `wrapper-revisions.properties` | per-module `-kt.N` revision |
| `ktjs-dockview/src/jsMain/kotlin` | the wrapper declarations |
| `ktjs-dockview/src/jsTest/kotlin` | browser tests for them |
| `demo/src/jsMain` | the demo page, its pages and its Kotlin entry point |
| `docs/src/jsMain/kotlin` | the site configuration and sidebars |
| `docs/src/jsMain/resources` | Markdown pages under `docs/user-guide` and `docs/development`, the MDX landing page, CSS, translations |
| `docs/development/` | the project's own coverage and technical-decision notes |

## The lock file

npm dependencies are resolved once for the whole workspace and pinned in
`kotlin-js-store/package-lock.json`. After adding or upgrading an npm dependency — or changing a
module's version — regenerate it against the official registry (CI has no mirror):

```bash
./gradlew --stop
$env:npm_config_registry='https://registry.npmjs.org'
./gradlew kotlinUpgradePackageLock
```

CI verifies the committed file, so a forgotten regeneration fails the build rather than drifting.
