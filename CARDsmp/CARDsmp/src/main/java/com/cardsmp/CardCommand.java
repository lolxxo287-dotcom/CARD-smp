package com.cardsmp;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class CardCommand implements CommandExecutor, TabCompleter {

    private final CardManager cards;

    public CardCommand(CardManager cards) {
        this.cards = cards;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 2 || !args[0].equalsIgnoreCase("give")) {
            sender.sendMessage("§cUsage: /card give <card> [player]");
            return true;
        }

        String id = args[1].toLowerCase(Locale.ROOT);
        if (!CardManager.CARD_IDS.contains(id)) {
            sender.sendMessage("§cUnknown card. Available: " + String.join(", ", CardManager.CARD_IDS));
            return true;
        }

        Player target;
        if (args.length >= 3) {
            target = Bukkit.getPlayerExact(args[2]);
            if (target == null) {
                sender.sendMessage("§cPlayer not found.");
                return true;
            }
        } else if (sender instanceof Player p) {
            target = p;
        } else {
            sender.sendMessage("§cSpecify a player from the console.");
            return true;
        }

        ItemStack card = cards.createCard(id);
        target.getInventory().addItem(card).values()
                .forEach(i -> target.getWorld().dropItemNaturally(target.getLocation(), i));
        sender.sendMessage("§aGave the " + id + " card to " + target.getName() + ".");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            out.add("give");
        } else if (args.length == 2) {
            out.addAll(CardManager.CARD_IDS);
        } else if (args.length == 3) {
            Bukkit.getOnlinePlayers().forEach(p -> out.add(p.getName()));
        }
        String last = args[args.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(s -> !s.toLowerCase(Locale.ROOT).startsWith(last));
        return out;
    }
}
