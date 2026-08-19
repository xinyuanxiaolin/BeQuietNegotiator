package me.ajh123.be_quiet_negotiator;

import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClientConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.ConfigValue<Boolean> BYPASS_NEGOTIATION_ERRORS = BUILDER
            .comment("If true, client will bypass negotiation errors when connecting to a non-NeoForge server.")
            .define("bypassNegotiationErrors", true);

    private static final ModConfigSpec.ConfigValue<Boolean> BYPASS_CUSTOM_FEATURE_FLAGS = BUILDER
            .comment("If true, client will bypass custom feature flag checks on a non-NeoForge server.")
            .define("bypassCustomFeatureFlags", true);

    private static final ModConfigSpec.ConfigValue<Boolean> IGNORE_PACKET_DECODING_ERRORS = BUILDER
            .comment("If true, client will discard malformed packets received from a non-NeoForge server.")
            .define("ignorePacketDecodingErrors", true);

    private static final ModConfigSpec.ConfigValue<Boolean> IGNORE_PACKET_HANDLER_ERRORS = BUILDER
            .comment("If true, client will ignore packet handler errors from a non-NeoForge server.")
            .define("ignorePacketHandlerErrors", true);

    static final ModConfigSpec SPEC = BUILDER.build();

    private static boolean bypassNegotiationErrors = true;
    private static boolean bypassCustomFeatureFlags = true;
    private static boolean ignorePacketDecodingErrors = true;
    private static boolean ignorePacketHandlerErrors = true;

    private ClientConfig() {
    }

    static void onLoad(ModConfigEvent event) {
        if (event.getConfig().getType() != ModConfig.Type.CLIENT) {
            return;
        }

        bypassNegotiationErrors = BYPASS_NEGOTIATION_ERRORS.get();
        bypassCustomFeatureFlags = BYPASS_CUSTOM_FEATURE_FLAGS.get();
        ignorePacketDecodingErrors = IGNORE_PACKET_DECODING_ERRORS.get();
        ignorePacketHandlerErrors = IGNORE_PACKET_HANDLER_ERRORS.get();
    }

    public static boolean bypassNegotiationErrors() {
        return bypassNegotiationErrors;
    }

    public static boolean bypassCustomFeatureFlags() {
        return bypassCustomFeatureFlags;
    }

    public static boolean ignorePacketDecodingErrors() {
        return ignorePacketDecodingErrors;
    }

    public static boolean ignorePacketHandlerErrors() {
        return ignorePacketHandlerErrors;
    }
}
