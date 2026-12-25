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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static github.scarsz.discordsrv.util.PlayerUtil.countPlayerFiles;
import static github.scarsz.discordsrv.util.PlayerUtil.convertTargetSelectors;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class PlayerUtilTest {

    @Test
    public void parseValidTargetSelectors() {
        assertEquals("Is it {TARGET} selector ?", convertTargetSelectors("Is it @a selector ?", null));
        assertEquals("Nested {TARGET}{TARGET}", convertTargetSelectors("Nested @e@r[limit=2]", null));
        assertEquals("End {TARGET}", convertTargetSelectors("End @r", null));
    }

    @Test
    public void parseInvalidTargetSelectors() {
        assertEquals("@e[team= @u @", convertTargetSelectors("@e[team= @u @", null));
        assertEquals("@everyone @ax", convertTargetSelectors("@everyone @ax", null));
    }

    @Test
    public void countsActualPlayerFilesAcrossLayouts(@TempDir Path root) throws IOException {
        Path primary = Files.createDirectories(root.resolve("dimensions/minecraft/overworld"));
        Path players = Files.createDirectories(root.resolve("players/data"));
        Files.createFile(players.resolve("alice.dat"));
        Files.createFile(players.resolve("bob.dat"));
        Files.createFile(players.resolve("bob.dat_old"));
        Files.createDirectory(players.resolve("folder.dat"));
        assertEquals(2, countPlayerFiles(primary.toFile()));
        assertEquals(0, countPlayerFiles(null));
        assertEquals(0, countPlayerFiles(root.resolve("unrelated/other/world").toFile()));
        Path legacy = Files.createDirectories(primary.resolve("playerdata"));
        Files.createFile(legacy.resolve("alex.dat"));
        assertEquals(1, countPlayerFiles(primary.toFile()));
    }
}
