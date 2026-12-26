package dev.blockpilot.game.common;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
//? if >=1.21.5 {
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
//?} else {
/*import net.minecraft.client.Screenshot;
*///?}
import dev.blockpilot.mixin.NativeImageInvoker;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ARGB;
import org.lwjgl.stb.STBImage;

/** Reading the rendered frame and its pixels, which differs between Minecraft versions. Client thread only. */
public final class FrameCapture {
    private FrameCapture() {
    }

    /**
     * The last rendered frame, read from the game's framebuffer. The game's own screenshot hands the image to a
     * callback once the GPU signals the copy done, a frame or more later; this waits for the copy instead, as reading
     * the framebuffer did before. The caller closes the image.
     */
    public static NativeImage read() {
        //? if <1.21.5 {
        /*return Screenshot.takeScreenshot(mainTarget());
        *///?} else {
        RenderTarget target = mainTarget();
        GpuTexture texture = target.getColorTexture();
        if (texture == null) {
            throw new IllegalStateException("the framebuffer has no colour texture yet");
        }
        int width = target.width;
        int height = target.height;
        var device = RenderSystem.getDevice();
        var encoder = device.createCommandEncoder();
        NativeImage image = new NativeImage(width, height, false);
        try {
            //? if <1.21.6 {
            /*int pixelSize = texture.getFormat().pixelSize();
            try (GpuBuffer buffer = device.createBuffer(() -> "Blockpilot frame",
                com.mojang.blaze3d.buffers.BufferType.PIXEL_PACK, com.mojang.blaze3d.buffers.BufferUsage.STREAM_READ,
                Math.toIntExact((long) width * height * pixelSize))) {
                encoder.copyTextureToBuffer(texture, buffer, 0, () -> {}, 0);
                try (var view = encoder.readBuffer(buffer)) {
                    copyUpright(view.data(), image, pixelSize);
                }
            }
            *///?} else {
            int pixelSize = Gpu.pixelSize(texture);
            try (GpuBuffer buffer = device.createBuffer(() -> "Blockpilot frame",
                GpuBuffer.USAGE_COPY_DST | GpuBuffer.USAGE_MAP_READ, Math.toIntExact((long) width * height * pixelSize))) {
                //? if >=26.4 {
                /*encoder.copyTextureToBuffer(texture, buffer, 0, 0);
                *///?} else {
                encoder.copyTextureToBuffer(texture, buffer, 0, () -> {}, 0);
                //?}
                Gpu.awaitCopies();
                Gpu.read(buffer, pixels -> copyUpright(pixels, image, pixelSize));
            }
            //?}
            return image;
        } catch (RuntimeException | Error failure) {
            image.close();
            throw failure;
        }
        //?}
    }

    //? if >=1.21.5 {
    /** The framebuffer's rows run bottom up. */
    private static void copyUpright(ByteBuffer pixels, NativeImage image, int pixelSize) {
        int width = image.getWidth();
        int height = image.getHeight();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int abgr = pixels.getInt((x + y * width) * pixelSize);
                image.setPixelABGR(x, height - y - 1, abgr | 0xFF000000);
            }
        }
    }
    //?}

    public static RenderTarget mainTarget() {
        //? if >=26.2 {
        /*return Minecraft.getInstance().gameRenderer.mainRenderTarget();
        *///?} else {
        return Minecraft.getInstance().getMainRenderTarget();
        //?}
    }

    public static byte[] png(NativeImage image) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (WritableByteChannel channel = Channels.newChannel(bytes)) {
            if (!((NativeImageInvoker) (Object) image).blockpilot$writeToChannel(channel)) {
                throw new IOException("could not encode the PNG: " + STBImage.stbi_failure_reason());
            }
        }
        return bytes.toByteArray();
    }

    /** A pixel as NativeImage keeps it: alpha, blue, green, red from the high byte down. */
    public static int abgr(NativeImage image, int x, int y) {
        return ARGB.toABGR(image.getPixel(x, y));
    }

    /** Draws a colour whose red and blue are equal, so it reads the same as ARGB or ABGR, blending below opaque. */
    public static void draw(NativeImage image, int x, int y, int color) {
        //? if >=1.21.11 {
        image.setPixel(x, y, color >>> 24 == 0xFF ? color : ARGB.alphaBlend(image.getPixel(x, y), color));
        //?} else {
        /*image.setPixel(x, y, color >>> 24 == 0xFF ? color
            : ARGB.opaque(ARGB.lerp(ARGB.alpha(color) / 255f, image.getPixel(x, y), color)));
        *///?}
    }
}
