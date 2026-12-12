package com.arash.creativetools.client;

import com.arash.creativetools.client.util.ModConfig;
import net.fabricmc.api.ClientModInitializer;

public class CreativeToolsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModConfig.load();
    }
}
