package com.dupemod;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.item.ItemStack;

public class DupeMod implements ModInitializer {

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("dupe")
                        // Same permission level as /give. Delete this line to let everyone use it.
                        .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                        .executes(DupeMod::dupe)));
    }

    private static int dupe(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        ItemStack held = player.getMainHandItem();

        if (held.isEmpty()) {
            source.sendFailure(Component.literal("Hold an item in your main hand first."));
            return 0;
        }

        final int amount = held.getCount();
        final Component name = held.getHoverName();

        // Copy of the stack (keeps enchantments, names, shulker contents, etc.).
        // The inventory fills the held stack first, then other partial stacks, then empty slots.
        ItemStack extra = held.copy();
        player.getInventory().add(extra);

        // Inventory full? Drop whatever didn't fit at the player's feet.
        if (!extra.isEmpty()) {
            player.drop(extra, false);
        }

        source.sendSuccess(() -> Component.literal("Duplicated " + amount + "x ").append(name), false);
        return Command.SINGLE_SUCCESS;
    }
}
