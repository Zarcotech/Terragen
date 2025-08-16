package com.terragen;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

public class TerraGen extends JavaPlugin implements CommandExecutor {

    @Override
    public void onEnable() {
        getCommand("givegen").setExecutor(this);
        getServer().getPluginManager().registerEvents(new GeneratorListener(this), this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            player.sendMessage("Usage: /givegen <cobble|ore|dirt|remover>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "cobble":
                player.getInventory().addItem(getGeneratorItem("Cobblestone Generator", Material.WHITE_GLAZED_TERRACOTTA));
                break;
            case "ore":
                player.getInventory().addItem(getGeneratorItem("Ore Generator", Material.BLUE_GLAZED_TERRACOTTA));
                break;
            case "dirt":
                player.getInventory().addItem(getGeneratorItem("Dirt Generator", Material.BROWN_GLAZED_TERRACOTTA));
                break;
            case "remover":
                player.getInventory().addItem(getRemoverTool());
                break;
            default:
                player.sendMessage("Unknown generator type.");
        }

        return true;
    }

    public ItemStack getGeneratorItem(String name, Material material) {
        ItemStack item = new ItemStack(material, 1);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack getRemoverTool() {
        ItemStack remover = new ItemStack(Material.STONE_PICKAXE, 1);
        ItemMeta meta = remover.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("Generator Remover");
            remover.setItemMeta(meta);
        }
        return remover;
    }
}