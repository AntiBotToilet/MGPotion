package good.mc.potion.command;

import good.mc.potion.anvil.CustomPotions;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PotionCommand implements CommandExecutor, TabCompleter {

    private static final List<String> TYPES = List.of("strength", "speed", "jump", "heal", "regen");

    private final CustomPotions customPotions;
    private final Plugin plugin;

    public PotionCommand(Plugin plugin) {
        this.plugin = plugin;
        this.customPotions = new CustomPotions(plugin);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Component.text("Только для игроков.", NamedTextColor.RED));
            return true;
        }
        Player player = (Player) sender;

        if (!player.hasPermission("mgpotion.give")) {
            player.sendMessage(Component.text("Нет прав.", NamedTextColor.RED));
            return true;
        }

        if (args.length < 2) {
            player.sendMessage(Component.text("Использование: /givepotion <тип> <количество>", NamedTextColor.YELLOW));
            player.sendMessage(Component.text("Типы: " + String.join(", ", TYPES), NamedTextColor.YELLOW));
            return true;
        }

        plugin.getLogger().info("[givepotion] args[0]='" + args[0] + "', args[1]='" + args[1] + "'");

        String type = args[0].trim().toLowerCase(Locale.ROOT);

        int amount;
        try {
            amount = Integer.parseInt(args[1].trim());
        } catch (NumberFormatException e) {
            player.sendMessage(Component.text("Количество должно быть числом.", NamedTextColor.RED));
            return true;
        }
        if (amount < 1 || amount > 64) {
            player.sendMessage(Component.text("Количество от 1 до 64.", NamedTextColor.RED));
            return true;
        }

        ItemStack potion;
        switch (type) {
            case "strength": potion = customPotions.superStrength(); break;
            case "speed":    potion = customPotions.superSpeed();    break;
            case "jump":     potion = customPotions.superJump();     break;
            case "heal":     potion = customPotions.superHeal();     break;
            case "regen":    potion = customPotions.superRegen();    break;
            default:
                player.sendMessage(Component.text("Неизвестный тип: '" + type + "'", NamedTextColor.RED));
                player.sendMessage(Component.text("Доступные типы: " + String.join(", ", TYPES), NamedTextColor.YELLOW));
                return true;
        }

        potion.setAmount(amount);
        player.getInventory().addItem(potion);
        player.sendMessage(Component.text("Выдано " + amount + " зелий типа " + type, NamedTextColor.GREEN));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> result = new ArrayList<>();
        if (args.length == 1) {
            String partial = args[0].toLowerCase(Locale.ROOT);
            for (String t : TYPES) {
                if (t.startsWith(partial)) {
                    result.add(t);
                }
            }
        } else if (args.length == 2) {
            result.add("1");
            result.add("16");
            result.add("32");
            result.add("64");
        }
        return result;
    }
}