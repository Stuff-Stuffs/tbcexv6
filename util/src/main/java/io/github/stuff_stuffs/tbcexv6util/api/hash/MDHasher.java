package io.github.stuff_stuffs.tbcexv6util.api.hash;

import java.nio.ByteBuffer;
import java.security.MessageDigest;

public class MDHasher extends AbstractBufferedHasher {
    private final MessageDigest messageDigest;

    public MDHasher(final MessageDigest digest) {
        messageDigest = digest;
    }

    @Override
    protected void flush(final ByteBuffer buffer) {
        messageDigest.update(buffer);
    }

    @Override
    public byte[] finish() {
        return messageDigest.digest();
    }
}
