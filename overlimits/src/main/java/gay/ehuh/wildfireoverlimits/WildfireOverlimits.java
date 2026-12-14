package gay.ehuh.wildfireoverlimits;

import com.wildfire.main.config.WildfireGenderSettings;
import gay.ehuh.wildfireoverlimits.config.ModConfigManager;
import gay.ehuh.wildfireoverlimits.config.SurgeryConfig;
import net.fabricmc.api.ModInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class WildfireOverlimits implements ModInitializer {
    public static final String MOD_ID = "wildfireoverlimits";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModConfigManager.load();
        if (!ModConfigManager.getConfig().isEnabled()) {
            LOGGER.info("Over The Limits is disabled by config.");
            return;
        }
        SurgeryConfig limits = SurgeryConfig.getInstance();
        WildfireGenderSettings.applyExtendedLimits(
            limits.getBustSizeMax(),
            limits.getBustOffsetXMin(), limits.getBustOffsetXMax(),
            limits.getBustOffsetYMin(), limits.getBustOffsetYMax(),
            limits.getBustOffsetZMin(), limits.getBustOffsetZMax(),
            limits.getBounceMultiplierMax(), limits.getFloppyMultiplierMax(),
            limits.getVoicePitchMin(), limits.getVoicePitchMax()
        );
        LOGGER.info("Over The Limits 1.1.8 port: extended setting ranges applied to Female Gender.");
    }
}
