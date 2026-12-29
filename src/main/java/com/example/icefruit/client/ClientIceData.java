package com.example.icefruit.client;

/** Client mirror of the server data. Display and movement feel only. */
public class ClientIceData {
    public static boolean has, skating;
    public static int energy, maxEnergy = 100, mastery = 1, flash;
    public static int[] cooldowns = new int[5];

    public static void reset() {
        has = false;
        skating = false;
        flash = 0;
        cooldowns = new int[5];
    }
}
