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

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConfigVersionTest {
    private static final String RELEASE = "1.30.6-paper26.3.1";

    @Test
    void acceptsReviewedMarkersWithoutAccessToPluginOrOperatorFiles() throws IOException {
        try (InputStream input = getClass().getResourceAsStream("/plugin.yml")) {
            assertNotNull(input);
            Map<String, Object> descriptor = new Yaml().load(input);
            assertEquals(RELEASE, descriptor.get("version"));
        }
        for (String version : List.of("1.30.5", "1.30.5-paper26.3.1", "1.30.6", RELEASE)) {
            assertDoesNotThrow(() -> ConfigUtil.requireCompatibleVersion(version, RELEASE));
        }
    }

    @Test
    void incompatibleVersionsStopBeforeRunningAnUnreviewedMigration() {
        for (String version : List.of("1.30.4", "1.30.7", "1.30.5/unknown", "", "private-operator-value")) {
            var error = assertThrows(IllegalStateException.class,
                    () -> ConfigUtil.requireCompatibleVersion(version, RELEASE));
            assertFalse(error.getMessage().contains("private-operator-value"));
        }
        assertThrows(IllegalStateException.class, () -> ConfigUtil.requireCompatibleVersion(null, RELEASE));
        assertThrows(IllegalStateException.class, () -> ConfigUtil.requireCompatibleVersion("1.30.5", "1.30.7"));
    }
}
