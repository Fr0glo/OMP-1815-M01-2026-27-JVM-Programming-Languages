plugins {
    kotlin("jvm") version "2.1.10"
    scala
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.scala-lang:scala-library:2.13.16")
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("rescue.AppKt")
}
