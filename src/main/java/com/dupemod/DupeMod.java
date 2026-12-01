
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
import net.minecraft.world.item.ItemStack;

public class DupeMod implements ModInitializer {

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("dupe")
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

        ItemStack extra = held.copy();
        player.getInventory().add(extra);

        if (!extra.isEmpty()) {
            player.drop(extra, false);
        }

        source.sendSuccess(() -> Component.literal("Duplicated " + amount + "x ").append(name), false);
        return Command.SINGLE_SUCCESS;
    }
}
