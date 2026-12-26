// Adds the source trees beside src/main to a node's main source set: src/<version_sources>/ and, on a vanilla node,
// src/vanilla/. Each is a source set of its own only so that it goes through Stonecutter like src/main, with `//? if`
// and the rename rules; its classes compile as part of main, as the two depend on each other. Applied by every build.
val sourceSets = the<SourceSetContainer>()
val primary = property("version_sources").toString()
val patch = property("minecraft_version").toString().removePrefix("1.21.").toIntOrNull() ?: 0

// The 1.21 updates introduced the newer implementations in stages. Reuse whole files from the other tree
// where the API changed before or after 1.21.5 (the switch to data-driven GameTests).
val overrides = buildSet {
    if (patch in 2..4) {
        addAll(listOf("CraftingRecipes", "FrameCapture", "NativeImageInvoker", "ClientPacketListenerMixin",
            "FramerateLimitTrackerMixin"))
        if (patch == 4) add("ServerLevelMixin")
    }
    if (patch in 5..8) {
        addAll(listOf("InputConstantsMixin", "KeyboardHandlerMixin", "MouseHandlerMixin",
            "EntityRenderDispatcherMixin", "BlockEntityRenderDispatcherMixin", "ParticleEngineMixin"))
        if (patch == 5) addAll(listOf("FrameReadback", "LevelRendererMixin", "GameRendererMixin"))
    }
}
val unused = buildSet {
    if (primary == "26.1" && patch !in 6..8) addAll(listOf("CompileQueueAccessor", "SectionRenderDispatcherAccessor"))
    if (patch in 5..10) add("GraphicsPresetMixin")
    if (patch in 5..8) {
        addAll(listOf("ParticleGroupAccessor", "ParticleGroupMixin", "QuadParticleGroupMixin"))
        if (patch == 5) add("Gpu")
    }
}
val trees = mutableListOf(primary)
if (name.endsWith("-vanilla")) trees.add("vanilla")
if (overrides.isNotEmpty()) trees.add(if (primary == "26.1") "1.21.1" else "26.1")

trees.forEach { tree ->
    val sources = sourceSets.create(tree)
    if (tree == primary || tree == "vanilla") {
        sources.java.exclude((overrides + unused).map { "**/$it.java" })
        sourceSets["main"].resources.srcDir(sources.resources.sourceDirectories)
    } else {
        sources.java.include(overrides.map { "**/$it.java" })
    }
    sourceSets["main"].java.source(sources.java)
    tasks.named(sources.compileJavaTaskName) {
        enabled = false
    }
    // Switching the active node writes its sources back to src/, but a tree isn't on every node: switching to 26.1 and
    // back to 1.21.1 would leave src/26.1/ as 26.1 had it. Every build reads the conditions as checked in instead.
    // The task's name capitalises the tree's.
    tasks.matching { it.name == "stonecutterMerge${tree.replaceFirstChar(Char::uppercase)}" }.configureEach {
        enabled = false
    }
}

// Keep required mixin checks enabled. A class that does not exist on this release cannot be a mixin target.
val added = overrides.intersect(setOf("NativeImageInvoker", "LevelRendererMixin", "FramerateLimitTrackerMixin"))
if (added.isNotEmpty() || unused.isNotEmpty()) {
    tasks.named<ProcessResources>("processResources") {
        inputs.property("extraMixins", added)
        inputs.property("excludedClasses", unused)
        filesMatching("blockpilot.mixins.json") {
            filter { line: String ->
                when {
                    line.trim().removeSuffix(",").trim('"') in unused -> null
                    line.trim() == "\"client\": [" -> line + added.joinToString("") { "\n    \"$it\"," }
                    else -> line
                }
            }
        }
    }
}
