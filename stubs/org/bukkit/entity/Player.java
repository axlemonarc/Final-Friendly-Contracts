package org.bukkit.entity;
public interface Player extends net.kyori.adventure.audience.Audience { boolean isOnline(); void closeInventory(); org.bukkit.inventory.InventoryView getOpenInventory(); org.bukkit.inventory.InventoryView openInventory(org.bukkit.inventory.Inventory i); }
