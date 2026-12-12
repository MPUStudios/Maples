package net.minewinter.maples.commands;

import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.PaperCommand;
import io.papermc.paper.command.PaperMSPTCommand;
import io.papermc.paper.command.PaperPluginsCommand;
import io.papermc.paper.command.PaperVersionCommand;
import io.papermc.paper.command.brigadier.CommandRegistrationFlag;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import org.bukkit.command.Command;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@DefaultQualifier(NonNull.class)
public final class MaplesCommands {

    private MaplesCommands() {
    }

    private static final Map<String, Command> COMMANDS = new HashMap<>();

    public static void registerCommands(final MinecraftServer server) {
        COMMANDS.put("maples", new MaplesCommand("maples"));

        COMMANDS.forEach((s, command) -> {
            server.server.getCommandMap().register(s, "maples", command);
        });
    }
}
