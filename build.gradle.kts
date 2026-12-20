plugins {
    id("java")
}

group = "lanse.template"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {

    // json for gson :p
    implementation("org.json:json:20251224")
    implementation ("com.google.code.gson:gson:2.14.0")
    implementation("dev.dirs:directories:26")

    // vorbis to play ogg files to save space because java doesn't natively support it I guess
    implementation("com.googlecode.soundlibs:vorbisspi:1.0.3.3")
    implementation("com.googlecode.soundlibs:jorbis:0.0.17")

    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}