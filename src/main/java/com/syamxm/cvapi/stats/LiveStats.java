package com.syamxm.cvapi.stats;

public record LiveStats(int visitors, boolean available) {

    static LiveStats unavailable() {
        return new LiveStats(0, false);
    }
}
