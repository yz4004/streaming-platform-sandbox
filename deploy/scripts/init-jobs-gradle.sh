#!/usr/bin/env bash
set -euo pipefail

# run from repo root
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$ROOT_DIR"

# sanity check
if [ ! -d "jobs" ]; then
  echo "ERROR: jobs/ not found. Run this from the repo root that contains jobs/."
  exit 1
fi

# ---------------------------
# 1) settings.gradle (in jobs/)
# ---------------------------
cat > jobs/settings.gradle <<'EOF'
rootProject.name = "jobs"

include("common")
include("login-topology")
EOF

# ---------------------------
# 2) build.gradle (in jobs/)
# ---------------------------
cat > jobs/build.gradle <<'EOF'
allprojects {
    group = "com.example.streaming"
    version = "0.1.0-SNAPSHOT"
    repositories {
        mavenCentral()
    }
}

subprojects {
    apply plugin: "java"

    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(11)
        }
    }

    tasks.withType(Test).configureEach {
        useJUnitPlatform()
    }
}
EOF

# ---------------------------
# 3) gradle wrapper dir (in jobs/)
# ---------------------------
mkdir -p jobs/gradle/wrapper

# Pre-create properties (will be overwritten if gradle wrapper runs)
cat > jobs/gradle/wrapper/gradle-wrapper.properties <<'EOF'
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
[OzipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.7-bin.zip
EOF

# ---------------------------
# 4) Generate wrapper scripts/jar if Gradle is installed
# ---------------------------
if command -v gradle >/dev/null 2>&1; then
  echo "Gradle found. Generating wrapper under jobs/ ..."
  (cd jobs && gradle wrapper --gradle-version 8.7 --distribution-type bin)
  echo "OK: wrapper generated (jobs/gradlew, jobs/gradlew.bat, jobs/gradle/wrapper/*)."
else
  echo "NOTE: 'gradle' not found on PATH."
  echo "      I created jobs/gradle/wrapper/ and gradle-wrapper.properties."
  echo "      Install Gradle or run wrapper generation later to get gradlew + wrapper jar."
fi

echo "Done."

