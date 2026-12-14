package com.cardsmp;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class CardSMP extends JavaPlugin {

    private CardManager cardManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        cardManager = new CardManager(this);

        getServer().getPluginManager().registerEvents(new CardListener(this, cardManager), this);

        PluginCommand cmd = getCommand("card");
        if (cmd != null) {
            CardCommand handler = new CardCommand(cardManager);
            cmd.setExecutor(handler);
            cmd.setTabCompleter(handler);
        }

        getLogger().info("CARDsmp enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("CARDsmp disabled.");
    }
}
