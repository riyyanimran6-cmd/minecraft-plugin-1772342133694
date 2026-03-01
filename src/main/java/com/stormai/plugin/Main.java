package com.stormai.plugin;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main extends JavaPlugin implements Listener {
    private List<Gem> gems;
    private Random random;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        random = new Random();
        gems = new ArrayList<>();
        gems.add(new Gem("Ruby of Strength", Material.REDSTONE, "Increases max health by 4", Attribute.GENERIC_MAX_HEALTH, 4.0));
        gems.add(new Gem("Sapphire of Agility", Material.PRISMARINE_CRYSTALS, "Increases speed", Attribute.GENERIC_MOVEMENT_SPEED, 0.1));
        gems.add(new Gem("Emerald of Wisdom", Material.EMERALD, "Grants night vision", null, 0.0));
        gems.add(new Gem("Diamond of Fortitude", Material.DIAMOND, "Increases resistance", Attribute.GENERIC_ARMOR_TOUGHNESS, 2.0));
        gems.add(new Gem("Amethyst of Magic", Material.AMETHYST_SHARD, "Increases attack damage", Attribute.GENERIC_ATTACK_DAMAGE, 2.0));

        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("StormAI Gems Plugin enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("StormAI Gems Plugin disabled!");
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Gem randomGem = gems.get(random.nextInt(gems.size()));

        ItemStack gemItem = new ItemStack(randomGem.getMaterial());
        ItemMeta meta = gemItem.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + randomGem.getName());
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.AQUA + randomGem.getDescription());
        meta.setLore(lore);
        gemItem.setItemMeta(meta);

        player.getInventory().addItem(gemItem);

        if (randomGem.getAttribute() != null) {
            double currentValue = player.getAttribute(randomGem.getAttribute()).getValue();
            player.getAttribute(randomGem.getAttribute()).setBaseValue(currentValue + randomGem.getModifier());
        }

        if (randomGem.getMaterial() == Material.EMERALD) {
            player.addPotionEffect(new org.bukkit.potion.PotionEffect(org.bukkit.potion.PotionEffectType.NIGHT_VISION, Integer.MAX_VALUE, 0));
        }

        player.sendMessage(ChatColor.GREEN + "You have received the " + ChatColor.YELLOW + randomGem.getName() + ChatColor.GREEN + " gem!");
        player.sendMessage(ChatColor.AQUA + randomGem.getDescription());
    }

    private static class Gem {
        private final String name;
        private final Material material;
        private final String description;
        private final Attribute attribute;
        private final double modifier;

        public Gem(String name, Material material, String description, Attribute attribute, double modifier) {
            this.name = name;
            this.material = material;
            this.description = description;
            this.attribute = attribute;
            this.modifier = modifier;
        }

        public String getName() {
            return name;
        }

        public Material getMaterial() {
            return material;
        }

        public String getDescription() {
            return description;
        }

        public Attribute getAttribute() {
            return attribute;
        }

        public double getModifier() {
            return modifier;
        }
    }
}