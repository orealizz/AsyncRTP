plugins { kotlin("jvm") version "2.5.0" }
group = "su.funtime"
version = "1.0.0"
repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}
kotlin { jvmToolchain(25) }
val pluginsDir = providers.gradleProperty("pluginsDir").getOrElse("E:/Projects/D/Project/aeth_jopa")
dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.273-stable")
    for (name in listOf("FunLibrary", "AdrenalinGUI", "FunEco")) {
        val v = if (name == "FunEco") "1.0.0" else "1.0-SNAPSHOT"
        val property = when (name) {
            "FunLibrary" -> "funLibraryJar"
            "AdrenalinGUI" -> "guiJar"
            else -> "funEcoJar"
        }
        compileOnly(files(providers.gradleProperty(property).orElse("$pluginsDir/$name/target/$name-$v.jar")))
    }
}
tasks.processResources { filesMatching("plugin.yml") { expand("version" to project.version) } }
