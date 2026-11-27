package com.foldcraft.webtrap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class WebTrapClient implements ClientModInitializer {
    private static KeyBinding key;

    @Override
    public void onInitializeClient() {
        key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.webtrap.place",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "category.webtrap"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) {
                if (client.player != null && client.world != null && client.interactionManager != null) {
                    int slot = -1;
                    for (int i = 0; i < 9; i++) {
                        ItemStack stack = client.player.getInventory().getStack(i);
                        if (stack.getItem() == Items.COBWEB) {
                            slot = i;
                            break;
                        }
                    }

                    if (slot != -1) {
                        int oldSlot = client.player.getInventory().selectedSlot;
                        client.player.getInventory().selectedSlot = slot;

                        BlockPos pos = client.player.getBlockPos();
                        Vec3d hitVec = new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                        BlockHitResult hitResult = new BlockHitResult(hitVec, Direction.UP, pos, false);

                        client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hitResult);
                        client.player.swingHand(Hand.MAIN_HAND);

                        client.player.getInventory().selectedSlot = oldSlot;
                    }
                }
            }
        });
    }
}
