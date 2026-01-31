package com.water.common;

/**
 * Defines the communication protocol constants and helper methods.
 * This class acts as the Single Source of Truth for message formats.
 */
public class Protocol {

    // Command Constants
    public static final String GET_WATER_DISCHARGE = "gwd";
    public static final String GET_FILLING_PERCENTAGE = "gfp";

    public static final String SET_WATER_DISCHARGE = "swd";
    public static final String SET_WATER_INFLOW = "swi";
    public static final String SET_REAL_DISCHARGE = "srd";
    public static final String SET_RAINFALL = "srf";

    public static final String ASSIGN_RETENTION_BASIN = "arb";
    public static final String ASSIGN_RIVER_SECTION = "ars";

    // Protocol Delimiters
    public static final String SEPARATOR = ":";
    public static final String ARG_SEPARATOR = ",";

    /**
     * Creates a formatted message string according to the protocol.
     * Example: createMessage("swd", 100) -> "swd:100"
     * @param command The command identifier (e.g., "swd")
     * @param args Optional arguments for the command
     * @return Formatted string ready to be sent over the network
     */
    public static String createMessage(String command, Object... args) {
        StringBuilder sb = new StringBuilder(command);
        if (args.length > 0) {
            sb.append(SEPARATOR);
            for (int i = 0; i < args.length; i++) {
                sb.append(args[i]);
                if (i < args.length - 1) {
                    sb.append(ARG_SEPARATOR);
                }
            }
        }
        return sb.toString();
    }
}