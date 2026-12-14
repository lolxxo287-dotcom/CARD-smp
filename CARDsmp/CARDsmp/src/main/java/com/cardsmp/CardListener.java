package com.cardsmp;

import org.bukkit.GameMode;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public final class CardListener implements Listener {

    private final CardSMP plugin;
    private final CardManager cards;

    public CardListener(CardSMP plugin, CardManager cards) {
        this.plugin = plugin;
        this.cards = cards;
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        String id = cards.getCardId(item);
        if (id == null) return;

        event.setCancelled(true);
        Player user = event.getPlayer();

        if (!user.hasPermission("cardsmp.use")) {
            user.sendMessage(color(plugin.getConfig().getString("messages.no-permission", "&cNo permission.")));
            return;
        }

        if (id.equals(CardManager.TOTEM)) {
            int removed = useTotem(user);
            item.setAmount(item.getAmount() - 1); // consume the card
            user.sendMessage(color(plugin.getConfig().getString("messages.used", "Removed %count% helmet(s).")
                    .replace("%count%", String.valueOf(removed))));
        }
    }

    /** Removes helmets from nearby players. Returns how many were removed. */
    private int useTotem(Player user) {
        FileConfiguration cfg = plugin.getConfig();
        double radius = cfg.getDouble("totem.radius", 15);
        boolean includeSelf = cfg.getBoolean("totem.include-self", false);
        boolean skipCreative = cfg.getBoolean("totem.skip-creative", false);

        int count = 0;
        for (Player target : user.getWorld().getPlayers()) {
            if (target.equals(user) && !includeSelf) continue;
            if (skipCreative && target.getGameMode() == GameMode.CREATIVE) continue;
            if (target.getGameMode() == GameMode.SPECTATOR) continue;
            if (radius >= 0 && target.getLocation().distanceSquared(user.getLocation()) > radius * radius) continue;

            if (removeHelmet(target)) {
                count++;
                if (!target.equals(user)) {
                    target.sendMessage(color(cfg.getString("messages.victim", "&cYour helmet was removed!")));
                }
            }
        }
        return count;
    }

    /** Takes off the helmet and puts it in the inventory (drops it if full). */
    private boolean removeHelmet(Player player) {
        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet == null || helmet.getType().isAir()) return false;

        player.getInventory().setHelmet(null);
        Map<Integer, ItemStack> leftover = player.getInventory().addItem(helmet);
        leftover.values().forEach(i -> player.getWorld().dropItemNaturally(player.getLocation(), i));
        return true;
    }

    private String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s);
    }
}
