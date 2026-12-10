package run.var.teamcity.cloud.docker;

import run.var.teamcity.cloud.docker.util.DockerCloudUtils;

import javax.annotation.Nonnull;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * The agent-side part of this plugin, as distributed by the TeamCity server to build agents (a zip archive).
 * <p>
 * Build agents only download non-bundled plugins once authorized. Cloud agents are however only authorized
 * automatically once matched with their cloud instance, which requires the agent-side part of this plugin. To break
 * this cycle, the agent plugin archive is copied into the agent container before it is started.
 * </p>
 * <p>
 * Instances of this class are immutable.
 * </p>
 */
public class AgentPluginArchive {

    private static final int TAR_BLOCK_SIZE = 512;

    private final String fileName;
    private final byte[] content;

    /**
     * Creates a new agent plugin archive.
     *
     * @param fileName the archive file name (as distributed by the server, e.g. {@code my-plugin.zip})
     * @param content the archive content
     *
     * @throws NullPointerException if any argument is {@code null}
     * @throws IllegalArgumentException if the file name is empty, not a plain file name, not printable ASCII, or
     * longer than 100 characters
     */
    public AgentPluginArchive(@Nonnull String fileName, @Nonnull byte[] content) {
        DockerCloudUtils.requireNonNull(fileName, "File name cannot be null.");
        DockerCloudUtils.requireNonNull(content, "Content cannot be null.");
        if (fileName.isEmpty() || fileName.length() > 100 || !fileName.matches("[\\x21-\\x7E]+") ||
                fileName.contains("/") || fileName.contains("\\") || fileName.equals(".") || fileName.equals("..")) {
            throw new IllegalArgumentException("Invalid archive file name: " + fileName);
        }
        this.fileName = fileName;
        this.content = content.clone();
    }

    /**
     * Gets the archive file name.
     *
     * @return the archive file name
     */
    @Nonnull
    public String getFileName() {
        return fileName;
    }

    /**
     * Gets the archive content.
     *
     * @return a copy of the archive content
     */
    @Nonnull
    public byte[] getContent() {
        return content.clone();
    }

    /**
     * Wraps the archive file into a tar archive (POSIX ustar format), suitable to be extracted by the Docker daemon.
     *
     * @return the tar archive content
     */
    @Nonnull
    public byte[] toTar() {
        int contentBlocks = (content.length + TAR_BLOCK_SIZE - 1) / TAR_BLOCK_SIZE;
        // Header, content padded to the block size, and two empty blocks marking the end of the archive.
        byte[] tar = new byte[TAR_BLOCK_SIZE * (1 + contentBlocks + 2)];

        writeString(tar, 0, 100, fileName);
        writeOctal(tar, 100, 8, 0644);
        writeOctal(tar, 108, 8, 0);
        writeOctal(tar, 116, 8, 0);
        writeOctal(tar, 124, 12, content.length);
        writeOctal(tar, 136, 12, System.currentTimeMillis() / 1000);
        tar[156] = '0';
        writeString(tar, 257, 6, "ustar");
        writeString(tar, 263, 2, "00");

        // The checksum is computed with the checksum field itself filled with spaces.
        Arrays.fill(tar, 148, 156, (byte) ' ');
        long checksum = 0;
        for (int i = 0; i < TAR_BLOCK_SIZE; i++) {
            checksum += tar[i] & 0xFF;
        }
        writeOctal(tar, 148, 7, checksum);

        System.arraycopy(content, 0, tar, TAR_BLOCK_SIZE, content.length);

        return tar;
    }

    private static void writeString(byte[] buffer, int offset, int length, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.US_ASCII);
        assert bytes.length <= length;
        System.arraycopy(bytes, 0, buffer, offset, bytes.length);
    }

    // Writes a zero-padded octal number followed by a NUL character.
    private static void writeOctal(byte[] buffer, int offset, int length, long value) {
        String octal = Long.toOctalString(value);
        if (octal.length() > length - 1) {
            throw new IllegalArgumentException("Value too large for tar header field: " + value);
        }
        StringBuilder sb = new StringBuilder(length);
        for (int i = octal.length(); i < length - 1; i++) {
            sb.append('0');
        }
        sb.append(octal);
        writeString(buffer, offset, length, sb.toString());
        buffer[offset + length - 1] = 0;
    }

    @Override
    public String toString() {
        return fileName + " (" + content.length + " bytes)";
    }
}
