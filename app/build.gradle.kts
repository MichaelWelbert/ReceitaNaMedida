plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.google.services)
}

android {
    namespace = "br.com.receitanamedida"
    compileSdk = 36

    defaultConfig {
        applicationId = "br.com.receitanamedida"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            buildConfigField("boolean", "USE_FUNCTIONS_EMULATOR", "false")
            buildConfigField("boolean", "ADS_ENABLED_BY_BUILD", "true")
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
        }
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField("boolean", "USE_FUNCTIONS_EMULATOR", "false")
            // Keep release candidates testable. Replace this test App ID before publishing.
            buildConfigField("boolean", "ADS_ENABLED_BY_BUILD", "true")
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }

    sourceSets.getByName("main").assets.srcDir(rootProject.file("shared"))
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.generateKotlin", "true")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.functions)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.appcheck.playintegrity)
    debugImplementation(libs.firebase.appcheck.debug)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.google.mobile.ads)
    implementation(libs.user.messaging.platform)

    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    ksp(libs.hilt.compiler)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)

    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.androidx.room.testing)
    testImplementation(libs.coroutines.test)
}

// Os pacotes estão no mesmo módulo. Detectar dependências entre camadas durante o check.
val checkArchitecture by tasks.registering {
    group = "verification"
    description = "Verifica a direção das dependências do aplicativo."
    val sourceRoot = file("src/main/java/br/com/receitanamedida")
    val sources = fileTree(sourceRoot) { include("**/*.kt") }
    inputs.files(sources)
    doLast {
        val forbidden = mapOf<String, List<String>>(
            "domain" to listOf("android.", "androidx.", "com.google.", "dagger.", "javax.inject."),
            "presentation" to emptyList(),
            "data" to emptyList(),
        )
        val violations = mutableListOf<String>()
        for (source in sources) {
            val path = source.relativeTo(sourceRoot).invariantSeparatorsPath
            val layer = path.substringBefore('/')
            val external = forbidden[layer] ?: continue
            val allowed = setOf(layer, "domain")
            source.forEachLine { line ->
                if (line.startsWith("import ")) {
                    val name = line.removePrefix("import ")
                    val target = name.removePrefix("br.com.receitanamedida.").substringBefore('.')
                    val invalid = name.startsWith("br.com.receitanamedida.") &&
                        target !in allowed && !(layer != "domain" && target in setOf("R", "BuildConfig"))
                    if (invalid || external.any(name::startsWith)) violations.add("$path → $name")
                }
            }
        }
        check(violations.isEmpty()) { violations.joinToString("\n") }
    }
}

tasks.named("check") {
    dependsOn(checkArchitecture)
}
