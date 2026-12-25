![](https://lol.scarsz.me/AiKvTS/Logo-filled-stroke.png "DiscordSRV Logo")

[![](https://discord.com/api/guilds/135634590575493120/widget.png)](https://discordsrv.com/discord "Discord")
[![](https://img.shields.io/github/release/DiscordSRV/DiscordSRV.svg)](https://github.com/DiscordSRV/DiscordSRV/releases/latest "Latest release")
[![](https://img.shields.io/github/downloads/DiscordSRV/DiscordSRV/total.svg)](https://github.com/DiscordSRV/DiscordSRV/releases/latest "GitHub downloads")
![](https://img.shields.io/github/languages/code-size/DiscordSRV/DiscordSRV.svg "Code size in bytes")
[![](https://img.shields.io/github/contributors/DiscordSRV/DiscordSRV.svg)](https://github.com/DiscordSRV/DiscordSRV/graphs/contributors "GitHub contributors")
[![](https://img.shields.io/github/license/DiscordSRV/DiscordSRV.svg)](https://github.com/DiscordSRV/DiscordSRV/blob/master/LICENSE "License")

A Minecraft to Discord and back link plugin

## Building this Paper 26.3 fork

This fork preserves DiscordSRV's upstream history and GPL licence. It builds with
JDK 25 and the included Gradle wrapper against the pinned Paper API
`26.3.build.26-alpha`. Set `JAVA_HOME` to a JDK 25 installation, then run:

```sh
./gradlew --no-daemon build publishToMavenLocal
```

`build` runs the existing unit tests, checks licence headers without rewriting
source files, and runs `verifyPaperApi`. That task checks the resolved compile
dependency against the pin and prints `paper-api:jar:26.3.build.26-alpha`.

The plugin is `build/libs/DiscordSRV-1.30.6-paper26.3.1.jar`. The local Maven
publication is `com.discordsrv:discordsrv:1.30.6-paper26.3.1`; it contains the
shaded plugin as the main artifact for consumers using `provided` scope.
An alternate local Maven repository can be selected with
`-Dmaven.repo.local=/path/to/repository`.

This build includes upstream 1.30.6 at `7d1365f2`. It preserves the Paper target
and permission-filtered command pages. The 1.30.5 and 1.30.6 configuration files
have the same settings. Startup accepts either release's marker, including the
corresponding `-paper26.3.1` marker, without rewriting or renaming any file.
Other versions require a reviewed migration before startup. Keep the existing
operator configuration and verify the marker before replacing the plugin.
The language reset command is a separate explicit operator action.
Other-player link, lookup and unlink forms require their own base permission and
respectively `discordsrv.link.others`, `discordsrv.linked.others` and
`discordsrv.unlink.others`. Lookup rights alone cannot remove another link.

Compilation and unit tests do not establish runtime compatibility with Paper
26.3 or verify a live Discord connection. This build does not start a server or
connect a bot.

[![](https://bstats.org/signatures/bukkit/DiscordSRV.svg)](https://bstats.org/plugin/bukkit/DiscordSRV/387 "DiscordSRV on bStats")

## Thanks to:
<table>
    <tr>
        <td align="center" width="50%">
            <a href="https://www.jetbrains.com/idea/"><img src="https://resources.jetbrains.com/storage/products/company/brand/logos/jetbrains.svg" alt="Jetbrains" width="400px"></a>
            <p><strong>IntelliJ IDEA - The Leading Java and Kotlin IDE</strong></p>
        </td>
        <td align="center" width="50%">
            <a href="http://www.ej-technologies.com/products/jprofiler/overview.html"><img src="https://www.ej-technologies.com/images/product_banners/jprofiler_large.png" alt="JProfiler" width="150px"></img></a>
            <p><strong>JProfiler's intuitive UI helps you resolve performance bottlenecks, pin down memory leaks and understand threading issues.</strong></p>
        </td>
    </tr>
</table>
