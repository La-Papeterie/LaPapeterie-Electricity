package com.electricity.compat;

import com.electricity.ElectricityMod;
import com.electricity.block.CableBlock;
import com.electricity.block.DeviceBlock;
import com.electricity.block.LampBlockEntity;
import com.electricity.block.LampStyle;
import com.electricity.block.StripBlock;
import com.electricity.grid.Solver;
import com.electricity.item.Bulb;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Salles de cinéma de Quality of Life : nos luminaires suivent la régie (séance, pause, générique), en restant alimentés par le réseau.
 * Leur ordinateur les montre dans son logiciel de gestion comme les anciennes lampes de cinéma, que les nôtres remplacent.
 */
public final class Cinema {
    public static final boolean LOADED = FabricLoader.getInstance().isModLoaded("multimedia");
    /** Anciennes lampes de cinéma et le luminaire qui remplace chacune. */
    private static final Map<String, LampStyle> OLD = Map.of("cinema_led_step", LampStyle.LED_STEP, "cinema_led_cornice", LampStyle.LED_CORNICE, "cinema_sconce", LampStyle.WALL_CYLINDER, "cinema_downlight", LampStyle.CEILING_SPOT);

    private Cinema() {}

    public static void init() {
        if (!LOADED) return;
        // Les anciennes lampes ne se fabriquent plus et quittent l'onglet créatif ; celles déjà posées continuent de marcher.
        ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB, new ResourceLocation("multimedia", "tv")))
                .register(e -> {
                    e.getDisplayStacks().removeIf(s -> old(BuiltInRegistries.ITEM.getKey(s.getItem())));
                    e.getSearchTabStacks().removeIf(s -> old(BuiltInRegistries.ITEM.getKey(s.getItem())));
                });
        ServerLifecycleEvents.SERVER_STARTED.register(Cinema::recipes);
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, m, ok) -> recipes(server));
    }

    private static boolean old(ResourceLocation id) { return id.getNamespace().equals("multimedia") && OLD.containsKey(id.getPath()); }

    private static void recipes(MinecraftServer server) {
        var m = server.getRecipeManager();
        var keep = m.getRecipes().stream().filter(r -> !old(r.getId())).toList();
        if (keep.size() < m.getRecipes().size()) m.replaceRecipes(new ArrayList<>(keep));
    }

    /** Cet ordinateur gère-t-il une salle ? Vrai aussi si son chunk n'est pas chargé : dans le doute, la lampe garde sa salle. */
    public static boolean exists(Level level, BlockPos pc) { return LOADED && (!level.isLoaded(pc) || Room.of(level.getBlockEntity(pc)) != null); }

    public static boolean computer(BlockEntity be) { return LOADED && Room.of(be) != null; }

    /** Ruban de cinéma qu'on vient de poser : il rejoint la salle la plus proche. */
    public static void placed(Level level, LampBlockEntity lamp) {
        BlockPos pc = LOADED ? Room.nearest(level, lamp.getBlockPos()) : null;
        if (pc != null) link(level, pc, lamp);
    }

    public static boolean near(BlockPos pc, BlockPos p) { return LOADED && Room.near(pc, p); }

    /** Relie à la salle une lampe, ou toute sa ligne de rubans. */
    public static void link(Level level, BlockPos pc, LampBlockEntity lamp) {
        for (LampBlockEntity l : lamp.run()) l.join(pc.immutable());
        Room.follow(level, pc, lamp.run());
    }

    private static List<LampBlockEntity> lamps(Level level, BlockPos pc) {
        List<LampBlockEntity> out = new ArrayList<>();
        for (GlobalPos g : LampBlockEntity.LOADED) if (g.dimension() == level.dimension() && Room.near(pc, g.pos()) && level.isLoaded(g.pos()) && level.getBlockEntity(g.pos()) instanceof LampBlockEntity l) out.add(l);
        return out;
    }

    // ---------------------------------------------------------------- appelé par la régie (compat.mixin.CinemaServerMixin)

    /** Toutes les 8 ticks : les lampes de la salle prennent le niveau de l'étape en cours. */
    public static void follow(ServerLevel level, BlockPos pc) { Room.follow(level, pc, lamps(level, pc)); }

    /** L'ordinateur est retiré : ses lampes redeviennent libres. */
    public static void release(Level level, BlockPos pc) { for (LampBlockEntity l : lamps(level, pc)) if (pc.equals(l.cinema)) l.join(null); }

    /** Bouton « Relier les appareils proches » : les rubans de cinéma, et les lampes de la même pièce fermée (jamais celles des voisins). */
    public static int detect(Level level, BlockPos pc) {
        int n = 0;
        var room = inside(level, pc);
        for (LampBlockEntity l : lamps(level, pc)) if (l.cinema == null && (l.style().strip() || room.contains(l.getBlockPos().asLong()))) {
            link(level, pc, l);
            n++;
        }
        return n;
    }

    /**
     * Cases d'air de la salle, de proche en proche depuis son écran, ses enceintes et ses rubans (l'ordinateur peut être dans une cabine).
     * Une porte arrête la recherche ; un départ dehors ou dans une pièce ouverte ne compte pas.
     */
    private static LongSet inside(Level level, BlockPos pc) {
        List<BlockPos> starts = new ArrayList<>(Room.parts(level, pc));
        for (LampBlockEntity l : lamps(level, pc)) if (pc.equals(l.cinema)) starts.add(l.getBlockPos());
        if (starts.isEmpty()) starts.add(pc);
        LongSet room = new LongOpenHashSet(), tried = new LongOpenHashSet();
        for (BlockPos p : starts) {
            if (tried.contains(p.asLong())) continue;
            LongSet seen = flood(level, pc, p);
            tried.addAll(seen);
            if (seen.size() < MAX_CELLS) room.addAll(seen);
        }
        return room;
    }

    private static final int MAX_CELLS = 60_000;

    /** Cases d'air reliées à celle-ci ; au moins MAX_CELLS si la pièce n'est pas fermée. */
    private static LongSet flood(Level level, BlockPos pc, BlockPos start) {
        LongSet seen = new LongOpenHashSet();
        var queue = new java.util.ArrayDeque<BlockPos>(List.of(start));
        seen.add(start.asLong());
        while (!queue.isEmpty() && seen.size() < MAX_CELLS) {
            BlockPos p = queue.poll();
            for (Direction d : Direction.values()) {
                BlockPos o = p.relative(d);
                // Hors de portée de l'ordinateur : bord de la recherche, sans plus.
                if (!Room.near(pc, o) || seen.contains(o.asLong()) || !level.isLoaded(o)) continue;
                BlockState s = level.getBlockState(o);
                if (CableBlock.wall(s, level, o) || s.hasProperty(BlockStateProperties.OPEN)) continue;
                seen.add(o.asLong());
                queue.add(o);
            }
        }
        return seen;
    }

    /** Demande du logiciel de gestion, déjà autorisée. Faux si elle ne concerne pas un de nos luminaires. */
    public static boolean device(Level level, BlockPos pc, String action, JsonObject j) {
        BlockPos p = BlockPos.of(j.get("d").getAsLong());
        if (!Room.near(pc, p) || !level.isLoaded(p) || !(level.getBlockEntity(p) instanceof LampBlockEntity lamp)) return false;
        var t = new net.minecraft.nbt.CompoundTag();
        switch (action) {
            case "link" -> {
                if (j.get("on").getAsBoolean()) link(level, pc, lamp);
                else for (LampBlockEntity l : lamp.run()) l.join(null);
            }
            case "dname" -> t.putString("name", j.get("v").getAsString());
            case "light" -> {
                for (LampBlockEntity l : lamp.run()) l.zone = Math.max(0, Math.min(1, j.get("z").getAsInt()));
                if (pc.equals(lamp.cinema)) Room.follow(level, pc, lamp.run());
                t.putInt("bri", j.get("t").getAsInt());
                int rgb = j.get("rgb").getAsInt() & 0xFFFFFF, k = Bulb.kelvin(rgb);
                // La page renvoie toujours la couleur, même quand on ne touche qu'à l'intensité.
                if (rgb != lamp.color()) t.putInt(k > 0 ? "k" : "rgb", k > 0 ? k : rgb);
            }
            default -> {}
        }
        if (!t.isEmpty()) lamp.apply(t);
        return true;
    }

    // ---------------------------------------------------------------- logiciel de gestion, côté joueur

    /** Ajoute nos luminaires à la liste « Lampes » : ceux de la salle, et les quarante plus proches parmi les autres. */
    public static void list(Iterable<LampBlockEntity> loaded, BlockPos pc, JsonArray lights) {
        List<LampBlockEntity> all = new ArrayList<>();
        for (LampBlockEntity l : loaded) if (!l.isRemoved() && Room.near(pc, l.getBlockPos()) && l.first()) all.add(l);
        // Ordre fixe : une ligne ne bouge pas sous la souris quand on relie ou retire une lampe.
        all.sort(Comparator.comparingDouble((LampBlockEntity l) -> l.getBlockPos().distSqr(pc)).thenComparingLong(l -> l.getBlockPos().asLong()));
        int free = 0;
        for (LampBlockEntity l : all) {
            boolean in = pc.equals(l.cinema);
            if (!in && ++free > 40) continue;
            BlockPos p = l.getBlockPos();
            String name = l.name.isEmpty() ? l.getBlockState().getBlock().getName().getString() : l.name;
            if (l.bulb == Bulb.NONE) name += " · sans ampoule";
            else if (l.volts < Solver.MIN_VOLTS) name += " · pas de courant";
            JsonObject o = new JsonObject();
            o.addProperty("d", Long.toString(p.asLong()));
            o.addProperty("at", p.getX() + ", " + p.getY() + ", " + p.getZ());
            o.addProperty("in", in);
            o.addProperty("other", l.cinema != null && !in);
            o.addProperty("k", "LAMP");
            o.addProperty("z", l.zone);
            o.addProperty("t", l.bulb.smart ? l.bri : 100);
            o.addProperty("rgb", l.color());
            o.addProperty("n", name);
            lights.add(o);
        }
    }

    // ---------------------------------------------------------------- anciennes lampes posées

    /** La mallette change une ancienne lampe de cinéma en notre luminaire, avec sa salle, sa zone et sa couleur. */
    public static boolean convert(ServerLevel level, BlockPos pos, BlockState s) {
        LampStyle style = LOADED ? OLD.get(BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath()) : null;
        if (style == null || !old(BuiltInRegistries.BLOCK.getKey(s.getBlock()))) return false;
        Room.convert(level, pos, s, style);
        return true;
    }

    public static boolean isOld(BlockState s) { return LOADED && old(BuiltInRegistries.BLOCK.getKey(s.getBlock())); }

    /** Seul endroit qui touche aux classes du cinéma. */
    private static final class Room {
        static com.cinematv.cinema.CinemaRoom of(BlockEntity be) { return be instanceof com.cinematv.block.ClubDeviceBlockEntity c && c.cinema != null && c.cinema.enabled ? c.cinema : null; }

        static boolean near(BlockPos pc, BlockPos p) {
            int r = com.cinematv.cinema.CinemaServer.RANGE;
            return Math.abs(p.getX() - pc.getX()) <= r && Math.abs(p.getZ() - pc.getZ()) <= r && Math.abs(p.getY() - pc.getY()) <= com.cinematv.cinema.CinemaServer.RANGE_Y;
        }

        static BlockPos nearest(Level level, BlockPos p) {
            return com.cinematv.cinema.CinemaServer.around(level, p).stream().filter(b -> of(b) != null).map(BlockEntity::getBlockPos).min(Comparator.comparingDouble(b -> b.distSqr(p))).orElse(null);
        }

        /** Écrans, enceintes et équipements déjà reliés à la salle. */
        static List<BlockPos> parts(Level level, BlockPos pc) {
            return com.cinematv.cinema.CinemaServer.around(level, pc).stream().filter(b -> pc.equals(com.cinematv.cinema.CinemaServer.linked(b))).map(BlockEntity::getBlockPos).toList();
        }

        static void follow(Level level, BlockPos pc, List<LampBlockEntity> lamps) {
            var r = of(level.getBlockEntity(pc));
            if (r == null) return;
            // Même arrivée que le fondu de la salle : la lampe ne reçoit qu'un ordre par étape.
            int left = (int) Math.max(4, (r.fadeAt + r.fadeMs - System.currentTimeMillis()) / 50);
            for (LampBlockEntity l : lamps) if (pc.equals(l.cinema)) l.follow(r.to[l.zone] / 100F, left);
        }

        static void convert(ServerLevel level, BlockPos pos, BlockState s, LampStyle style) {
            if (!(level.getBlockEntity(pos) instanceof com.cinematv.block.CinemaDeviceBlockEntity d)) return;
            BlockPos room = d.room;
            int zone = d.zone, trim = d.trim, rgb = d.rgb;
            BlockState n = ElectricityMod.LAMPS.get(style).defaultBlockState().setValue(DeviceBlock.FACING, s.getValue(com.cinematv.block.CinemaDeviceBlock.FACING));
            if (n.hasProperty(StripBlock.BASE)) n = n.setValue(StripBlock.BASE, s.getValue(com.cinematv.block.CinemaDeviceBlock.BASE));
            level.setBlock(pos, n, 3);
            if (!(level.getBlockEntity(pos) instanceof LampBlockEntity l)) return;
            l.bulb = Bulb.LED;
            l.zone = zone;
            l.bri = Math.max(1, trim);
            int k = Bulb.kelvin(rgb);
            l.colored = k == 0;
            if (k > 0) l.kelvin = k;
            else l.rgb = rgb;
            if (room != null && exists(level, room)) link(level, room, l);
            else l.refresh();
        }
    }
}
