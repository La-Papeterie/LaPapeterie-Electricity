package com.electricity.compat;

import com.electricity.block.OutletBlockEntity;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.ElectricBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.electricity.IElectricityNode;

/** Dessin des nœuds et des liens de MrCrayfish sur nos prises. À n'appeler que si son mod est présent. */
public final class RefurbishedClient {
    private RefurbishedClient() {}

    public static void draw(OutletBlockEntity be) {
        if (be instanceof IElectricityNode n) ElectricBlockEntityRenderer.drawNodeAndConnections(n);
    }
}
