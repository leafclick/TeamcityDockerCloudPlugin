package run.var.teamcity.cloud.docker;

import org.junit.Test;
import run.var.teamcity.cloud.docker.test.TarTestUtils;

import java.util.Map;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * {@link AgentPluginArchive} test suite.
 */
public class AgentPluginArchiveTest {

    @Test
    public void accessors() {
        byte[] content = {1, 2, 3};
        AgentPluginArchive archive = new AgentPluginArchive("plugin.zip", content);

        assertThat(archive.getFileName()).isEqualTo("plugin.zip");
        assertThat(archive.getContent()).isEqualTo(content);
    }

    @Test
    public void contentIsCopied() {
        byte[] content = {1, 2, 3};
        AgentPluginArchive archive = new AgentPluginArchive("plugin.zip", content);

        content[0] = 42;
        assertThat(archive.getContent()).containsExactly(1, 2, 3);

        archive.getContent()[0] = 42;
        assertThat(archive.getContent()).containsExactly(1, 2, 3);
    }

    @Test
    public void toTar() {
        for (int size : new int[] {0, 1, 511, 512, 513, 5000}) {
            byte[] content = new byte[size];
            new Random(size).nextBytes(content);

            AgentPluginArchive archive = new AgentPluginArchive("docker-cloud-agent-1.0.zip", content);

            Map.Entry<String, byte[]> entry = TarTestUtils.readSingleFile(archive.toTar());

            assertThat(entry.getKey()).isEqualTo("docker-cloud-agent-1.0.zip");
            assertThat(entry.getValue()).isEqualTo(content);
        }
    }

    @Test
    public void invalidFileName() {
        for (String fileName : new String[] {"", "dir/plugin.zip", "dir\\plugin.zip", ".", "..", "plugin .zip",
                "pluginé.zip", repeat('a', 101)}) {
            assertThatExceptionOfType(IllegalArgumentException.class).as(fileName).isThrownBy(() ->
                    new AgentPluginArchive(fileName, new byte[0]));
        }

        // Longest supported name.
        new AgentPluginArchive(repeat('a', 100), new byte[0]);
    }

    @SuppressWarnings("ConstantConditions")
    @Test
    public void nullArguments() {
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() ->
                new AgentPluginArchive(null, new byte[0]));
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() ->
                new AgentPluginArchive("plugin.zip", null));
    }

    private static String repeat(char c, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
