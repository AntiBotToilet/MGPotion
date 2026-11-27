package good.mc.potion;

import good.mc.potion.anvil.AnvilCombiner;
import good.mc.potion.command.PotionCommand;
import good.mc.potion.stacker.StackerModule;
import org.bukkit.plugin.java.JavaPlugin;

public class MGPotion extends JavaPlugin {

    private AnvilCombiner anvilCombiner;
    private StackerModule stackerModule;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        anvilCombiner = new AnvilCombiner(this);
        stackerModule = new StackerModule(this);

        if (getCommand("givepotion") != null) {
            PotionCommand cmd = new PotionCommand(this);
            getCommand("givepotion").setExecutor(cmd);
            getCommand("givepotion").setTabCompleter(cmd);  // ← обязательно
        }

        getLogger().info("MGPotion включён!");
    }

    @Override
    public void onDisable() {
        if (stackerModule != null) {
            stackerModule.shutdown();
        }
        getLogger().info("MGPotion выключен!");
    }

    public StackerModule getStackerModule() {
        return stackerModule;
    }
}