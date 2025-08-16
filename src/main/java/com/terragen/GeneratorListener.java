package com.terragen;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class GeneratorListener implements Listener {

    private final JavaPlugin plugin;
    private final Map<Location, Integer> activeGenerators = new HashMap<>();

    private final Map<Material, Integer> oreChances = new LinkedHashMap<Material, Integer>() {{
        put(Material.COAL_ORE, 40);
        put(Material.IRON_ORE, 25);
        put(Material.GOLD_ORE, 15);
        put(Material.REDSTONE_ORE, 10);
        put(Material.LAPIS_ORE, 7);
        put(Material.DIAMOND_ORE, 3);
    }};

    public GeneratorListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if (!item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) return;

        String name = item.getItemMeta().getDisplayName();
        Block block = event.getBlockPlaced();
        Location loc = block.getLocation();

        if (name.equalsIgnoreCase("Ore Generator")) {
            BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                Block above = block.getRelative(BlockFace.UP);
                if (above.getType() == Material.AIR) {
                    above.setType(getRandomOre());
                }
            }, 20L, 10L); // 0.5 seconds

            activeGenerators.put(loc, task.getTaskId());

        } else if (name.equalsIgnoreCase("Dirt Generator")) {
            BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                Block above = block.getRelative(BlockFace.UP);
                if (above.getType() == Material.AIR) {
                    above.setType(Material.DIRT);
                }
            }, 20L, 10L); // 0.5 seconds

            activeGenerators.put(loc, task.getTaskId());

        } else if (name.equalsIgnoreCase("Cobblestone Generator")) {
            BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                Block above = block.getRelative(BlockFace.UP);
                if (above.getType() == Material.AIR) {
                    above.setType(Material.COBBLESTONE);
                }
            }, 20L, 10L); // 0.5 seconds

            activeGenerators.put(loc, task.getTaskId());
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Location loc = event.getBlock().getLocation();
        if (activeGenerators.containsKey(loc)) {
            ItemStack tool = event.getPlayer().getInventory().getItemInMainHand();
            if (tool.hasItemMeta() && "Generator Remover".equalsIgnoreCase(tool.getItemMeta().getDisplayName())) {
                int taskId = activeGenerators.remove(loc);
                Bukkit.getScheduler().cancelTask(taskId);
                event.getPlayer().sendMessage("Generator removed.");
            } else {
                event.getPlayer().sendMessage("Use the Generator Remover to break this block.");
                event.setCancelled(true);
            }
        }
    }

    private Material getRandomOre() {
        int totalWeight = oreChances.values().stream().mapToInt(Integer::intValue).sum();
        int roll = new Random().nextInt(totalWeight) + 1;

        int cumulative = 0;
        for (Map.Entry<Material, Integer> entry : oreChances.entrySet()) {
            cumulative += entry.getValue();
            if (roll <= cumulative) {
                return entry.getKey();
            }
        }
        return Material.COAL_ORE;
    }
}
