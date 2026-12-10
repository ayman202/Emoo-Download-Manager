plugins {
    `kotlin-dsl`
}
repositories {
    mavenCentral()
}
version = 1
group = "com.emoodownloadmanager.emoo.plugin"
dependencies {
    implementation(libs.semver)
    implementation(libs.jgit)
}
gradlePlugin {
    plugins {
        create("git-version-plugin") {
            id = "com.emoodownloadmanager.emoo.git-version-plugin"
            implementationClass = "com.emoodownloadmanager.emoo.git_version.GitVersionPlugin"
        }
    }
}