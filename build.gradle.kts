plugins {
    id("java")
    id("io.qameta.allure") version "2.12.0"
}

group = "ru.modulkassa"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.11.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("io.github.bonigarcia:webdrivermanager:5.9.3")
    testImplementation("io.qameta.allure:allure-commandline:2.24.0")
    testImplementation("io.qameta.allure:allure-selenide:2.24.0")
    testImplementation("io.qameta.allure:allure-junit5:2.24.0")
    testImplementation("io.qameta.allure:allure-rest-assured:2.24.0")
    testImplementation("io.qameta.allure:allure-java-commons:2.24.0")

    implementation("org.apache.poi:poi:5.2.3")
    implementation("org.apache.poi:poi-ooxml:5.2.3")
    implementation("com.opencsv:opencsv:5.7.1")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.17.1")
    implementation("org.assertj:assertj-core:3.27.3")
    implementation("com.codeborne:selenide:7.0.4")
    implementation("io.rest-assured:json-path:5.5.0")
    implementation("org.slf4j:slf4j-api:2.0.17")
    implementation("ch.qos.logback:logback-classic:1.5.16")
    implementation("io.rest-assured:rest-assured:5.5.0")
    implementation("net.datafaker:datafaker:2.4.2")
    implementation("org.mongodb:mongodb-driver-sync:4.11.0")
    implementation("dev.morphia.morphia:morphia-core:2.4.15")

    runtimeOnly("org.aspectj:aspectjweaver:1.9.5")
    compileOnly("org.projectlombok:lombok:1.18.36")
    annotationProcessor("org.projectlombok:lombok:1.18.36")
}

tasks.test {
    useJUnitPlatform()
    systemProperty("file.encoding", "UTF-8")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.withType<JavaExec> {
    systemProperty("file.encoding", "UTF-8")
}

tasks.withType<Test> {
    systemProperty("file.encoding", "UTF-8")
}

tasks.clean {
    delete("target")
}

allure {
    adapter {
        autoconfigure.set(true)
        frameworks {
            junit5 {
                adapterVersion.set("2.24.0")
            }
        }
    }
}