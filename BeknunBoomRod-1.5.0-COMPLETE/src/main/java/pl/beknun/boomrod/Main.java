package pl.beknun.boomrod;

import java.util.List;
import java.util.Objects;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;

public final class Main extends JavaPlugin implements Listener {
    private NamespacedKey rodKey;
    private double range;
    private double damageRadius;
    private double targetHealth;
    private boolean fireEnabled;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        range = Math.max(1.0, getConfig().getDouble("range", 45.0));
        damageRadius = Math.max(0.0, getConfig().getDouble("damage-radius", 4.0));
        targetHealth = Math.max(1.0, Math.min(20.0, getConfig().getDouble("target-health", 4.0)));
        fireEnabled = getConfig().getBoolean("fire-enabled", true);
        rodKey = new NamespacedKey(this, "boomrod");
        getServer().getPluginManager().registerEvents(this, this);
        Objects.requireNonNull(getCommand("boomrod"), "Missing boomrod command in plugin.yml").setExecutor(this);
        getLogger().info("BeknunBoomRod 1.5.0 enabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("boomrod")) return false;
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by a player.");
            return true;
        }
        if (!player.hasPermission("boomrod.give")) {
            player.sendMessage("§cNie masz uprawnienia boomrod.give.");
            return true;
        }

        ItemStack rod = new ItemStack(Material.FISHING_ROD);
        ItemMeta meta = rod.getItemMeta();
        meta.setDisplayName("§c§lBeknun BoomRod");
        meta.setLore(List.of("§7Jednorazowa wedka", "§ePPM, aby wywolac eksplozje"));
        meta.getPersistentDataContainer().set(rodKey, PersistentDataType.BYTE, (byte) 1);
        rod.setItemMeta(meta);
        player.getInventory().addItem(rod).values().forEach(left ->
                player.getWorld().dropItemNaturally(player.getLocation(), left));
        player.sendMessage("§aOtrzymales §c§lBeknun BoomRod§a!");
        return true;
    }

    @EventHandler
    public void onRodUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (!isBoomRod(item)) return;
        event.setCancelled(true);

        Player shooter = event.getPlayer();
        RayTraceResult hit = shooter.getWorld().rayTraceBlocks(
                shooter.getEyeLocation(), shooter.getEyeLocation().getDirection(), range);

        if (hit == null || hit.getHitPosition() == null) {
            shooter.sendMessage("§cNie trafiles w blok w zasiegu " + (int) range + " blokow. Wedka nie zostala zuzyta.");
            return;
        }

        Location impact = hit.getHitPosition().toLocation(shooter.getWorld());
        triggerBlast(shooter, impact);
        item.setAmount(item.getAmount() - 1);
    }

    private boolean isBoomRod(ItemStack item) {
        if (item == null || item.getType() != Material.FISHING_ROD || !item.hasItemMeta()) return false;
        Byte marker = item.getItemMeta().getPersistentDataContainer().get(rodKey, PersistentDataType.BYTE);
        return marker != null && marker == (byte) 1;
    }

    private void triggerBlast(Player shooter, Location impact) {
        World world = impact.getWorld();
        world.spawnParticle(Particle.EXPLOSION_EMITTER, impact, 1, 0, 0, 0, 0);
        world.spawnParticle(Particle.FLAME, impact, 45, 0.8, 0.5, 0.8, 0.03);
        world.spawnParticle(Particle.SMOKE, impact, 35, 0.7, 0.5, 0.7, 0.02);
        world.playSound(impact, Sound.ENTITY_GENERIC_EXPLODE, 2.0f, 0.8f);

        for (Player target : world.getPlayers()) {
            if (target.getLocation().distanceSquared(impact) <= damageRadius * damageRadius
                    && target.getHealth() > targetHealth) {
                target.setHealth(targetHealth);
            }
        }
        if (fireEnabled) placeFire3x3(impact);
        shooter.sendMessage("§c§lBOOM! §7Trafienie potwierdzone.");
    }

    private void placeFire3x3(Location impact) {
        World world = impact.getWorld();
        Block center = impact.getBlock();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                Block ground = world.getBlockAt(center.getX() + x, center.getY() - 1, center.getZ() + z);
                Block above = ground.getRelative(0, 1, 0);
                if (ground.getType().isSolid() && above.getType().isAir()) above.setType(Material.FIRE);
            }
        }
    }
}
