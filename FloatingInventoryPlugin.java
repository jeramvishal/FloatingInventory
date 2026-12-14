package dev.server.floatinginventory;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FloatingInventoryPlugin extends JavaPlugin implements Listener {
    private final Map<UUID, Panel> panels = new HashMap<>();
    private BukkitTask updater;

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        updater = Bukkit.getScheduler().runTaskTimer(this, this::updatePanels, 1L, 5L);
        getLogger().info("FloatingInventory enabled. Use /invpanel to toggle your panel.");
    }

    @Override
    public void onDisable() {
        if (updater != null) updater.cancel();
        for (Panel panel : panels.values()) panel.remove();
        panels.clear();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (!player.hasPermission("floatinginventory.use")) {
            player.sendMessage("You don't have permission to use this.");
            return true;
        }
        UUID id = player.getUniqueId();
        Panel existing = panels.remove(id);
        if (existing != null) {
            existing.remove();
            player.sendMessage("Floating inventory hidden.");
        } else {
            Panel panel = new Panel(player);
            panels.put(id, panel);
            panel.refreshItems();
            panel.moveInFrontOf(player);
            player.sendMessage("Floating inventory shown. Nearby players can see it too. Use /invpanel again to hide it.");
        }
        return true;
    }

    private void updatePanels() {
        for (Map.Entry<UUID, Panel> entry : new ArrayList<>(panels.entrySet())) {
            Player owner = Bukkit.getPlayer(entry.getKey());
            Panel panel = entry.getValue();
            if (owner == null || !owner.isOnline() || !owner.isValid()) {
                panel.remove();
                panels.remove(entry.getKey());
                continue;
            }
            if (!panel.sameWorld(owner)) {
                panel.remove();
                panel.recreate(owner);
            }
            panel.moveInFrontOf(owner);
            panel.refreshItems();
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Panel panel = panels.remove(event.getPlayer().getUniqueId());
        if (panel != null) panel.remove();
    }

    private final class Panel {
        private final UUID ownerId;
        private World world;
        private TextDisplay background;
        private final List<ItemDisplay> itemDisplays = new ArrayList<>();

        private Panel(Player owner) {
            ownerId = owner.getUniqueId();
            create(owner);
        }

        private void create(Player owner) {
            world = owner.getWorld();
            Location base = owner.getLocation();
            background = world.spawn(base, TextDisplay.class, display -> {
                display.setText("<dark_gray>┌─────────────────────────────┐</dark_gray>\n<gray>        " + owner.getName() + "'s Inventory</gray>\n<dark_gray>└─────────────────────────────┘</dark_gray>");
                display.setBillboard(Display.Billboard.FIXED);
                display.setAlignment(TextDisplay.TextAlignment.CENTER);
                display.setBackgroundColor(org.bukkit.Color.fromARGB(190, 15, 15, 20));
                display.setSeeThrough(true);
                display.setShadowed(true);
                display.setDefaultBackground(false);
                display.setViewRange(1.5f);
                display.setTransformation(new Transformation(new Vector3f(-1.18f, 0.20f, 0f), new Quaternionf(), new Vector3f(1.0f, 1.0f, 1.0f), new Quaternionf()));
            });
            for (int i = 0; i < 41; i++) {
                final int slot = i;
                ItemDisplay item = world.spawn(base, ItemDisplay.class, display -> {
                    display.setBillboard(Display.Billboard.FIXED);
                    display.setItemStack(new ItemStack(Material.AIR));
                    display.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.GUI);
                    display.setViewRange(1.5f);
                    float x;
                    float y;
                    if (slot < 5) {
                        // Top row: helmet, chestplate, leggings, boots, offhand.
                        x = (slot - 2) * 0.30f;
                        y = 0.78f;
                    } else {
                        int storageSlot = slot - 5;
                        x = (storageSlot % 9) * 0.26f - 1.04f;
                        y = 0.34f - (storageSlot / 9) * 0.26f;
                    }
                    display.setTransformation(new Transformation(new Vector3f(x, y, 0.02f), new Quaternionf(), new Vector3f(0.22f), new Quaternionf()));
                });
                itemDisplays.add(item);
            }
        }

        private void recreate(Player owner) {
            create(owner);
            refreshItems();
        }

        private boolean sameWorld(Player owner) {
            return world.equals(owner.getWorld());
        }

        private void moveInFrontOf(Player owner) {
            Location eye = owner.getEyeLocation();
            org.bukkit.util.Vector forward = eye.getDirection().normalize();
            Location panelLoc = eye.clone().add(forward.multiply(1.65)).add(0, -0.45, 0);
            float yaw = owner.getLocation().getYaw();
            background.teleport(panelLoc);
            background.setRotation(yaw, 0);
            for (int i = 0; i < itemDisplays.size(); i++) {
                ItemDisplay display = itemDisplays.get(i);
                double x;
                double y;
                if (i < 5) {
                    x = (i - 2) * 0.30;
                    y = 0.78;
                } else {
                    int storageSlot = i - 5;
                    x = ((storageSlot % 9) - 4) * 0.26;
                    y = (1 - (storageSlot / 9)) * 0.26 - 0.44;
                }
                // Rotate the panel's horizontal offset with the player's facing direction.
                double radians = Math.toRadians(yaw);
                double worldX = x * Math.cos(radians);
                double worldZ = -x * Math.sin(radians);
                Location itemLoc = panelLoc.clone().add(worldX, y, worldZ).add(0, 0, 0.035);
                display.teleport(itemLoc);
                display.setRotation(yaw, 0);
            }
        }

        private void refreshItems() {
            Player owner = Bukkit.getPlayer(ownerId);
            if (owner == null) return;
            ItemStack[] contents = owner.getInventory().getStorageContents();
            ItemStack[] armor = owner.getInventory().getArmorContents(); // Bukkit order: boots, leggings, chestplate, helmet.
            for (int i = 0; i < 41; i++) {
                ItemStack stack;
                if (i < 4) {
                    int armorIndex = 3 - i; // Display order: helmet, chestplate, leggings, boots.
                    stack = armor[armorIndex] == null ? new ItemStack(Material.AIR) : armor[armorIndex].clone();
                } else if (i == 4) {
                    ItemStack offhand = owner.getInventory().getItemInOffHand();
                    stack = offhand == null ? new ItemStack(Material.AIR) : offhand.clone();
                } else {
                    int storageIndex = i - 5;
                    stack = storageIndex < contents.length && contents[storageIndex] != null
                            ? contents[storageIndex].clone() : new ItemStack(Material.AIR);
                }
                itemDisplays.get(i).setItemStack(stack);
            }
        }

        private void remove() {
            if (background != null && background.isValid()) background.remove();
            for (Entity entity : itemDisplays) if (entity.isValid()) entity.remove();
            itemDisplays.clear();
        }
    }
}
