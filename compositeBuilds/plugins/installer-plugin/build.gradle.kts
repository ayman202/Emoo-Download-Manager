plugins {
    `kotlin-dsl`
}
repositories {
    mavenCentral()
}
version = 1
group = "com.emoodownloadmanager.emoo.plugin"
dependencies {
    implementation("com.emoodownloadmanager.emoo.util:platform:1")
    implementation(libs.handlebarsJava)
}
gradlePlugin {
    plugins {
        create("installer-plugin") {
            id = "com.emoodownloadmanager.emoo.installer-plugin"
            implementationClass = "com.emoodownloadmanager.emoo.installer.InstallerPlugin"
        }
    }
}
