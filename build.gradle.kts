plugins {
    java
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:6.0.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:6.0.3")
}

sourceSets {
    main {
        java {
            setSrcDirs(listOf("java/src/main"))
        }
    }
    test {
        java {
            setSrcDirs(listOf("java/src/test"))
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
