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

package github.scarsz.discordsrv.util;

import github.scarsz.configuralize.Provider;
import github.scarsz.configuralize.Source;
import github.scarsz.discordsrv.DiscordSRV;

import java.util.*;

public class ConfigUtil {

    // Keep the public entry point. Only comments changed between the two releases.
    // The upstream migrator moves six operator files aside, including bot credentials.
    public static void migrate() {
        requireCompatibleVersion(DiscordSRV.config().getString("ConfigVersion"),
                DiscordSRV.getPlugin().getDescription().getVersion());
    }

    static void requireCompatibleVersion(String configVersion, String pluginVersion) {
        if (pluginVersion.equals(configVersion)) return;
        if ("1.30.6-paper26.3.1".equals(pluginVersion) && configVersion != null
                && Set.of("1.30.5", "1.30.5-paper26.3.1", "1.30.6").contains(configVersion)) return;
        throw new IllegalStateException("Unsupported DiscordSRV ConfigVersion. Review the configuration before startup.");
    }

    public static void logMissingOptions() {
        for (Map.Entry<Source, Provider> entry : DiscordSRV.config().getSources().entrySet()) {
            Set<String> keys;
            try {
                keys = getAllKeys(entry.getValue().getDefaults().asMap());
                keys.removeAll(getAllKeys(entry.getValue().getValues().asMap()));
            } catch (Throwable t) {
                DiscordSRV.error("Failed to check " + entry.getKey().getResourceName() + " for missing options, is it broken?", t);
                continue;
            }

            for (String missing : keys) {
                // ignore map entries
                if (missing.contains(".")) continue;

                DiscordSRV.warning("Config key " + missing + " is missing from the " + entry.getKey().getResourceName() + ".yml. Using the default value of " + entry.getValue().getDefaults().dget(missing).asObject());
            }
        }
    }

    public static Set<String> getAllKeys(Map<String, Object> map) {
        return getAllKeys(map, null);
    }
    public static Set<String> getAllKeys(Map<String, Object> map, String prefix) {
        Set<String> keys = new HashSet<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = (prefix != null ? prefix + "." : "") + entry.getKey();
            keys.add(key);

            if (entry.getValue() instanceof Map) keys.addAll(getAllKeys((Map) entry.getValue(), key));
        }
        return keys;
    }

}
