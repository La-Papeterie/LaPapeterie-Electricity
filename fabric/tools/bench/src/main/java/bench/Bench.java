package bench;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/** Banc de test : exécute bench-cmd.txt (dossier du jeu) ligne par ligne, écrit dans bench-out.txt. Outil de développement, jamais livré. */
public class Bench implements ClientModInitializer {
    private final ArrayDeque<String> todo = new ArrayDeque<>();
    private int wait;
    private boolean moved;
    private String fps;
    private long until, last;
    private final float[] frames = new float[200000];
    private int n;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        WorldRenderEvents.END.register(ctx -> frame());
    }

    private static Path dir() { return Minecraft.getInstance().gameDirectory.toPath(); }

    private static void out(String s) {
        try {
            Files.writeString(dir().resolve("bench-out.txt"), s + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void frame() {
        long now = System.nanoTime();
        if (fps != null) {
            if (last != 0 && n < frames.length) frames[n++] = (now - last) / 1e6F;
            if (now > until && n > 1) {
                float[] f = Arrays.copyOf(frames, n);
                double sum = 0;
                for (float v : f) sum += v;
                Arrays.sort(f);
                out(String.format(Locale.ROOT, "fps %s moyenne=%.1f mediane=%.1f pire_1%%=%.1f", fps, 1000.0 * n / sum, 1000.0 / f[n / 2], 1000.0 / f[n - 1 - n / 100]));
                fps = null;
            }
        }
        last = now;
    }

    private void tick(Minecraft mc) {
        if (!moved && mc.getWindow() != null) {
            moved = true;
            GLFW.glfwSetWindowPos(mc.getWindow().getWindow(), -4000, 100);
        }
        try {
            if (mc.player == null || mc.level == null) return;
            Path p = dir().resolve("bench-cmd.txt");
            if (todo.isEmpty() && Files.exists(p)) {
                List<String> lines = Files.readAllLines(p);
                Files.delete(p);
                todo.addAll(lines);
            }
            if (wait > 0) {
                wait--;
                return;
            }
            while (!todo.isEmpty() && wait == 0 && fps == null) run(mc, todo.poll().trim());
        } catch (Throwable e) {
            out("ERREUR " + e + " " + (e.getStackTrace().length > 0 ? e.getStackTrace()[0] : ""));
        }
    }

    private static double num(String s) { return Double.parseDouble(s); }

    private static BlockPos at(String[] v) { return new BlockPos(Integer.parseInt(v[0]), Integer.parseInt(v[1]), Integer.parseInt(v[2])); }

    private void run(Minecraft mc, String line) throws Exception {
        if (line.isEmpty() || line.startsWith("#")) return;
        String[] a = line.split(" ", 2);
        String arg = a.length > 1 ? a[1] : "";
        String[] v = arg.split(" ");
        switch (a[0]) {
            case "cmd" -> mc.player.connection.sendCommand(arg);
            case "wait" -> wait = Integer.parseInt(arg);
            case "look" -> {
                mc.player.setYRot((float) num(v[0]));
                mc.player.setXRot((float) num(v[1]));
            }
            case "fly" -> {
                mc.player.getAbilities().flying = true;
                mc.player.onUpdateAbilities();
            }
            case "shot" -> {
                new File(mc.gameDirectory, "screenshots").mkdirs();
                Screenshot.grab(mc.gameDirectory, arg + ".png", mc.getMainRenderTarget(), c -> {});
                wait = 3;
            }
            case "hud" -> mc.options.hideGui = arg.equals("0");
            case "sneak" -> mc.options.keyShift.setDown(arg.equals("1"));
            case "slot" -> mc.player.getInventory().selected = Integer.parseInt(arg);
            // use x y z face [dx dy dz] : clic droit sur un bloc, au point donné dans le bloc
            case "use" -> {
                BlockPos pos = at(v);
                Direction d = Direction.byName(v[3]);
                Vec3 p = v.length > 6 ? Vec3.atLowerCornerOf(pos).add(num(v[4]), num(v[5]), num(v[6])) : Vec3.atCenterOf(pos).add(Vec3.atLowerCornerOf(d.getNormal()).scale(0.5));
                out("use " + arg + " -> " + mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(p, d, pos, false)));
            }
            case "block" -> out("block " + arg + " = " + mc.level.getBlockState(at(v)));
            case "be" -> {
                var be = mc.level.getBlockEntity(at(v));
                out("be " + arg + " = " + (be == null ? "rien" : be.saveWithoutMetadata()));
            }
            // click x y [x2 y2] : clic d'écran (et glissement), en fraction de la fenêtre
            case "click" -> {
                double w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight(), x = num(v[0]) * w, y = num(v[1]) * h;
                if (mc.screen != null) {
                    mc.screen.mouseClicked(x, y, 0);
                    if (v.length > 3 && mc.screen != null) mc.screen.mouseDragged(num(v[2]) * w, num(v[3]) * h, 0, 1, 1);
                    if (mc.screen != null) mc.screen.mouseReleased(x, y, 0);
                }
            }
            // scroll x y crans : molette (négatif = vers le bas)
            case "scroll" -> {
                if (mc.screen != null) mc.screen.mouseScrolled(num(v[0]) * mc.getWindow().getGuiScaledWidth(), num(v[1]) * mc.getWindow().getGuiScaledHeight(), num(v[2]));
            }
            case "type" -> {
                for (char c : arg.toCharArray()) if (mc.screen != null) mc.screen.charTyped(c, 0);
            }
            case "key" -> {
                if (mc.screen != null) mc.screen.keyPressed(Integer.parseInt(arg), 0, 0);
            }
            case "objet" -> out("objet " + mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND));
            case "gui" -> mc.setScreen(arg.equals("inv") ? new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(mc.player, mc.player.connection.enabledFeatures(), true) : null);
            case "screen" -> out("screen " + (mc.screen == null ? "aucun" : mc.screen.getClass().getName()));
            case "scale" -> {
                mc.options.guiScale().set(Integer.parseInt(arg));
                mc.resizeDisplay();
            }
            // wifi x y z : téléphone connecté à cette box ; phone <appli>
            case "wifi" -> {
                var c = Class.forName("com.minephone.client.ClientPhone");
                ((net.minecraft.nbt.CompoundTag) c.getMethod("settings").invoke(null)).putLong("wifiBox", at(v).asLong());
                out("wifi " + c.getMethod("wifiConnected").invoke(null));
            }
            case "phone" -> mc.setScreen((net.minecraft.client.gui.screens.Screen) Class.forName("com.minephone.client.gui.PhoneScreen").getMethod("openApp", String.class, String.class).invoke(null, v[0], v.length > 1 ? v[1] : ""));
            // reseau <action> {nbt} : même envoi que les écrans du téléphone ; applis : liste installée ; accueil du téléphone
            case "reseau" -> Class.forName("com.minephone.client.ClientWifi").getMethod("send", String.class, net.minecraft.nbt.CompoundTag.class).invoke(null, v[0], net.minecraft.nbt.TagParser.parseTag(arg.substring(v[0].length() + 1)));
            case "applis" -> out("applis " + Class.forName("com.minephone.client.ClientPhone").getMethod("apps").invoke(null) + " wifi=" + Class.forName("com.minephone.client.ClientPhone").getMethod("wifiConnected").invoke(null));
            case "accueil" -> mc.setScreen((net.minecraft.client.gui.screens.Screen) Class.forName("com.minephone.client.gui.PhoneScreen").getConstructor().newInstance());
            case "iris" -> {
                Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                Object conf = api.getMethod("getConfig").invoke(api.getMethod("getInstance").invoke(null));
                Class.forName("net.irisshaders.iris.api.v0.IrisApiConfig").getMethod("setShadersEnabledAndApply", boolean.class).invoke(conf, arg.equals("on"));
            }
            case "fps" -> {
                n = 0;
                last = 0;
                until = System.nanoTime() + (long) (num(v[1]) * 1e9);
                fps = v[0];
            }
            // champ <classe> <champ statique> <true|false> : coupe un morceau de rendu, pour mesurer son coût
            case "champ" -> {
                var f = Class.forName(v[0]).getDeclaredField(v[1]);
                f.setAccessible(true);
                f.setBoolean(null, Boolean.parseBoolean(v[2]));
            }
            case "say" -> out(arg);
            case "quit" -> mc.stop();
            default -> out("inconnu : " + line);
        }
    }
}
