package io.github.millymilo00.milFunny.listeners;

import io.github.millymilo00.milFunny.MilFunny;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitScheduler;

import java.util.HashSet;

public class ListenerHasMark implements Listener {

    private final MilFunny plugin;

    public ListenerHasMark(MilFunny plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onItemPickup(EntityPickupItemEvent event) {
        updateMarks(event.getEntity());
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {
        updateMarks(event.getPlayer());
    }

    @EventHandler
    public void onItemInventory(InventoryClickEvent event) {
        updateMarks(event.getWhoClicked());
    }

    private void updateMarks(Entity entity) {
        if (!(entity instanceof Player player)) {
            return;
        }
        if (plugin.tempOps.contains(player.getName())) {
            return;
        }

        // Run task after 5 ticks which is hopefully after the event is over
        BukkitScheduler scheduler = Bukkit.getScheduler();
        scheduler.runTaskLater(plugin, () -> {
            for (ItemStack item : player.getInventory()) {
                if (item != null && !Material.AIR.equals(item.getType()) && item.hasItemMeta() && item.getItemMeta().hasLore() && item.getItemMeta().getLore().contains("Admin Marked")) {
                    plugin.markedPlayers.add(player);
                    return;
                }
            }
            // No markedItems were found
            plugin.markedPlayers.remove(player);
        }, 5L );
    }
}
