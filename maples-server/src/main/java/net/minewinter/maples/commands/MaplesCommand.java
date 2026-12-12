package net.minewinter.maples.commands;

import net.minecraft.server.MinecraftServer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class MaplesCommand extends Command {

    public MaplesCommand(final String name) {
        super(name);
        this.description = "Maples related commands";
        this.usageMessage = "/maples";
    }

    @Override
    public boolean execute(final CommandSender sender, final String commandLabel, final String[] args) {
        final @Nullable Command redirect = MinecraftServer.getServer().server.getCommandMap().getCommand("version");
        if (redirect != null) {
            redirect.execute(sender, "maples", new String[0]);
        }
        return true;
    }
}
