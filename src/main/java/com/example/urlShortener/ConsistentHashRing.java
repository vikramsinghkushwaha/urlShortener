package com.example.urlShortener;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.CRC32;

@Component
public class ConsistentHashRing {

    private final NavigableMap<Long, String> ring = new TreeMap<>();
    private final List<String> nodes;
    private final int virtualNodeCount;

    public ConsistentHashRing(@Value("${consistent.hash.nodes:node1,node2,node3}") String nodesConfig,
                              @Value("${consistent.hash.virtual-node-count:100}") int virtualNodeCount) {
        this.nodes = Arrays.stream(nodesConfig.split(","))
                .map(String::trim)
                .filter(it -> !it.isEmpty())
                .toList();
        this.virtualNodeCount = Math.max(1, virtualNodeCount);
    }

    @PostConstruct
    public void init() {
        for (String node : nodes) {
            for (int replica = 0; replica < virtualNodeCount; replica++) {
                long hash = hash(node + "-" + replica);
                ring.put(hash, node);
            }
        }
    }

    public String getNodeForKey(String key) {
        if (ring.isEmpty()) {
            throw new IllegalStateException("Consistent hash ring is not initialized");
        }
        long hash = hash(key);
        Map.Entry<Long, String> entry = ring.ceilingEntry(hash);
        if (entry == null) {
            entry = ring.firstEntry();
        }
        return entry.getValue();
    }

    private long hash(String value) {
        CRC32 crc32 = new CRC32();
        crc32.update(value.getBytes(StandardCharsets.UTF_8));
        return crc32.getValue();
    }
}
