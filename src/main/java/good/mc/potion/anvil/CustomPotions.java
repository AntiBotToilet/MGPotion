package good.mc.potion.anvil;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.plugin.Plugin;

public class CustomPotions {
    private final Plugin plugin;

    public CustomPotions(Plugin plugin) {
        this.plugin = plugin;
    }

    private Component format(String msg) {
        if (msg.contains("<") && msg.contains(">")) {
            return MiniMessage.miniMessage().deserialize(msg);
        }
        return LegacyComponentSerializer.legacyAmpersand().deserialize(msg);
    }

    private ItemStack createPotion(String configName, PotionEffectType effectType,
                                   int defaultDuration, int defaultLevel) {
        ItemStack item = new ItemStack(Material.POTION);

        PotionMeta potionMeta = (PotionMeta) item.getItemMeta();
        if (potionMeta == null) return item;

        String rawName = plugin.getConfig().getString("anvil.names." + configName, "&r" + configName);
        int duration = plugin.getConfig().getInt("anvil.potion-durations." + configName, defaultDuration);
        int level = plugin.getConfig().getInt("anvil.potion-levels." + configName, defaultLevel);
        int amplifier = Math.max(0, level - 1);

        potionMeta.displayName(format(rawName));
        potionMeta.addCustomEffect(new PotionEffect(effectType, duration, amplifier), true);

        int maxStack = plugin.getConfig().getInt("stacker.stack.potion", 64);
        if (maxStack > 1) {
            if (maxStack > 99) maxStack = 99;
            potionMeta.setMaxStackSize(maxStack);
        }

        item.setItemMeta(potionMeta);
        return item;
    }

    public ItemStack superStrength() {
        return createPotion("strength", PotionEffectType.STRENGTH, 3600, 3);
    }

    public ItemStack superSpeed() {
        return createPotion("speed", PotionEffectType.SPEED, 3600, 3);
    }

    public ItemStack superJump() {
        return createPotion("jump", PotionEffectType.JUMP_BOOST, 3600, 3);
    }

    public ItemStack superHeal() {
        return createPotion("heal", PotionEffectType.INSTANT_HEALTH, 0, 3);
    }

    public ItemStack superRegen() {
        return createPotion("regen", PotionEffectType.REGENERATION, 900, 3);
    }
}