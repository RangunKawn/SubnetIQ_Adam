package com.example.subnetiq;

import java.util.Random;

public class SubnetEngine {

    // Converts IPv4 String to 32-bit unsigned long
    public static long ipToLong(String ip) {
        String[] octets = ip.split("\\.");
        long result = 0;
        for (int i = 0; i < 4; i++) {
            result |= (Long.parseLong(octets[i]) << (24 - (8 * i)));
        }
        return result;
    }

    // Converts 32-bit unsigned long back to standard dotted-decimal string
    public static String longToIp(long i) {
        return ((i >> 24) & 0xFF) + "." +
                ((i >> 16) & 0xFF) + "." +
                ((i >> 8) & 0xFF) + "." +
                (i & 0xFF);
    }

    public static String getNetworkId(String ip, int cidr) {
        long ipLong = ipToLong(ip);
        long maskLong = (0xFFFFFFFFL << (32 - cidr)) & 0xFFFFFFFFL;
        long networkLong = ipLong & maskLong;
        return longToIp(networkLong);
    }

    public static String getBroadcastIp(String ip, int cidr) {
        long ipLong = ipToLong(ip);
        long maskLong = (0xFFFFFFFFL << (32 - cidr)) & 0xFFFFFFFFL;
        long networkLong = ipLong & maskLong;
        long broadcastLong = networkLong | (~maskLong & 0xFFFFFFFFL);
        return longToIp(broadcastLong);
    }

    public static int getBlockSize(int cidr) {
        // Equivalent to 2^(32-cidr) for IPv4
        return (int) Math.pow(2, 32 - cidr);
    }

    /**
     * Intelligent Tutoring System Logic
     * Escalates CIDR prefix difficulty dynamically based on current user streak.
     */
    public static int getAdaptiveCidrDifficulty(int correctStreak) {
        Random rand = new Random();

        if (correctStreak < 3) {
            // Tier 1: Easy Class C bounds (Block sizes of 256, 128)
            int[] tier1 = {24, 25};
            return tier1[rand.nextInt(tier1.length)];
        } else if (correctStreak < 6) {
            // Tier 2: Mid-range bits (Block sizes of 64, 32)
            int[] tier2 = {26, 27};
            return tier2[rand.nextInt(tier2.length)];
        } else if (correctStreak < 10) {
            // Tier 3: Hard fragmented networks (Block sizes of 16, 8, 4)
            int[] tier3 = {28, 29, 30};
            return tier3[rand.nextInt(tier3.length)];
        } else {
            // Mastery: Full random across VLSM standard ranges
            return rand.nextInt(7) + 24; // /24 through /30
        }
    }
}