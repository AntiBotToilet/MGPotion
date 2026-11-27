package good.mc.potion.anvil;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionType;

public class AnvilCombiner implements Listener {
    private final Plugin plugin;
    private final CustomPotions customPotions;

    public AnvilCombiner(Plugin plugin) {
        this.plugin = plugin;
        this.customPotions = new CustomPotions(plugin);
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onCombine(PrepareAnvilEvent e) {
        ItemStack item1 = e.getInventory().getItem(0);
        ItemStack item2 = e.getInventory().getItem(1);

        if (item1 == null || item2 == null) return;

        if (!(item1.getItemMeta() instanceof PotionMeta) ||
                !(item2.getItemMeta() instanceof PotionMeta)) return;

        PotionMeta meta1 = (PotionMeta) item1.getItemMeta();
        PotionMeta meta2 = (PotionMeta) item2.getItemMeta();

        PotionType type1 = meta1.getBasePotionType();
        PotionType type2 = meta2.getBasePotionType();
        if (type1 == null || type2 == null || type1 != type2) return;

        ItemStack result = null;
        int repairCost = plugin.getConfig().getInt("anvil.exp-prices.default", 20);

        switch (type1) {
            case STRONG_STRENGTH:
                if (plugin.getConfig().getBoolean("anvil.settings.strength", true)) {
                    result = customPotions.superStrength();
                    repairCost = plugin.getConfig().getInt("anvil.exp-prices.strength", 30);
                }
                break;
            case STRONG_SWIFTNESS:
                if (plugin.getConfig().getBoolean("anvil.settings.speed", true)) {
                    result = customPotions.superSpeed();
                    repairCost = plugin.getConfig().getInt("anvil.exp-prices.speed", 30);
                }
                break;
            case STRONG_LEAPING:
                if (plugin.getConfig().getBoolean("anvil.settings.jump", true)) {
                    result = customPotions.superJump();
                    repairCost = plugin.getConfig().getInt("anvil.exp-prices.jump", 20);
                }
                break;
            case STRONG_HEALING:
                if (plugin.getConfig().getBoolean("anvil.settings.heal", true)) {
                    result = customPotions.superHeal();
                    repairCost = plugin.getConfig().getInt("anvil.exp-prices.heal", 60);
                }
                break;
            case STRONG_REGENERATION:
                if (plugin.getConfig().getBoolean("anvil.settings.regen", true)) {
                    result = customPotions.superRegen();
                    repairCost = plugin.getConfig().getInt("anvil.exp-prices.regen", 45);
                }
                break;
            default:
                return;
        }

        if (result != null) {
            e.setResult(result);
            int finalRepairCost = repairCost;
            ItemStack finalResult = result;

            Bukkit.getScheduler().runTask(plugin, () -> {
                e.getInventory().setRepairCost(finalRepairCost);
                playSound(e, finalResult);
            });
        }
    }

    private void playSound(PrepareAnvilEvent e, ItemStack itemStack) {
        if (!(e.getView().getPlayer() instanceof Player)) return;
        Player player = (Player) e.getView().getPlayer();

        String soundName = null;
        if (itemStack.equals(customPotions.superStrength())) {
            soundName = plugin.getConfig().getString("anvil.sounds.strength");
        } else if (itemStack.equals(customPotions.superSpeed())) {
            soundName = plugin.getConfig().getString("anvil.sounds.speed");
        } else if (itemStack.equals(customPotions.superJump())) {
            soundName = plugin.getConfig().getString("anvil.sounds.jump");
        } else if (itemStack.equals(customPotions.superHeal())) {
            soundName = plugin.getConfig().getString("anvil.sounds.heal");
        } else if (itemStack.equals(customPotions.superRegen())) {
            soundName = plugin.getConfig().getString("anvil.sounds.regen");
        }

        if (soundName == null || soundName.isBlank()) return;

        try {
            Sound sound = Sound.valueOf(soundName);
            player.playSound(player.getLocation(), sound, 1.0F, 1.0F);
        } catch (IllegalArgumentException ex) {
            plugin.getLogger().warning("Недопустимое название звука: " + soundName);
        }
    }
}