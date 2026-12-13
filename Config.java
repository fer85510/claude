package dev.totemcharm;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve(TotemCharm.ID);
    private static final Path FILE = DIR.resolve("settings.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static Config INSTANCE = new Config();

    public boolean enabled = true;
    public float size = 0.40f;
    public float thickness = 3f;   // in image pixels
    public float x = 0f;
    public float y = 0.20f;
    public float z = 0f;
    public float tilt = 0f;        // degrees
    public float spin = 1f;        // 0 = still
    public float bob = 1f;
    public float pulse = 0f;
    public float wobble = 0f;
    public boolean glow = true;
    public boolean rainbow = false;
    public int tint = 0;           // index into ConfigScreen.TINTS

    public static void load() {
        try {
            Files.createDirectories(DIR);
            if (Files.exists(FILE)) {
                Config loaded = GSON.fromJson(Files.readString(FILE), Config.class);
                if (loaded != null) INSTANCE = loaded;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[totemcharm] could not load settings: " + e);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(DIR);
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (IOException e) {
            System.err.println("[totemcharm] could not save settings: " + e);
        }
    }
}
