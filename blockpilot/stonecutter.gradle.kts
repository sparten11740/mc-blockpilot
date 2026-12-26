plugins {
    id("dev.kikugie.stonecutter")
}

// The node the IDE shows and runs; switch with the "Set active project to ..." tasks.
stonecutter active "1.21.1-neoforge"

stonecutter parameters {
    // `//? if fabric`, `//? if forge`, `//? if neoforge` and `//? if vanilla` in the sources, from the loader half of
    // the node's name.
    constants.match(current.project.substringAfterLast('-'), "fabric", "forge", "neoforge", "vanilla")

    // Plain renames, swapped in for the versions that have them; src/main and src/1.21.1 keep the names of the version
    // they are checked in for (vcsVersion in settings.gradle.kts), src/26.1 and src/vanilla those of the oldest version
    // they serve. Rules run over all of them and switching the active version swaps them back, so each new text must
    // not appear in code the versions share, or in src/1.21.1. Changes beyond a rename go in `//? if` blocks instead.
    // Each rule names the earliest release known to have the new name; the rest use the old name.
    // Two rules mustn't match overlapping text, such as a "$RenderSection$" beside "RenderSection$RebuildTask":
    // Stonecutter applies only one of them, and the other version keeps the old name; a `//? if` does it instead.
    fun rename(since: String, from: String, to: String) =
        replacements.string(current.parsed >= since) { replace(from, to) }
    // 1.20.1's names for what 1.21.1 calls otherwise. No release between them is built, so these, like the `//? if
    // >=1.21` blocks for 1.20.1, name 1.21 rather than the release that renamed each.
    fun older(from: String, to: String) = replacements.string(current.parsed < "1.21") { replace(from, to) }

    older("GenericMessageScreen", "GenericDirtMessageScreen")
    older("isSameItemSameComponents(", "isSameItemSameTags(")
    older("server.getTickTimesNanos()", "server.tickTimes")
    older("data.isAllowCommands()", "data.getAllowCommands()")
    older("save.hasCommands()", "save.hasCheats()")
    older("saveWithFullMetadata(level.registryAccess())", "saveWithFullMetadata()")
    older("SectionBufferBuilderPack", "ChunkBufferBuilderPack")
    older("countRenderedSections()", "countRenderedChunks()")

    rename("1.21.2", ".registryOrThrow(", ".lookupOrThrow(")
    rename("1.21.2", ".getHolderOrThrow(", ".getOrThrow(")
    rename("1.21.2", ".getMinBuildHeight()", ".getMinY()")
    rename("1.21.2", ".getMinSection()", ".getMinSectionY()")
    // The new top is the highest block's y, the old one the height above it.
    rename("1.21.2", ".getMaxBuildHeight() - 1", ".getMaxY()")
    // With the type's context: shared code has its own isIdentifier, which a bare rule would rename back.
    rename("1.21.11", "resources.ResourceLocation;", "resources.Identifier;")
    rename("1.21.11", "resources/ResourceLocation;", "resources/Identifier;")
    rename("1.21.11", "ResourceLocation ", "Identifier ")
    rename("1.21.11", "ResourceLocation.", "Identifier.")
    rename("1.21.11", "dimension().location()", "dimension().identifier()")
    rename("1.21.11", "key.location()", "key.identifier()")
    rename("1.21.11", "sound.getLocation()", "sound.getIdentifier()")
    rename("1.21.6", "getCurrentVersion().getId()", "getCurrentVersion().id()")
    rename("1.21.9", ".getSharedSpawnPos()", ".getRespawnData().pos()")
    rename("26.1", "level.getDayTime()", "level.getOverworldClockTime()")
    // 26.1 moved the level's render states into a package of their own.
    rename("26.1", "renderer.state.CameraRenderState;", "renderer.state.level.CameraRenderState;")
    rename("26.1", "renderer.state.QuadParticleRenderState;", "renderer.state.level.QuadParticleRenderState;")
    rename("26.1", "renderer/state/QuadParticleRenderState;", "renderer/state/level/QuadParticleRenderState;")
    rename("1.21.9", "getWindow().getWindow()", "getWindow().handle()")
    rename("26.1", "graphics.drawString(", "graphics.text(")
    rename("1.21.11", "camera.getYRot()", "camera.yRot()")
    rename("1.21.11", "camera.getXRot()", "camera.xRot()")
    rename("1.21.11", "camera.getPosition()", "camera.position()")
    rename("1.21.5", ".getItem().canAttackBlock(", ".canDestroyBlock(")
    rename("26.1", ".handleInventoryMouseClick(", ".handleContainerInput(")
    rename("26.1", "ClickType", "ContainerInput")
    rename("26.1", "client.gui.GuiGraphics;", "client.gui.GuiGraphicsExtractor;")
    rename("26.1", "GuiGraphics graphics", "GuiGraphicsExtractor graphics")
    // 26.2 keeps the frame's state on GameRenderer and LevelExtractor.
    rename("26.2", "gameRenderer.getMainCamera()", "gameRenderer.mainCamera()")
    rename("26.2", "renderer.getSectionRenderDispatcher()", "renderer.sectionRenderDispatcher()")
    // The HUD's messages and drawing moved from Gui to the new Hud, and the mixins with them.
    rename("26.2", "client.gui.Gui;", "client.gui.Hud;")
    rename("26.2", "@Mixin(Gui.class)", "@Mixin(Hud.class)")
    rename("26.2", "RenderSection\$RebuildTask", "RenderSection\$CompileTask")
    // 26.3 moves the GPU classes to their own library.
    rename("26.3", "com.mojang.blaze3d.buffers.GpuFence;", "com.mojang.renderpearl.api.commands.GpuFence;")
    rename("26.3", "com.mojang.blaze3d.buffers.", "com.mojang.renderpearl.api.buffers.")
    rename("26.3", "com/mojang/blaze3d/buffers/", "com/mojang/renderpearl/api/buffers/")
    rename("26.3", "com.mojang.blaze3d.textures.", "com.mojang.renderpearl.api.textures.")
    rename("26.3", "com.mojang.blaze3d.GpuFormat;", "com.mojang.renderpearl.api.GpuFormat;")
    rename("26.3", "com.mojang.blaze3d.systems.CommandEncoder;", "com.mojang.renderpearl.api.commands.CommandEncoder;")
    rename("26.3", "com.mojang.blaze3d.systems.RenderPass;", "com.mojang.renderpearl.api.commands.RenderPass;")
    rename("26.3", "com.mojang.blaze3d.systems.GpuDevice;", "com.mojang.renderpearl.api.device.GpuDevice;")
    // 26.4 drops Mth.clamp for Java's own, which shared code can't call while 1.20.1 builds on Java 17.
    rename("26.4", "Mth.clamp(", "Math.clamp(")
    // NeoForge names its HUD event after the HUD from 26.4.
    rename("26.4", "RenderGuiEvent", "RenderHudEvent")
}
