package tj.server.airdrop;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class TajikAirdrop extends JavaPlugin {

    private static class AirdropTier {
        String name;
        int weight;
        List<ItemStack> loot;

        AirdropTier(String name, int weight, List<ItemStack> loot) {
            this.name = name;
            this.weight = weight;
            this.loot = loot;
        }
    }

    private final List<AirdropTier> tiers = new ArrayList<>();
    private final List<String> griefWorlds = Arrays.asList("grief1", "grief2");
    private final Random random = new Random();

    private AirdropTier nextTier;
    private String nextWorld;
    private int secondsLeft = 900;

    @Override
    public void onEnable() {
        setupTiers();
        pickNextAirdrop();

        new BukkitRunnable() {
            @Override
            public void run() {
                secondsLeft--;

                if (secondsLeft == 300 || secondsLeft == 60) {
                    int min = secondsLeft / 60;
                    Bukkit.broadcastMessage(color("&6&l[АИРДРОП] &fПас аз &e" + min + " дақиқа &fдар ҷаҳони &b"
                            + getWorldDisplay(nextWorld) + " &fаирдропи навбатӣ меафтад: " + nextTier.name));
                }

                if (secondsLeft <= 0) {
                    spawnAirdrop();
                    secondsLeft = 900;
                    pickNextAirdrop();
                }
            }
        }.runTaskTimer(this, 20L, 20L);

        getLogger().info("TajikAirdrop барои 1.16.5 бомуваффақият фаъол шуд!");
    }

    private void setupTiers() {
        tiers.add(new AirdropTier("&7[1] Оддӣ (25%)", 25, Arrays.asList(
                new ItemStack(Material.IRON_INGOT, 32),
                new ItemStack(Material.GOLDEN_APPLE, 4),
                new ItemStack(Material.COOKED_BEEF, 32)
        )));
        tiers.add(new AirdropTier("&a[2] Бойгонии Ҷангал (20%)", 20, Arrays.asList(
                new ItemStack(Material.DIAMOND, 8),
                new ItemStack(Material.EXPERIENCE_BOTTLE, 32),
                new ItemStack(Material.ENDER_PEARL, 16)
        )));
        tiers.add(new AirdropTier("&2[3] Сандуқи Конкан (15%)", 15, Arrays.asList(
                new ItemStack(Material.DIAMOND, 16),
                new ItemStack(Material.EMERALD, 16),
                new ItemStack(Material.OBSIDIAN, 32)
        )));
        tiers.add(new AirdropTier("&b[4] Нодир (12%)", 12, Arrays.asList(
                new ItemStack(Material.DIAMOND_BLOCK, 3),
                new ItemStack(Material.GOLDEN_APPLE, 12),
                new ItemStack(Material.TNT, 32)
        )));
        tiers.add(new AirdropTier("&3[5] Хазинаи Баҳрӣ (9%)", 9, Arrays.asList(
                new ItemStack(Material.TRIDENT, 1),
                new ItemStack(Material.HEART_OF_THE_SEA, 1),
                new ItemStack(Material.DIAMOND_BLOCK, 4)
        )));
        tiers.add(new AirdropTier("&9[6] Эпикӣ (7%)", 7, Arrays.asList(
                new ItemStack(Material.NETHERITE_INGOT, 2),
                new ItemStack(Material.TOTEM_OF_UNDYING, 1),
                new ItemStack(Material.GOLDEN_APPLE, 16)
        )));
        tiers.add(new AirdropTier("&5[7] Сояи Незер (5%)", 5, Arrays.asList(
                new ItemStack(Material.NETHERITE_INGOT, 4),
                new ItemStack(Material.ANCIENT_DEBRIS, 8),
                new ItemStack(Material.END_CRYSTAL, 8)
        )));
        tiers.add(new AirdropTier("&d[8] Афсонавӣ (4%)", 4, Arrays.asList(
                new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 2),
                new ItemStack(Material.NETHERITE_BLOCK, 1),
                new ItemStack(Material.TOTEM_OF_UNDYING, 2)
        )));
        tiers.add(new AirdropTier("&6[9] Шоҳона (2%)", 2, Arrays.asList(
                new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 4),
                new ItemStack(Material.NETHERITE_BLOCK, 2),
                new ItemStack(Material.BEACON, 1)
        )));
        tiers.add(new AirdropTier("&4&l[10] МИФӢ / БЕҲТАРИН (1%)", 1, Arrays.asList(
                new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 8),
                new ItemStack(Material.NETHERITE_BLOCK, 4),
                new ItemStack(Material.ELYTRA, 1),
                new ItemStack(Material.TOTEM_OF_UNDYING, 3)
        )));
    }

    private void pickNextAirdrop() {
        nextWorld = griefWorlds.get(random.nextInt(griefWorlds.size()));
        int totalWeight = tiers.stream().mapToInt(t -> t.weight).sum();
        int r = random.nextInt(totalWeight);
        int current = 0;
        for (AirdropTier tier : tiers) {
            current += tier.weight;
            if (r < current) {
                nextTier = tier;
                break;
            }
        }
    }

    private void spawnAirdrop() {
        World world = Bukkit.getWorld(nextWorld);
        if (world == null) {
            world = Bukkit.getWorlds().get(0);
        }

        int x = random.nextInt(2000) - 1000;
        int z = random.nextInt(2000) - 1000;
        int y = world.getHighestBlockYAt(x, z) + 1;

        Location loc = new Location(world, x, y, z);
        Block block = loc.getBlock();
        block.setType(Material.CHEST);

        if (block.getState() instanceof Chest chest) {
            chest.setCustomName(color(nextTier.name));
            chest.update();
            Inventory inv = chest.getInventory();
            for (ItemStack item : nextTier.loot) {
                inv.addItem(item.clone());
            }
        }

        world.strikeLightningEffect(loc);
        Bukkit.broadcastMessage(color("&8&m----------------------------------------"));
        Bukkit.broadcastMessage(color("&6&l[АИРДРОП АФТИД!]"));
        Bukkit.broadcastMessage(color("&fНамуд: " + nextTier.name));
        Bukkit.broadcastMessage(color("&fҶаҳон: &b" + getWorldDisplay(world.getName())));
        Bukkit.broadcastMessage(color("&fКоординатҳо: &eX: " + x + " | Y: " + y + " | Z: " + z));
        Bukkit.broadcastMessage(color("&8&m----------------------------------------"));
    }

    private String getWorldDisplay(String worldName) {
        if (worldName.equalsIgnoreCase("grief1")) return "Гриф #1";
        if (worldName.equalsIgnoreCase("grief2")) return "Гриф #2";
        return worldName;
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("airdrop")) {
            int min = secondsLeft / 60;
            int sec = secondsLeft % 60;
            sender.sendMessage(color("&6&l[АИРДРОП] &fМаълумоти навбатӣ:"));
            sender.sendMessage(color("&7• &fАирдропи навбатӣ: " + nextTier.name));
            sender.sendMessage(color("&7• &fҶаҳони интихобшуда: &b" + getWorldDisplay(nextWorld)));
            sender.sendMessage(color("&7• &fВақти боқимонда: &e" + min + " дақ. " + sec + " сон."));
            return true;
        }
        if (command.getName().equalsIgnoreCase("airdropforce")) {
            spawnAirdrop();
            secondsLeft = 900;
            pickNextAirdrop();
            sender.sendMessage(color("&aАирдроп фавран партофта шуд!"));
            return true;
        }
        return false;
    }
}
