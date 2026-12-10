package run.var.teamcity.cloud.docker;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * {@link PluginRootAgentPluginProvider} test suite.
 */
public class PluginRootAgentPluginProviderTest {

    @Rule
    public final TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void loadAgentPlugin() throws IOException {
        Path root = tmp.getRoot().toPath();
        Path agentDir = Files.createDirectory(root.resolve("agent"));
        Files.write(agentDir.resolve("docker-cloud-agent-1.0.zip"), new byte[] {1, 2, 3});
        Files.write(agentDir.resolve("readme.txt"), new byte[] {4});

        Optional<AgentPluginArchive> agentPlugin = new PluginRootAgentPluginProvider(root).getAgentPlugin();

        assertThat(agentPlugin).isPresent();
        assertThat(agentPlugin.get().getFileName()).isEqualTo("docker-cloud-agent-1.0.zip");
        assertThat(agentPlugin.get().getContent()).containsExactly(1, 2, 3);
    }

    @Test
    public void archiveIsLoadedOnce() throws IOException {
        Path root = tmp.getRoot().toPath();
        Path agentDir = Files.createDirectory(root.resolve("agent"));
        Path archive = agentDir.resolve("docker-cloud-agent-1.0.zip");
        Files.write(archive, new byte[] {1, 2, 3});

        PluginRootAgentPluginProvider provider = new PluginRootAgentPluginProvider(root);
        AgentPluginArchive agentPlugin = provider.getAgentPlugin().orElseThrow(AssertionError::new);

        Files.delete(archive);

        assertThat(provider.getAgentPlugin()).containsSame(agentPlugin);
    }

    @Test
    public void noAgentDirectory() {
        assertThat(new PluginRootAgentPluginProvider(tmp.getRoot().toPath()).getAgentPlugin()).isEmpty();
    }

    @Test
    public void noArchive() throws IOException {
        Path root = tmp.getRoot().toPath();
        Files.createDirectory(root.resolve("agent"));

        assertThat(new PluginRootAgentPluginProvider(root).getAgentPlugin()).isEmpty();
    }

    @Test
    public void multipleArchives() throws IOException {
        Path root = tmp.getRoot().toPath();
        Path agentDir = Files.createDirectory(root.resolve("agent"));
        Files.write(agentDir.resolve("plugin1.zip"), new byte[] {1});
        Files.write(agentDir.resolve("plugin2.zip"), new byte[] {2});

        assertThat(new PluginRootAgentPluginProvider(root).getAgentPlugin()).isEmpty();
    }

    @Test
    public void pluginRootResolvedLazily() throws IOException {
        Path root = tmp.getRoot().toPath();
        Path agentDir = Files.createDirectory(root.resolve("agent"));
        Files.write(agentDir.resolve("plugin.zip"), new byte[] {1});

        AtomicInteger resolutions = new AtomicInteger();
        PluginRootAgentPluginProvider provider = new PluginRootAgentPluginProvider(() -> {
            resolutions.incrementAndGet();
            return root;
        });

        assertThat(resolutions).hasValue(0);
        assertThat(provider.getAgentPlugin()).isPresent();
        assertThat(provider.getAgentPlugin()).isPresent();
        assertThat(resolutions).hasValue(1);
    }

    @Test
    public void pluginRootResolutionFailure() {
        PluginRootAgentPluginProvider provider = new PluginRootAgentPluginProvider(() -> {
            throw new UnsupportedOperationException("Simulated failure.");
        });

        assertThat(provider.getAgentPlugin()).isEmpty();
    }

    @SuppressWarnings("ConstantConditions")
    @Test
    public void nullPluginRoot() {
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() ->
                new PluginRootAgentPluginProvider((Path) null));
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() ->
                new PluginRootAgentPluginProvider((Supplier<Path>) null));
    }
}
