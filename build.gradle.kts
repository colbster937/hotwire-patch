plugins {
  id("java")
  id("com.diffplug.spotless") version "8.12.0"
  id("net.fabricmc.fabric-loom") version "1.19-SNAPSHOT"
}


object MOD {
  val iden = "hotwirepatch"
  val pckg = "dev.colbster937.${iden}"
  val vers = "0.0.0"

  val mxns = listOf("MixinServerRulesChannel")

  val hotw = "0.9.7.6-beta"
  val comp = "26.1-26.4"

  val fbrc = "0.20.1"
  val fapi = "0.169.3"

  val game = "26.4"
  val java = 25
}


base {
  archivesName.set(MOD.iden)
}

java {
  toolchain.languageVersion.set(JavaLanguageVersion.of(MOD.java))
}

loom {
  runs {
    named("client") {
      vmArg("-XX:+IgnoreUnrecognizedVMOptions")
      vmArg("-XX:+AllowEnhancedClassRedefinition")
    }
  }
}

spotless {
  java {
    cleanthat()
    removeUnusedImports()
    trimTrailingWhitespace()
    endWithNewline()
    importOrder(MOD.pckg, "net.minecraft", "java", "javax", "", "#java", "#javax", "#")
  }
}

repositories {
  mavenCentral()
  maven("https://api.modrinth.com/maven/")
}

dependencies {
  minecraft("com.mojang:minecraft:${MOD.game}")
  implementation("net.fabricmc:fabric-loader:${MOD.fbrc}")
  implementation("net.fabricmc.fabric-api:fabric-api:${MOD.fapi}+${MOD.game}")
  implementation("maven.modrinth:6CCeZxnF:${MOD.hotw}+mc${MOD.comp}")
}

tasks.compileJava {
  options.release = MOD.java
}

tasks.processResources {
  val properties = MOD.javaClass.declaredFields
    .filter { !it.isSynthetic && it.name != "INSTANCE" }
    .associate { field ->
      field.isAccessible = true
      val value = field.get(MOD)
      field.name to when (value) {
        is Collection<*> -> groovy.json.JsonOutput.toJson(value)
        else -> value.toString()
      }
    }

  inputs.properties(properties)

  rename("mod\\.mixins\\.json", "${MOD.iden}.mixins.json")

  filesMatching("**/*") {
    expand(mapOf("mod" to properties))
  }
}

tasks.jar {
  from(file("LICENSE.md"))
}

tasks.named("build") {
  dependsOn(tasks.named("spotlessApply"))
}
