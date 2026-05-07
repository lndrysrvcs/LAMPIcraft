import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
	id("net.fabricmc.fabric-loom")
	`maven-publish`
	id("org.jetbrains.kotlin.jvm") version "2.3.10"
	id("com.google.devtools.ksp") version "2.3.4"
	kotlin("plugin.serialization") version "2.3.10"
}

version = providers.gradleProperty("mod_version").get()
group = providers.gradleProperty("maven_group").get()

base {
	archivesName = providers.gradleProperty("archives_base_name")
}

repositories {
	// Add repositories to retrieve artifacts from in here.
	// You should only use this when depending on other mods because
	// Loom adds the essential maven repositories to download Minecraft and libraries from automatically.
	// See https://docs.gradle.org/current/userguide/declaring_repositories.html
	// for more information about repositories.
	maven {
		url = uri("https://maven.wispforest.io/releases/")
	}

	// since owo 0.13.0, jitpack is required for kdl4j
	maven {
		url = uri("https://jitpack.io")
	}

	maven {
		url = uri("https://repo.eclipse.org/content/repositories/paho-snapshots/")
	}

	maven("https://maven.kosmx.dev/")
}

loom {
	splitEnvironmentSourceSets()

	mods {
		register("lampicraft") {
			sourceSet(sourceSets.main.get())
			sourceSet(sourceSets.getByName("client"))
		}
	}
}

fabricApi {
	configureDataGeneration {
		client = true
	}
}

dependencies {
	// To change the versions see the gradle.properties file
	minecraft("com.mojang:minecraft:${providers.gradleProperty("minecraft_version").get()}")
	
	implementation("net.fabricmc:fabric-loader:${providers.gradleProperty("loader_version").get()}")

	// Fabric API. This is technically optional, but you probably want it anyway.
	implementation("net.fabricmc.fabric-api:fabric-api:${providers.gradleProperty("fabric_api_version").get()}")
	implementation("net.fabricmc:fabric-language-kotlin:${providers.gradleProperty("fabric_kotlin_version").get()}")

	implementation("io.wispforest:owo-lib:${properties["owo_version"]}")

	ksp("dev.kosmx.kowoconfig:ksp-owo-config:0.1.0")

	// include this if you don't want force your users to install owo
	// sentinel will warn them and give the option to download it automatically
	include("io.wispforest:owo-sentinel:${properties["owo_version"]}")

	implementation("org.eclipse.paho:org.eclipse.paho.client.mqttv3:1.2.5")
	include("org.eclipse.paho:org.eclipse.paho.client.mqttv3:1.2.5")

	implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.10.0")

	implementation("net.litetex.mcm:dev-auth-neo:1.1.0")
}

tasks.processResources {
	inputs.property("version", version)

	filesMatching("fabric.mod.json") {
		expand("version" to version)
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 25
}

kotlin {
	compilerOptions {
		jvmTarget = JvmTarget.JVM_25
	}
}

java {
	// Loom will automatically attach sourcesJar to a RemapSourcesJar task and to the "build" task
	// if it is present.
	// If you remove this line, sources will not be generated.
	withSourcesJar()

	sourceCompatibility = JavaVersion.VERSION_25
	targetCompatibility = JavaVersion.VERSION_25
}

tasks.jar {
	inputs.property("archivesName", base.archivesName)

	from("LICENSE") {
		rename { "${it}_${base.archivesName.get()}" }
	}
}

// configure the maven publication
publishing {
	publications {
		register<MavenPublication>("mavenJava") {
			artifactId = base.archivesName.get()
			from(components["java"])
		}
	}

	// See https://docs.gradle.org/current/userguide/publishing_maven.html for information on how to set up publishing.
	repositories {
		// Add repositories to publish to here.
		// Notice: This block does NOT have the same function as the block in the top level.
		// The repositories here will be used for publishing your artifact, not for
		// retrieving dependencies.
	}
}
