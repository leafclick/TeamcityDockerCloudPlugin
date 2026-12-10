package run.var.teamcity.cloud.docker;

import com.intellij.openapi.diagnostic.Logger;
import run.var.teamcity.cloud.docker.util.DockerCloudUtils;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * {@link AgentPluginProvider} looking up the agent plugin archive in the unpacked plugin directory of the server
 * (the {@code agent} subdirectory of the plugin root, as packaged in the plugin distribution).
 * <p>
 * The archive is loaded once, upon first request.
 * </p>
 */
public class PluginRootAgentPluginProvider implements AgentPluginProvider {

    private static final Logger LOG = DockerCloudUtils.getLogger(PluginRootAgentPluginProvider.class);

    private final Supplier<Path> pluginRoot;
    private volatile Optional<AgentPluginArchive> agentPlugin = null;

    /**
     * Creates a new provider instance.
     *
     * @param pluginRoot the root directory of the unpacked plugin
     *
     * @throws NullPointerException if {@code pluginRoot} is {@code null}
     */
    public PluginRootAgentPluginProvider(@Nonnull Path pluginRoot) {
        DockerCloudUtils.requireNonNull(pluginRoot, "Plugin root cannot be null.");
        this.pluginRoot = () -> pluginRoot;
    }

    /**
     * Creates a new provider instance, resolving the plugin root directory lazily (upon first request).
     *
     * @param pluginRoot the supplier of the root directory of the unpacked plugin
     *
     * @throws NullPointerException if {@code pluginRoot} is {@code null}
     */
    public PluginRootAgentPluginProvider(@Nonnull Supplier<Path> pluginRoot) {
        this.pluginRoot = DockerCloudUtils.requireNonNull(pluginRoot, "Plugin root supplier cannot be null.");
    }

    @Nonnull
    @Override
    public Optional<AgentPluginArchive> getAgentPlugin() {
        Optional<AgentPluginArchive> agentPlugin = this.agentPlugin;
        if (agentPlugin == null) {
            synchronized (this) {
                agentPlugin = this.agentPlugin;
                if (agentPlugin == null) {
                    this.agentPlugin = agentPlugin = load();
                }
            }
        }
        return agentPlugin;
    }

    private Optional<AgentPluginArchive> load() {
        Path agentDir;
        try {
            agentDir = pluginRoot.get().resolve("agent");
        } catch (RuntimeException e) {
            LOG.warn("Failed to resolve the plugin root directory. The agent plugin will not be installed in agent " +
                    "containers.", e);
            return Optional.empty();
        }
        List<Path> archives = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(agentDir, "*.zip")) {
            stream.forEach(archives::add);
        } catch (IOException e) {
            LOG.warn("Failed to list agent plugin archives in " + agentDir + ". The agent plugin will not be " +
                    "installed in agent containers.", e);
            return Optional.empty();
        }

        if (archives.size() != 1) {
            LOG.warn("Expected exactly one agent plugin archive in " + agentDir + ", found: " + archives + ". The " +
                    "agent plugin will not be installed in agent containers.");
            return Optional.empty();
        }

        Path archive = archives.get(0);
        try {
            AgentPluginArchive agentPlugin = new AgentPluginArchive(archive.getFileName().toString(),
                    Files.readAllBytes(archive));
            LOG.info("Agent plugin archive loaded: " + agentPlugin);
            return Optional.of(agentPlugin);
        } catch (IOException | IllegalArgumentException e) {
            LOG.warn("Failed to load agent plugin archive " + archive + ". The agent plugin will not be installed " +
                    "in agent containers.", e);
            return Optional.empty();
        }
    }
}
