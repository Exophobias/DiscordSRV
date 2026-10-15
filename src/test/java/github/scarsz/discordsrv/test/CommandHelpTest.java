/*
 * DiscordSRV - https://github.com/DiscordSRV/DiscordSRV
 *
 * Copyright (C) 2016 - 2024 Austin "Scarsz" Shapiro
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this program.  If not, see
 * <http://www.gnu.org/licenses/gpl-3.0.html>.
 */

package github.scarsz.discordsrv.test;
import github.scarsz.discordsrv.commands.CommandHelp;
import github.scarsz.discordsrv.objects.managers.CommandManager;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class CommandHelpTest {
    private static CommandSender sender(Set<String> grants, List<String> output) {
        return (CommandSender) java.lang.reflect.Proxy.newProxyInstance(CommandSender.class.getClassLoader(),
                new Class<?>[]{CommandSender.class}, (proxy, method, args) -> {
                    if (method.getName().equals("hasPermission")) return grants.contains(args[0].toString());
                    if (method.getName().equals("sendMessage") && args[0] instanceof String line) { output.add(line); return null; }
                    if (method.getReturnType() == boolean.class) return false;
                    if (method.getReturnType() == int.class) return 0;
                    return null;
                });
    }

    @Test void ordinaryHelpAndUnknownRootCannotExposeStaffTools() {
        var manager = new CommandManager();
        var output = new ArrayList<String>();
        var sender = sender(Set.of("discordsrv.help", "discordsrv.link", "discordsrv.linked"), output);
        manager.handle(sender, null, new String[0]);
        assertTrue(String.join("\n", output).contains("/discord link"));
        assertFalse(String.join("\n", output).contains("reload"));
        assertFalse(CommandHelp.hasStaff(sender, manager.getCommands()));
        output.clear();
        manager.handle(sender, "nonsense", new String[0]);
        assertTrue(output.getFirst().contains("Unknown"));
        assertTrue(String.join("\n", output).contains("DiscordSRV"));
        output.clear();
        manager.handle(sender, "reload", new String[0]);
        assertEquals(1, output.size());
        assertTrue(output.getFirst().contains("permission"));
    }
    @Test void staffPagesAreSeparateAndClampAfterPermissionFiltering() {
        var manager = new CommandManager();
        var output = new ArrayList<String>();
        var sender = sender(Set.of("discordsrv.help", "discordsrv.link", "discordsrv.reload"), output);
        CommandHelp.show(sender, new String[]{"99"}, manager.getCommands());
        assertTrue(output.getFirst().contains("Staff"));
        assertTrue(String.join("\n", output).contains("/discord reload"));
        assertFalse(String.join("\n", output).contains("/discord link"));
        assertFalse(output.getLast().contains("for more"));
        output.clear();
        CommandHelp.show(sender, new String[]{"banana"}, manager.getCommands());
        assertFalse(output.getFirst().contains("Staff"));
    }
    @Test void directStaffHelpIsDeniedAndStaffOnlyHasNoEmptyPlayerPage() {
        var manager = new CommandManager();
        var output = new ArrayList<String>();
        CommandHelp.show(sender(Set.of("discordsrv.link"), output), new String[]{"staff"}, manager.getCommands());
        assertEquals(1, output.size());
        assertTrue(output.getFirst().contains("permission"));
        output.clear();
        CommandHelp.show(sender(Set.of("discordsrv.reload"), output), new String[]{"0"}, manager.getCommands());
        assertTrue(output.getFirst().contains("Staff"));
        assertEquals(3, output.size());
    }
}
