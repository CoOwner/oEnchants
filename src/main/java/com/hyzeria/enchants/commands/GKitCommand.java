package com.hyzeria.enchants.commands;

import com.hyzeria.enchants.Enchants;
import com.hyzeria.enchants.gkit.GKitGUI;
import com.hyzeria.enchants.gkit.GKitInventoryBuilder;
import com.hyzeria.enchants.gkit.GKitPlayer;
import com.hyzeria.enchants.util.ItemUtil;
import com.hyzeria.nucleus.command.Command;
import com.hyzeria.nucleus.command.param.Parameter;
import net.minecraft.server.v1_7_R4.ItemArmor;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.v1_7_R4.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class GKitCommand {

    @Command(names = { "kit give", "gkit give", "gkits give", "kits give" }, permission = "qenchants.kit.give")
    public static void kitgive(CommandSender sender, @Parameter(name = "player") Player player, @Parameter(name = "kit")String kit) {
//        if (Foxtrot.getInstance().getDisabledKitsHandler().getExpiringIn() != -1 && Foxtrot.getInstance().getDisabledKitsHandler().getExpiringIn() - System.currentTimeMillis() > 0) {
//            sender.sendMessage(ChatColor.RED + "All kits are currently disabled.");
//            return;
//        }

        if (Enchants.getInstance().getConfig().getConfigurationSection("GKitz").getConfigurationSection(kit) == null) {
            sender.sendMessage(ChatColor.RED + "Invalid kit.");
            return;
        }

        Inventory inventory = new GKitInventoryBuilder(kit, Enchants.getInstance().getConfig().getStringList("GKitz." + kit + ".Items")).buildInventory();
        int armor = 0;
        for (ItemStack item : inventory.getContents()) {
            if (item == null) continue;
            if (CraftItemStack.asNMSCopy(item).getItem() instanceof ItemArmor) {
                if (ItemUtil.autoEquip(player, item)) {
                    armor++;
                    continue;
                }
            }

            if (ItemUtil.getRealInventoryCount(player.getInventory()) >= player.getInventory().getSize()) {
                player.getWorld().dropItem(player.getLocation(), item);
                continue;
            }

            player.getInventory().addItem(item);
        }

        if (armor > 0) {
            for (int i = 0; i < armor; i++) {
                if (ItemUtil.getRealInventoryCount(player.getInventory()) >= player.getInventory().getSize()) {
                    player.getWorld().dropItem(player.getLocation(), inventory.getContents()[ItemUtil.getRealInventoryCount(inventory) - 1]);
                } else {
                    player.getInventory().addItem(inventory.getContents()[ItemUtil.getRealInventoryCount(inventory) - 1]);
                }
            }
        }
    }

    @Command(names = { "kit resetcooldown" }, permission = "qenchants.resetcooldown", async = true)
    public static void kitresetcooldown(Player sender, @Parameter(name = "player")Player player, @Parameter(name = "kit")String kit) {
        GKitPlayer gKitPlayer = GKitPlayer.getPlayer(player);

        if (gKitPlayer.getKitCooldowns().containsKey(kit)) {
            gKitPlayer.getKitCooldowns().remove(kit);
            gKitPlayer.save();

            sender.sendMessage(ChatColor.GREEN + "Successfully reset the cooldown for " + player.getName() + ".");
        }
    }

    @Command(names = { "gkit", "kit", "gkits", "kits" }, permission = "", async = true)
    public static void gkit(Player sender) { // the command
//        if (Foxtrot.getInstance().getDisabledKitsHandler().getExpiringIn() != -1 && Foxtrot.getInstance().getDisabledKitsHandler().getExpiringIn() - System.currentTimeMillis() > 0) {
//            sender.sendMessage(ChatColor.RED + "All kits are currently disabled.");
//            return;
//        }

        new GKitGUI().openMenu(sender);
    }
}
