package pl.autoreplay;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.PlayerInput;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class AutoReplay implements ClientModInitializer {
    public record Frame(PlayerInput input, float yaw, float pitch) {}

    private static final List<Frame> frames = new ArrayList<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("autoreplay.txt");
    private static boolean recording, playing, loop;
    private static int index;

    @Override
    public void onInitializeClient() {
        KeyBinding record = key("record", GLFW.GLFW_KEY_R);
        KeyBinding play = key("play", GLFW.GLFW_KEY_K);
        KeyBinding stop = key("stop", GLFW.GLFW_KEY_O);
        KeyBinding gui = key("gui", GLFW.GLFW_KEY_G);
        load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || !client.player.isAlive()) {
                if (recording) save();
                recording = playing = false;
                return;
            }
            while (record.wasPressed()) toggleRecording();
            while (play.wasPressed()) play();
            while (stop.wasPressed()) stop();
            while (gui.wasPressed()) client.setScreen(new AutoReplayScreen());

            if (recording && client.currentScreen == null) {
                frames.add(new Frame(client.player.input.playerInput,
                        client.player.getYaw(), client.player.getPitch()));
            }
        });
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autoreplay." + name, InputUtil.Type.KEYSYM, code, "category.autoreplay"));
    }

    private static void message(String text) {
        var player = MinecraftClient.getInstance().player;
        if (player != null) player.sendMessage(Text.literal("[AutoReplay] " + text), true);
    }

    public static void toggleRecording() {
        if (recording) {
            recording = false;
            save();
            message("Nagranie zapisane");
        } else {
            frames.clear();
            playing = false;
            recording = true;
            message("Nagrywanie");
        }
    }

    public static void play() {
        if (recording) toggleRecording();
        if (frames.isEmpty()) { message("Brak nagrania"); return; }
        index = 0;
        playing = true;
        message("Odtwarzanie");
    }

    public static void stop() {
        if (recording) toggleRecording();
        playing = false;
        message("Zatrzymano");
    }

    public static void clear() {
        recording = playing = false;
        frames.clear();
        save();
    }

    public static Frame nextFrame() {
        if (!playing) return null;
        if (index >= frames.size()) {
            if (!loop || frames.isEmpty()) { playing = false; return null; }
            index = 0;
        }
        return frames.get(index++);
    }

    public static boolean isRecording() { return recording; }
    public static boolean isPlaying() { return playing; }
    public static boolean isLoop() { return loop; }
    public static void toggleLoop() { loop = !loop; }
    public static int size() { return frames.size(); }

    private static void save() {
        List<String> lines = new ArrayList<>();
        for (Frame f : frames) {
            PlayerInput i = f.input();
            lines.add(i.forward() + "," + i.backward() + "," + i.left() + "," + i.right() + ","
                    + i.jump() + "," + i.sneak() + "," + i.sprint() + "," + f.yaw() + "," + f.pitch());
        }
        try {
            Files.createDirectories(FILE.getParent());
            Files.write(FILE, lines);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        try {
            for (String line : Files.readAllLines(FILE)) {
                String[] p = line.split(",");
                boolean[] b = new boolean[7];
                for (int n = 0; n < 7; n++) b[n] = Boolean.parseBoolean(p[n]);
                frames.add(new Frame(new PlayerInput(b[0], b[1], b[2], b[3], b[4], b[5], b[6]),
                        Float.parseFloat(p[7]), Float.parseFloat(p[8])));
            }
        } catch (Exception e) {
            frames.clear();
            e.printStackTrace();
        }
    }
}
