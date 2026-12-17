package io.github.jackschultz.mcdiscordlink;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Properties;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.slf4j.Logger;

@Plugin(
    id = "mc-discord-link",
    name = "MC Discord Link",
    version = "0.1.0",
    description = "Links a Minecraft Network with Discord."
) public final class McDiscordLink extends ListenerAdapter {

    private static final String DEFAULT_CONFIG = """
    # Bot token (https://discord.com/developers/applications)
    # Keep this secret. Changing requires restart of proxy.
    token=
    """;

    private final Logger logger;
    private final Path configFile;
    private JDA jda;

    @Inject
    public McDiscordLink(Logger logger, @DataDirectory Path dataDirectory) {
        this.logger = logger;
        this.configFile = dataDirectory.resolve("config.txt");
    }

    // Method names don't matter
    // Velocity API uses event parameter type to determine which methods are triggered
    @Subscribe
    public void onProxyInitialize(ProxyInitializeEvent event) {
        String token;
        try {
            token = loadToken();
        } catch (IOException | IllegalArgumentException e) {
            logger.error("Could not read {}; the Discord bot will not start", configFile, e);
            return;
        }

        if (token.isEmpty()) {
            logger.warn("No Discord bot token set. Add it to {} and restart the proxy.", configFile);
            return;
        }

        try {
            // intents would go here
            jda = JDABuilder.createLight(token, EnumSet.noneOf(GatewayIntent.class))
                    .addEventListeners(this)
                    .build();
        } catch (RuntimeException e) {
            logger.error("Could not start the Discord bot. Check the token in {}: {}", configFile, e.getMessage());
        }
    }

    @Override
    public void onReady(ReadyEvent event) {
        logger.info("Discord bot online as {}", event.getJDA().getSelfUser().getName());
    }

    @Subscribe
    public void onProxyShutdown(ProxyShutdownEvent event) {
        if (jda != null) {
            jda.shutdown();
        }
    }

    private String loadToken() throws IOException {
        if (Files.notExists(configFile)) {
            Files.createDirectories(configFile.getParent());
            Files.writeString(configFile, DEFAULT_CONFIG);
        }
        Properties config = new Properties();
        try (Reader reader = Files.newBufferedReader(configFile)) {
            config.load(reader);
        }
        return config.getProperty("token", "").strip();
    }
}
