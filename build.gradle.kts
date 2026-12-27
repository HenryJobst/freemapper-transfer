// SPDX-License-Identifier: AGPL-3.0-or-later

import org.gradle.api.attributes.Bundling

plugins {
    alias(libs.plugins.android.application) apply false
}

val ktlint = configurations.create("ktlint")

dependencies {
    ktlint(libs.ktlint.cli) {
        attributes { attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL)) }
    }
}

fun registerKtlint(
    name: String,
    text: String,
    vararg options: String,
) = tasks.register<JavaExec>(name) {
    group = "verification"
    description = text
    classpath = ktlint
    mainClass = "com.pinterest.ktlint.Main"
    // ktlint embeds the Kotlin compiler, which reads the JDK's own classes.
    jvmArgs("--add-opens=java.base/java.lang=ALL-UNNAMED")
    args(*options, "**/*.kt", "**/*.kts", "!**/build/**", "!.worktrees/**")
}

registerKtlint("ktlintCheck", "Checks the format of the Kotlin files.")
registerKtlint("ktlintFormat", "Formats the Kotlin files.", "-F")
