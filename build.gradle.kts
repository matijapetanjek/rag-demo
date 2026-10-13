import io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension
import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
	id("org.springframework.boot") version "4.0.3" apply false
	id("io.spring.dependency-management") version "1.1.7" apply false
}

allprojects {
	group = "com.petanjek"
	version = "0.0.1-SNAPSHOT"

	repositories {
		mavenCentral()
	}
}

// Shared conventions for every module that applies the java plugin; aggregator projects (server, server:services) stay plain.
subprojects {
	plugins.withType<JavaPlugin> {
		apply(plugin = "io.spring.dependency-management")

		extensions.configure<JavaPluginExtension> {
			toolchain {
				languageVersion = JavaLanguageVersion.of(25)
			}
		}

		extensions.configure<DependencyManagementExtension> {
			imports {
				mavenBom(SpringBootPlugin.BOM_COORDINATES)
				mavenBom("org.springframework.ai:spring-ai-bom:2.0.1")
			}
		}

		dependencies {
			"testImplementation"("org.springframework.boot:spring-boot-starter-test")
			"testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
		}

		tasks.withType<JavaCompile> {
			options.compilerArgs.add("-parameters")
		}

		tasks.withType<Test> {
			useJUnitPlatform()
		}
	}
}