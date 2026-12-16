package de.elytratracker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public class ElytraTracker implements ClientModInitializer {
    private boolean active = false;
    private int ticks = 0;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("elytratracker").executes(context -> {
                active = !active;
                context.getSource().sendFeedback(Text.literal("Elytra-Tracker " + (active ? "an" : "aus")));
                return 1;
            })));

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient client) {
        if (!active || client.player == null || client.world == null || ++ticks % 10 != 0) return;

        Entity nearest = null;
        int count = 0;
        for (Entity entity : client.world.getEntities()) {
            if (entity == client.player || !hasElytra(entity)) continue;
            count++;
            if (nearest == null || client.player.distanceTo(entity) < client.player.distanceTo(nearest)) {
                nearest = entity;
            }
        }

        String message = "Keine Elytra in der Nähe";
        if (nearest != null) {
            BlockPos pos = nearest.getBlockPos();
            message = "Elytra: X " + pos.getX() + " Y " + pos.getY() + " Z " + pos.getZ()
                + " (" + (int) client.player.distanceTo(nearest) + " Blöcke, gesamt: " + count + ")";
        }
        client.player.sendMessage(Text.literal(message), true);
    }

    // Item-Rahmen, liegende Items, Spieler/Mobs/Rüstungsständer mit Elytra
    private boolean hasElytra(Entity entity) {
        if (entity instanceof ItemFrameEntity frame) return frame.getHeldItemStack().isOf(Items.ELYTRA);
        if (entity instanceof ItemEntity item) return item.getStack().isOf(Items.ELYTRA);
        if (entity instanceof LivingEntity living) return living.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
        return false;
    }
}
