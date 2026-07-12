plugins {
    alias(libs.plugins.kotlinJvm)
}

dependencies {
    implementation(project(":core:common"))
    implementation("androidx.paging:paging-common:3.3.0")
}
