plugins {
    `kotlin-dsl`
}
repositories {
    gradlePluginPortal()
    mavenCentral()
    google()
}
dependencies {
    implementation(libs.pluginKotlin)
    implementation(libs.pluginAndroidGradle)
    implementation(libs.pluginComposeCompiler)
    implementation(libs.pluginKsp)
    implementation(libs.pluginSerialization)
    implementation(libs.pluginChangeLog)
    implementation(libs.pluginBuildConfig)
    implementation(libs.pluginAboutLibraries)
    implementation(libs.pluginGradleVersions)
    implementation(libs.nucleus.plugin)
    implementation(libs.kotlinx.rpc.gradlePlugin)
    implementation(libs.semver)
    implementation("com.emoodownloadmanager.emoo.util:platform:1")
    implementation("com.emoodownloadmanager.emoo.plugin:git-version-plugin:1")
    implementation("com.emoodownloadmanager.emoo.plugin:installer-plugin:1")
    implementation("com.emoodownloadmanager.emoo.plugin:common-android:1")
}
