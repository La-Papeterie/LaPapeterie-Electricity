package com.electricity.compat;

import com.electricity.block.OutletBlockEntity;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Lien avec les meubles électriques de MrCrayfish (Refurbished), s'ils sont installés. */
public final class Furniture {
    public static final boolean LOADED = FabricLoader.getInstance().isModLoaded("refurbished_furniture");

    private Furniture() {}

    /** Un meuble à alimenter se trouve-t-il là ? */
    public static boolean is(BlockGetter level, BlockPos p) { return LOADED && Refurbished.module(level.getBlockEntity(p)); }

    public static double watts(BlockEntity be) { return LOADED && be != null ? Refurbished.watts(be) : 0; }

    /** À appeler à chaque tick : le meuble oublie son alimentation d'un tick à l'autre. */
    public static void power(Level level, BlockPos p) {
        if (LOADED && level.isLoaded(p)) Refurbished.power(level.getBlockEntity(p));
    }

    public static OutletBlockEntity outlet(BlockPos p, BlockState s) { return LOADED ? Refurbished.outlet(p, s) : new OutletBlockEntity(p, s); }
}
