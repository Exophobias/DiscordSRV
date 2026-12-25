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

package github.scarsz.discordsrv.commands;

import github.scarsz.discordsrv.DiscordSRV;
import github.scarsz.discordsrv.util.GamePermissionUtil;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.lang.reflect.Method;
import java.util.*;

public class CommandHelp {
    private record Entry(String form, String description) {}

    @Command(commandNames = { "?", "help" },
            helpMessage = "Show permitted commands", permission = "discordsrv.help",
            usageExample = "help [page|staff]")
    public static void execute(CommandSender sender, String[] args) {
        show(sender, args, DiscordSRV.getPlugin().getCommandManager().getCommands());
    }

    public static boolean hasStaff(CommandSender sender, Map<String, Method> commands) {
        return !entries(sender, commands, true).isEmpty();
    }

    private static List<Entry> entries(CommandSender sender, Map<String, Method> commands, boolean staff) {
        List<Entry> result = new ArrayList<>();
        commands.values().stream().distinct()
                .sorted(Comparator.comparing(method -> method.getAnnotation(Command.class).commandNames()[0].equals("debugger")
                        ? "zzdebug" : method.getAnnotation(Command.class).commandNames()[0]))
                .forEach(method -> {
                    Command command = method.getAnnotation(Command.class);
                    if (!GamePermissionUtil.hasPermission(sender, command.permission())) return;
                    String name = command.commandNames()[0];
                    boolean isStaff = !Set.of("?", "help", "link", "linked", "unlink").contains(name);
                    if (isStaff == staff) {
                        String form = switch (name) {
                            case "?", "help" -> "help [page]";
                            case "broadcast", "bcast" -> name + " [#channel] <message>";
                            case "language" -> "language <language> [-confirm]";
                            case "debugger" -> "debugger [start|stop|upload]";
                            default -> name;
                        };
                        result.add(new Entry(form, command.helpMessage()));
                    }
                    if (staff && name.equals("link") && GamePermissionUtil.hasPermission(sender, "discordsrv.link.others")) {
                        result.add(new Entry("link <player> <Discord user>", "Link another player to a Discord account"));
                    }
                    if (staff && Set.of("linked", "unlink").contains(name)
                            && sender.hasPermission("discordsrv." + name + ".others")) {
                        result.add(new Entry(name + " <player>", name.equals("linked")
                                ? "Show another player's Discord account" : "Remove another player's Discord link"));
                    }
                });
        return result;
    }

    public static void show(CommandSender sender, String[] args, Map<String, Method> commands) {
        List<Entry> player = entries(sender, commands, false);
        List<Entry> staff = entries(sender, commands, true);
        boolean directStaff = args.length > 0 && args[0].equalsIgnoreCase("staff");
        if (directStaff && staff.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to use these commands.");
            return;
        }
        int ordinaryPages = (player.size() + 7) / 8;
        int total = ordinaryPages + (staff.size() + 7) / 8;
        if (total == 0) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to use these commands.");
            return;
        }
        int requested = 1;
        try {
            if (args.length > (directStaff ? 1 : 0)) requested = Integer.parseInt(args[directStaff ? 1 : 0]);
        } catch (NumberFormatException ignored) { }
        int page = directStaff ? ordinaryPages + Math.clamp(requested, 1, total - ordinaryPages) : requested;
        page = Math.max(1, Math.min(total, page));
        boolean staffPage = page > ordinaryPages;
        List<Entry> section = staffPage ? staff : player;
        int offset = ((staffPage ? page - ordinaryPages : page) - 1) * 8;
        sender.sendMessage(ChatColor.DARK_GRAY + "  ---------- " + ChatColor.GREEN + "DiscordSRV"
                + (staffPage ? " Staff" : "") + (total > 1 ? ChatColor.DARK_GRAY + " (" + ChatColor.WHITE
                + page + ChatColor.DARK_GRAY + "/" + ChatColor.WHITE + total + ChatColor.DARK_GRAY + ")" : "")
                + ChatColor.DARK_GRAY + " ----------");
        for (Entry entry : section.subList(offset, Math.min(section.size(), offset + 8))) {
            sender.sendMessage(ChatColor.GREEN + "/discord " + entry.form() + ChatColor.DARK_GRAY
                    + " - " + ChatColor.GRAY + entry.description());
        }
        sender.sendMessage(ChatColor.DARK_GRAY + (page < total ? "  ---------- " + ChatColor.GREEN
                + "/discord help " + (page + 1) + ChatColor.GRAY + " for more" + ChatColor.DARK_GRAY
                + " ----------" : "  ----------------------------------------"));
    }
}
