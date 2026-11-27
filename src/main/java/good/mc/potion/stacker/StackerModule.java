package good.mc.potion.stacker;

import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;

public class StackerModule {
    private final Plugin plugin;
    private int stackPotion;
    private int stackSplash;
    private InventoryListener listener;

    public StackerModule(Plugin plugin) {
        this.plugin = plugin;
        loadConfiguration();
    }

    public void loadConfiguration() {
        this.stackPotion = plugin.getConfig().getInt("stacker.stack.potion", 64);
        this.stackSplash = plugin.getConfig().getInt("stacker.stack.splash-potion", 1);

        if (this.stackPotion <= 1 && this.stackSplash <= 1) {
            if (this.listener != null) {
                HandlerList.unregisterAll(this.listener);
                this.listener = null;
            }
        } else if (this.listener == null) {
            this.listener = new InventoryListener(plugin, this.stackPotion, this.stackSplash);
            plugin.getServer().getPluginManager().registerEvents(this.listener, plugin);
        } else {
            this.listener.setStacks(this.stackPotion, this.stackSplash);
        }
    }

    public void reload() {
        plugin.reloadConfig();
        loadConfiguration();
    }

    public void shutdown() {
        if (listener != null) {
            listener.shutdown();
            HandlerList.unregisterAll(listener);
            listener = null;
        }
    }
}