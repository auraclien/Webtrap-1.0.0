package com.foldcraft.webtrap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public class WebTrapClient implements ClientModInitializer {
    private static KeyMapping key;

    @Override
    public void onInitializeClient() {
        key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.webtrap.place",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "category.webtrap"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) {
                if (client.player != null && client.level != null && client.gameMode != null) {
                    int slot = -1;
                    for (int i = 0; i < 9; i++) {
                        ItemStack stack = client.player.getInventory().getItem(i);
                        if (stack.getItem() == Items.COBWEB) {
                            slot = i;
                            break;
                        }
                    }

                    if (slot != -1) {
                        int oldSlot = client.player.getInventory().selected;
                        client.player.getInventory().selected = slot;

                        BlockPos pos = client.player.blockPosition();
                        Vec3 hitVec = new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                        BlockHitResult hitResult = new BlockHitResult(hitVec, Direction.UP, pos, false);

                        client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, hitResult);
                        client.player.swing(InteractionHand.MAIN_HAND);

                        client.player.getInventory().selected = oldSlot;
                    }
                }
            }
        });
    }
}
