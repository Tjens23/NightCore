package su.nightexpress.nightcore.util;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.md_5.bungee.api.ChatMessageType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.geysermc.floodgate.api.FloodgateApi;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.integration.VaultHook;
import su.nightexpress.nightcore.util.text.NightMessage;
import su.nightexpress.nightcore.util.text.TextRoot;

public class Players {
   public static final String PLAYER_COMMAND_PREFIX = "player:";

   @NotNull
   public static Set<Player> getOnline() {
      return new HashSet(Bukkit.getServer().getOnlinePlayers());
   }

   @NotNull
   public static List<String> playerNames() {
      return playerNames((Player)null);
   }

   @NotNull
   public static List<String> playerNames(@Nullable Player viewer) {
      return getOnline().stream().filter((player) -> {
         return viewer == null || viewer.canSee(player);
      }).map(Player::getName).sorted(String::compareTo).toList();
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static List<String> realPlayerNames() {
      return realPlayerNames((Player)null);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static List<String> realPlayerNames(@Nullable Player viewer) {
      return playerNames(viewer, false);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static List<String> playerNames(@Nullable Player viewer, boolean includeCustom) {
      return playerNames(viewer);
   }

   @NotNull
   public static Optional<Player> find(@NotNull String nameOrNick) {
      return Optional.ofNullable(getPlayer(nameOrNick));
   }

   @Nullable
   public static Player getPlayer(@NotNull String name) {
      return Bukkit.getServer().getPlayer(name);
   }

   public static boolean isBedrock(@NotNull Player player) {
      return Plugins.hasFloodgate() && FloodgateApi.getInstance().isFloodgatePlayer(player.getUniqueId());
   }

   public static boolean isReal(@NotNull Player player) {
      return Bukkit.getServer().getPlayer(player.getUniqueId()) != null;
   }

   @NotNull
   public static String getPermissionGroup(@NotNull Player player) {
      return Plugins.hasVault() && VaultHook.hasPermissions() ? VaultHook.getPermissionGroup(player).toLowerCase() : "default";
   }

   @NotNull
   public static Set<String> getPermissionGroups(@NotNull Player player) {
      return Plugins.hasVault() && VaultHook.hasPermissions() ? VaultHook.getPermissionGroups(player) : Set.of("default");
   }

   @NotNull
   public static String getPrefix(@NotNull Player player) {
      return Plugins.hasVault() ? VaultHook.getPrefix(player) : "";
   }

   @NotNull
   public static String getSuffix(@NotNull Player player) {
      return Plugins.hasVault() ? VaultHook.getSuffix(player) : "";
   }

   public static void sendModernMessage(@NotNull CommandSender sender, @NotNull String message) {
      NightMessage.create(message).send(sender);
   }

   public static void sendActionBarText(@NotNull Player player, @NotNull String message) {
      sendActionBar(player, NightMessage.create(message));
   }

   public static void sendActionBar(@NotNull Player player, @NotNull TextRoot message) {
      player.spigot().sendMessage(ChatMessageType.ACTION_BAR, message.parseIfAbsent());
   }

   public static void dispatchCommands(@NotNull Player player, @NotNull String... commands) {
      String[] var2 = commands;
      int var3 = commands.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         String command = var2[var4];
         dispatchCommand(player, command);
      }

   }

   public static void dispatchCommands(@NotNull Player player, @NotNull List<String> commands) {
      Iterator var2 = commands.iterator();

      while(var2.hasNext()) {
         String command = (String)var2.next();
         dispatchCommand(player, command);
      }

   }

   public static void dispatchCommand(@NotNull Player player, @NotNull String command) {
      CommandSender sender = Bukkit.getConsoleSender();
      if (command.startsWith("player:")) {
         command = command.substring("player:".length());
         sender = player;
      }

      command = ((String)Placeholders.forPlayerWithPAPI(player).apply(command)).trim();
      Bukkit.dispatchCommand((CommandSender)sender, command);
   }

   public static boolean hasEmptyInventory(@NotNull Player player) {
      return Stream.of(player.getInventory().getContents()).allMatch((item) -> {
         return item == null || item.getType().isAir();
      });
   }

   public static boolean hasEmptyContents(@NotNull Player player) {
      return Stream.of(player.getInventory().getContents()).allMatch((item) -> {
         return item == null || item.getType().isAir();
      });
   }

   public static int countItemSpace(@NotNull Player player, @NotNull ItemStack item) {
      int stackSize = item.getType().getMaxStackSize();
      return Stream.of(player.getInventory().getContents()).mapToInt((itemHas) -> {
         if (itemHas != null && !itemHas.getType().isAir()) {
            return itemHas.isSimilar(item) ? stackSize - itemHas.getAmount() : 0;
         } else {
            return stackSize;
         }
      }).sum();
   }

   public static int countItem(@NotNull Player player, @NotNull Predicate<ItemStack> predicate) {
      return Stream.of(player.getInventory().getContents()).filter((item) -> {
         return item != null && predicate.test(item);
      }).mapToInt(ItemStack::getAmount).sum();
   }

   public static int countItem(@NotNull Player player, @NotNull ItemStack item) {
      Objects.requireNonNull(item);
      return countItem(player, item::isSimilar);
   }

   public static int countItem(@NotNull Player player, @NotNull Material material) {
      return countItem(player, (itemHas) -> {
         return itemHas.getType() == material;
      });
   }

   public static void takeItem(@NotNull Player player, @NotNull ItemStack item) {
      takeItem(player, (ItemStack)item, -1);
   }

   public static void takeItem(@NotNull Player player, @NotNull ItemStack item, int amount) {
      takeItem(player, (itemHas) -> {
         return itemHas.isSimilar(item);
      }, amount);
   }

   public static void takeItem(@NotNull Player player, @NotNull Material material) {
      takeItem(player, (Material)material, -1);
   }

   public static void takeItem(@NotNull Player player, @NotNull Material material, int amount) {
      takeItem(player, (itemHas) -> {
         return itemHas.getType() == material;
      }, amount);
   }

   public static void takeItem(@NotNull Player player, @NotNull Predicate<ItemStack> predicate) {
      takeItem(player, (Predicate)predicate, -1);
   }

   public static void takeItem(@NotNull Player player, @NotNull Predicate<ItemStack> predicate, int amount) {
      int takenAmount = 0;
      Inventory inventory = player.getInventory();
      ItemStack[] var5 = inventory.getContents();
      int var6 = var5.length;

      for(int var7 = 0; var7 < var6; ++var7) {
         ItemStack itemHas = var5[var7];
         if (itemHas != null && predicate.test(itemHas)) {
            if (amount < 0) {
               itemHas.setAmount(0);
            } else {
               int hasAmount = itemHas.getAmount();
               if (takenAmount + hasAmount > amount) {
                  int diff = takenAmount + hasAmount - amount;
                  itemHas.setAmount(diff);
                  break;
               }

               itemHas.setAmount(0);
               if ((takenAmount += hasAmount) == amount) {
                  break;
               }
            }
         }
      }

   }

   public static void addItem(@NotNull Player player, @NotNull ItemStack... items) {
      ItemStack[] var2 = items;
      int var3 = items.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         ItemStack item = var2[var4];
         addItem(player, item, item.getAmount());
      }

   }

   public static void addItem(@NotNull Player player, @NotNull ItemStack itemStack, int amount) {
      if (amount > 0 && !itemStack.getType().isAir()) {
         World world = player.getWorld();
         ItemStack split = new ItemStack(itemStack);
         int realAmount = Math.min(split.getMaxStackSize(), amount);
         split.setAmount(realAmount);
         player.getInventory().addItem(new ItemStack[]{split}).values().forEach((left) -> {
            world.dropItem(player.getLocation(), left);
         });
         amount -= realAmount;
         if (amount > 0) {
            addItem(player, itemStack, amount);
         }

      }
   }
}
