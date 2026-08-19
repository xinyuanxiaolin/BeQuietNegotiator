package me.ajh123.be_quiet_negotiator;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(BeQuietNegotiator.MODID)
public class BeQuietNegotiator {
    public static final String MODID = "be_quiet_negotiator";
    public static final Logger LOGGER = org.slf4j.LoggerFactory.getLogger(MODID);

    public static volatile boolean isConnectedToVanillaServer = false;

    public BeQuietNegotiator(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(ClientConfig::onLoad);
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
    }
}
