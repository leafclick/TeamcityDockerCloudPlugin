package run.var.teamcity.cloud.docker.test;

import java.nio.charset.StandardCharsets;
import java.util.AbstractMap;
import java.util.Arrays;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Minimal tar reader for testing, supporting archives containing a single regular file (ustar format).
 */
public final class TarTestUtils {

    private static final int BLOCK = 512;

    private TarTestUtils() {
        // Not instantiable.
    }

    /**
     * Validates the structure of a single-file tar archive and extracts its only entry.
     *
     * @param tar the tar archive
     *
     * @return the file name and content
     */
    public static Map.Entry<String, byte[]> readSingleFile(byte[] tar) {
        assertThat(tar.length % BLOCK).as("Archive size must be a multiple of the block size.").isZero();
        assertThat(tar.length).isGreaterThanOrEqualTo(3 * BLOCK);

        String name = readString(tar, 0, 100);
        long size = readOctal(tar, 124, 12);
        assertThat(tar[156]).as("Regular file type flag.").isEqualTo((byte) '0');
        assertThat(readString(tar, 257, 6)).isEqualTo("ustar");
        assertThat(readString(tar, 263, 2)).isEqualTo("00");

        long expectedChecksum = readOctal(tar, 148, 8);
        long checksum = 0;
        for (int i = 0; i < BLOCK; i++) {
            checksum += (i >= 148 && i < 156) ? ' ' : (tar[i] & 0xFF);
        }
        assertThat(checksum).as("Header checksum.").isEqualTo(expectedChecksum);

        int contentBlocks = (int) ((size + BLOCK - 1) / BLOCK);
        assertThat(tar.length).as("Header, content blocks and two end-of-archive blocks.")
                .isEqualTo(BLOCK * (1 + contentBlocks + 2));
        byte[] content = Arrays.copyOfRange(tar, BLOCK, BLOCK + (int) size);
        for (int i = BLOCK + (int) size; i < tar.length; i++) {
            assertThat(tar[i]).as("Padding and end-of-archive blocks must be zeroed.").isZero();
        }

        return new AbstractMap.SimpleImmutableEntry<>(name, content);
    }

    private static String readString(byte[] buffer, int offset, int length) {
        int end = offset;
        while (end < offset + length && buffer[end] != 0) {
            end++;
        }
        return new String(buffer, offset, end - offset, StandardCharsets.US_ASCII);
    }

    private static long readOctal(byte[] buffer, int offset, int length) {
        return Long.parseLong(readString(buffer, offset, length).trim(), 8);
    }
}
