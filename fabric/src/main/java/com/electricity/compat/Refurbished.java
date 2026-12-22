package com.electricity.compat;

import com.electricity.block.OutletBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.IProcessingBlock;
import com.mrcrayfish.furniture.refurbished.electricity.Connection;
import com.mrcrayfish.furniture.refurbished.electricity.IElectricityNode;
import com.mrcrayfish.furniture.refurbished.electricity.IModuleNode;
import com.mrcrayfish.furniture.refurbished.electricity.ISourceNode;
import com.electricity.block.DeviceBlock;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Seule classe qui touche au mod Refurbished. */
final class Refurbished {
    private Refurbished() {}

    static boolean module(BlockEntity be) { return be instanceof IModuleNode; }

    static void power(BlockEntity be) {
        if (be instanceof IModuleNode m) m.setNodeReceivingPower(true);
    }

    static OutletBlockEntity outlet(BlockPos p, BlockState s) { return new Outlet(p, s); }

    /** Puissance d'un meuble, d'après son nom ; un appareil qui ne travaille pas reste en veille. */
    static double watts(BlockEntity be) {
        String id = BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock()).getPath();
        if (be instanceof IProcessingBlock b && b.getProcessingTime() <= 0) return 3;
        if (id.contains("fridge") || id.contains("freezer")) return 120;
        if (id.contains("stove") || id.contains("oven")) return 2200;
        if (id.contains("microwave")) return 900;
        if (id.contains("toaster")) return 850;
        if (id.contains("dishwasher")) return 1800;
        if (id.contains("washing")) return 2000;
        if (id.contains("recycle")) return 300;
        if (id.contains("range_hood")) return 70;
        if (id.contains("fan")) return 60;
        if (id.contains("computer")) return 120;
        if (id.contains("television")) return 90;
        if (id.contains("lightswitch") || id.contains("doorbell")) return 1;
        if (id.contains("lamp") || id.contains("light")) return 12;
        return 50;
    }

    /** Notre prise, vue par Refurbished comme une source : ses meubles s'y relient avec sa propre clé. */
    static final class Outlet extends OutletBlockEntity implements ISourceNode {
        private final Set<Connection> connections = new HashSet<>();

        Outlet(BlockPos p, BlockState s) { super(p, s); }

        @Override public BlockPos getNodePosition() { return worldPosition; }
        @Override public Level getNodeLevel() { return level; }
        @Override public BlockEntity getNodeOwner() { return this; }
        @Override public boolean isNodePowered() { return live; }
        @Override public void setNodePowered(boolean on) {}
        @Override public Set<Connection> getNodeConnections() { return connections; }

        @Override
        public List<BlockPos> appliances() {
            List<BlockPos> out = new ArrayList<>();
            for (Connection c : connections) out.add(c.getPosA().equals(worldPosition) ? c.getPosB() : c.getPosA());
            return out;
        }

        // Nos disjoncteurs protègent la prise ; la surcharge de Refurbished ne s'applique pas.
        @Override public void setNodeOverloaded(boolean on) {}
        @Override public boolean isNodeOverloaded() { return false; }

        @Override
        public AABB getNodeInteractBox() {
            double x = 0.5 - 0.32 * getBlockState().getValue(DeviceBlock.FACING).getStepX(), z = 0.5 - 0.32 * getBlockState().getValue(DeviceBlock.FACING).getStepZ();
            return new AABB(x - 0.19, 0.31, z - 0.19, x + 0.19, 0.69, z + 0.19);
        }

        @Override
        protected double furniture() {
            double w = 0;
            for (IElectricityNode n : searchNodeNetwork(false).nodes()) w += Refurbished.watts(n.getNodeOwner());
            return w;
        }

        @Override
        protected void saveAdditional(CompoundTag t) {
            super.saveAdditional(t);
            writeNodeNbt(t);
        }

        @Override
        public void load(CompoundTag t) {
            readNodeNbt(t);
            super.load(t);
        }
    }
}
