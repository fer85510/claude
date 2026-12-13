package dev.totemcharm;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** Turns an image into a voxel-extruded 3D model. */
public class CharmModel {
    private static final int MAX = 48;
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath(TotemCharm.ID, "white");

    private static int[][] pixels;   // [row][column], ARGB
    private static boolean whiteReady;

    public static Identifier texture() {
        if (!whiteReady) {
            NativeImage image = new NativeImage(1, 1, false);
            image.setPixel(0, 0, 0xFFFFFFFF);
            Minecraft.getInstance().getTextureManager()
                    .register(WHITE, new DynamicTexture(() -> "totemcharm white", image));
            whiteReady = true;
        }
        return WHITE;
    }

    /** Drop the cached image so totem.png is read again. */
    public static void reload() {
        pixels = null;
    }

    private static int[][] pixels() {
        if (pixels != null) return pixels;
        Path file = Config.DIR.resolve("totem.png");
        if (Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file);
                 NativeImage image = NativeImage.read(in)) {
                int longest = Math.max(image.getWidth(), image.getHeight());
                float step = Math.max(1f, longest / (float) MAX);
                int w = Math.max(1, (int) (image.getWidth() / step));
                int h = Math.max(1, (int) (image.getHeight() / step));
                int[][] out = new int[h][w];
                for (int row = 0; row < h; row++) {
                    for (int col = 0; col < w; col++) {
                        out[row][col] = image.getPixel((int) (col * step), (int) (row * step));
                    }
                }
                return pixels = out;
            } catch (IOException | RuntimeException e) {
                System.err.println("[totemcharm] could not read totem.png: " + e);
            }
        }
        return pixels = defaultGem();
    }

    /** Built-in design: a faceted teal gem. */
    private static int[][] defaultGem() {
        int n = 17;
        int[][] out = new int[n][n];
        int c = n / 2;
        for (int row = 0; row < n; row++) {
            for (int col = 0; col < n; col++) {
                int d = Math.abs(col - c) + Math.abs(row - c);
                if (d > c) continue;
                int color;
                if (d == c) color = 0xFF0B4F5C;
                else if (row < c) color = col < c ? 0xFF8FF3E8 : 0xFF45D0C6;
                else color = col < c ? 0xFF2AA9A8 : 0xFF17808A;
                out[row][col] = color;
            }
        }
        return out;
    }

    private static boolean solid(int[][] p, int row, int col) {
        return row >= 0 && row < p.length && col >= 0 && col < p[0].length
                && (p[row][col] >>> 24) > 127;
    }

    /** Emits the model centred on the origin, with its longest side 1 unit. */
    public static void emit(PoseStack.Pose pose, VertexConsumer out, int light, int tint, float thickness) {
        int[][] p = pixels();
        int h = p.length, w = p[0].length;
        float u = 1f / Math.max(w, h);
        float d = thickness * u / 2f;

        for (int row = 0; row < h; row++) {
            for (int col = 0; col < w; col++) {
                if (!solid(p, row, col)) continue;
                int c = multiply(p[row][col], tint);
                float x0 = (col - w / 2f) * u, x1 = x0 + u;
                float y1 = (h / 2f - row) * u, y0 = y1 - u;

                quad(pose, out, light, c, 0, 0, 1,
                        x0, y0, d, x1, y0, d, x1, y1, d, x0, y1, d);
                quad(pose, out, light, c, 0, 0, -1,
                        x1, y0, -d, x0, y0, -d, x0, y1, -d, x1, y1, -d);

                int side = multiply(c, 0xBBBBBB);
                if (!solid(p, row, col - 1)) quad(pose, out, light, side, -1, 0, 0,
                        x0, y0, -d, x0, y0, d, x0, y1, d, x0, y1, -d);
                if (!solid(p, row, col + 1)) quad(pose, out, light, side, 1, 0, 0,
                        x1, y0, d, x1, y0, -d, x1, y1, -d, x1, y1, d);
                if (!solid(p, row - 1, col)) quad(pose, out, light, side, 0, 1, 0,
                        x0, y1, d, x1, y1, d, x1, y1, -d, x0, y1, -d);
                if (!solid(p, row + 1, col)) quad(pose, out, light, side, 0, -1, 0,
                        x0, y0, -d, x1, y0, -d, x1, y0, d, x0, y0, d);
            }
        }
    }

    private static int multiply(int argb, int rgb) {
        int r = ((argb >> 16) & 255) * ((rgb >> 16) & 255) / 255;
        int g = ((argb >> 8) & 255) * ((rgb >> 8) & 255) / 255;
        int b = (argb & 255) * (rgb & 255) / 255;
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer out, int light, int color,
                             float nx, float ny, float nz, float... v) {
        for (int i = 0; i < 12; i += 3) {
            out.addVertex(pose, v[i], v[i + 1], v[i + 2])
                    .setColor(color)
                    .setUv(0.5f, 0.5f)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light)
                    .setNormal(pose, nx, ny, nz);
        }
    }
}
