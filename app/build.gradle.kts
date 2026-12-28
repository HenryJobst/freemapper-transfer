// SPDX-License-Identifier: AGPL-3.0-or-later

plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "de.freemapper.transfer"
    compileSdk = 36
    buildToolsVersion = "36.0.0"
    defaultConfig {
        applicationId = "de.freemapper.transfer"
        minSdk = 26
        targetSdk = 36
        versionName = "0.1.0"
        // 1.2.3 becomes 10203: Android installs an update only if this number is not lower (ADR 0013).
        versionCode = versionName!!.split(".").fold(0) { code, part -> code * 100 + part.toInt() }
    }
    // Coverage of the unit tests; scripts/check.sh coverage reads the report.
    buildTypes { debug { enableUnitTestCoverage = true } }
    testCoverage { jacocoVersion = "0.8.14" }
    buildFeatures { viewBinding = true }
    lint {
        warningsAsErrors = true
        checkDependencies = true
        // New versions are raised by hand and two weeks old at least (ADR 0004).
        disable += setOf("AndroidGradlePluginVersion", "GradleDependency", "NewerVersionAvailable", "OldTargetApi")
    }
}

kotlin {
    compilerOptions { allWarningsAsErrors = true }
}

dependencies {
    implementation(libs.activity)
    implementation(libs.material)
    implementation(libs.zxing.embedded)
    // Android has these classes; the unit tests on the desktop do not.
    testImplementation(libs.json)
    testImplementation(libs.junit)
}
