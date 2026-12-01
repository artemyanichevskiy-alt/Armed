package com.armcontrol;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class ArmControlMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.START_CLIENT_TICK.register(ArmControl::saveSlot);
        ClientTickEvents.END_CLIENT_TICK.register(ArmControl::tick);
    }
}
