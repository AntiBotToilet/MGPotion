package good.mc.potion.stacker;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import java.util.EnumSet;

public class InventoryListener implements Listener {
    private final Plugin plugin;
    private int stackPotion;
    private int stackSplash;
    private EnumSet<Material> potionTypes;
    private BukkitTask creativeTask;

    public InventoryListener(Plugin plugin, int potionStack, int splashStack) {
        this.plugin = plugin;
        this.stackPotion = potionStack;
        this.stackSplash = splashStack;
        updatePotionTypes();
        startCreativeScanner();
    }

    private void updatePotionTypes() {
        EnumSet<Material> set = EnumSet.noneOf(Material.class);
        if (stackPotion > 1) set.add(Material.POTION);
        Material splash = Material.matchMaterial("SPLASH_POTION");
        if (splash != null && stackSplash > 1) set.add(splash);
        this.potionTypes = set;
    }

    public void setStacks(int potion, int splash) {
        this.stackPotion = potion;
        this.stackSplash = splash;
        updatePotionTypes();
    }

    public void shutdown() {
        if (creativeTask != null) {
            creativeTask.cancel();
            creativeTask = null;
        }
    }

    private void startCreativeScanner() {
        creativeTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getGameMode() != GameMode.CREATIVE) continue;
                scanInventory(player.getInventory());
            }
        }, 60L, 60L);
    }

    private void scanInventory(Inventory inv) {
        if (inv == null) return;
        for (ItemStack item : inv.getContents()) {
            applyStackSize(item);
        }
    }

    private void applyStackSize(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return;
        if (!potionTypes.contains(item.getType())) return;

        int target = (item.getType() == Material.POTION) ? stackPotion : stackSplash;
        if (target <= 1) return;
        if (target > 99) target = 99;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        if (meta.hasMaxStackSize() && meta.getMaxStackSize() == target) return;

        meta.setMaxStackSize(target);
        item.setItemMeta(meta);
    }

    private void processInventory(Inventory inv) {
        scanInventory(inv);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            processInventory(player.getInventory());
        }, 20L);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        if (player.getGameMode() == GameMode.CREATIVE) return;

        plugin.getServer().getScheduler().runTask(plugin, () -> {
            processInventory(player.getInventory());
            if (event.getClickedInventory() != null) {
                processInventory(event.getClickedInventory());
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        if (player.getGameMode() == GameMode.CREATIVE) return;

        plugin.getServer().getScheduler().runTask(plugin, () -> {
            processInventory(player.getInventory());
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        ItemStack item = event.getItem().getItemStack();
        applyStackSize(item);
        event.getItem().setItemStack(item);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;
        Player player = (Player) event.getPlayer();
        processInventory(player.getInventory());
        processInventory(event.getInventory());
    }
}