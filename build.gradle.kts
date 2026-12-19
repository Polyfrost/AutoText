plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
    kotlin("plugin.compose")
}

polyfrost {
    oneconfig()
    modJson {
        onlyOn("ornithe") {
            // MainThreadExecutor.execute, which Minecraft runs client tasks through on 1.8.9
            depends("osl-executors", ">=0.1.0")
        }
    }
}
