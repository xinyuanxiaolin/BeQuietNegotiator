package me.ajh123.be_quiet_negotiator.mixins;

import com.google.common.collect.ImmutableSet;
import me.ajh123.be_quiet_negotiator.BeQuietNegotiator;
import me.ajh123.be_quiet_negotiator.ClientConfig;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.configuration.ClientConfigurationPacketListener;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.config.ConfigTracker;
import net.neoforged.neoforge.client.network.registration.ClientNetworkRegistry;
import net.neoforged.neoforge.network.configuration.CheckFeatureFlags;
import net.neoforged.neoforge.network.filters.NetworkFilters;
import net.neoforged.neoforge.network.payload.MinecraftRegisterPayload;
import net.neoforged.neoforge.network.registration.ChannelAttributes;
import net.neoforged.neoforge.network.registration.NetworkPayloadSetup;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.network.registration.PayloadRegistration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.util.Map;

@Mixin(ClientNetworkRegistry.class)
public class NetworkRegistryMixin {
    @Inject(
            method = "initializeNeoForgeConnection(Lnet/minecraft/network/protocol/configuration/ClientConfigurationPacketListener;Lnet/neoforged/neoforge/network/registration/NetworkPayloadSetup;)V",
            at = @At("TAIL"),
            remap = false
    )
    private static void initializeNeoForgeConnection(ClientConfigurationPacketListener listener, NetworkPayloadSetup setup, CallbackInfo ci) {
        BeQuietNegotiator.isConnectedToVanillaServer = false;
    }

    @Inject(
            method = "initializeOtherConnection(Lnet/minecraft/network/protocol/configuration/ClientConfigurationPacketListener;)V",
            at = @At("HEAD"),
            remap = false,
            cancellable = true
    )
    private static void initializeOtherConnection(ClientConfigurationPacketListener listener, CallbackInfo ci) {
        BeQuietNegotiator.isConnectedToVanillaServer = true;
        if (!ClientConfig.bypassNegotiationErrors()) {
            return;
        }

        ChannelAttributes.setPayloadSetup(listener.getConnection(), NetworkPayloadSetup.empty());
        ChannelAttributes.setConnectionType(listener.getConnection(), listener.getConnectionType());

        if (!ClientConfig.bypassCustomFeatureFlags() && !CheckFeatureFlags.handleVanillaServerConnection(listener)) {
            ci.cancel();
            return;
        }

        ConfigTracker.INSTANCE.loadDefaultServerConfigs();
        NetworkFilters.injectIfNecessary(listener.getConnection());

        ImmutableSet.Builder<Identifier> listeningChannels = ImmutableSet.builder();
        listeningChannels.addAll(NetworkRegistry.getInitialListeningChannels(listener.flow()));
        Map<ConnectionProtocol, Map<Identifier, PayloadRegistration<?>>> registrations = getPayloadRegistrations();
        registrations.getOrDefault(ConnectionProtocol.CONFIGURATION, Map.of()).entrySet().stream()
                .filter(entry -> entry.getValue().matchesFlow(listener.flow()))
                .filter(entry -> entry.getValue().optional())
                .forEach(entry -> listeningChannels.add(entry.getKey()));
        listener.send(new MinecraftRegisterPayload(listeningChannels.build()));
        ci.cancel();
    }

    @SuppressWarnings("unchecked")
    private static Map<ConnectionProtocol, Map<Identifier, PayloadRegistration<?>>> getPayloadRegistrations() {
        try {
            Field field = NetworkRegistry.class.getDeclaredField("PAYLOAD_REGISTRATIONS");
            field.setAccessible(true);
            return (Map<ConnectionProtocol, Map<Identifier, PayloadRegistration<?>>>) field.get(null);
        } catch (ReflectiveOperationException exception) {
            BeQuietNegotiator.LOGGER.error("Unable to read NeoForge payload registrations", exception);
            return Map.of();
        }
    }
}
