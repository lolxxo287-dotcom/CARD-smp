package com.cardsmp;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.Set;

/** Creates and identifies card items. */
public final class CardManager {

    public static final String TOTEM = "totem";
    /** Add new card ids here as you create them. */
    public static final Set<String> CARD_IDS = Set.of(TOTEM);

    private final NamespacedKey key;

    public CardManager(CardSMP plugin) {
        this.key = new NamespacedKey(plugin, "card");
    }

    public ItemStack createCard(String id) {
        ItemStack item = new ItemStack(Material.PAPER);
        item.editMeta(meta -> {
            switch (id) {
                case TOTEM -> {
                    meta.displayName(Component.text("Totem Card", NamedTextColor.GOLD)
                            .decoration(TextDecoration.ITALIC, false));
                    meta.lore(List.of(
                            Component.text("Right-click to remove the", NamedTextColor.GRAY)
                                    .decoration(TextDecoration.ITALIC, false),
                            Component.text("helmets of nearby players.", NamedTextColor.GRAY)
                                    .decoration(TextDecoration.ITALIC, false)));
                }
                default -> meta.displayName(Component.text(id));
            }
            meta.setEnchantmentGlintOverride(true);
            meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, id);
        });
        return item;
    }

    /** @return the card id of this item, or null if it isn't a card. */
    public String getCardId(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING);
    }
}
