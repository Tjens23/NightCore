package su.nightexpress.nightcore.integration;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.milkbowl.vault.chat.Chat;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.permission.Permission;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.server.ServiceRegisterEvent;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightCore;

public class VaultHook {
   private static NightCore core;
   private static Economy economy;
   private static Permission permission;
   private static Chat chat;

   public static void load(@NotNull NightCore core) {
      VaultHook.core = core;
      setPermission();
      setEconomy();
      setChat();
   }

   public static void shutdown() {
      economy = null;
      permission = null;
      chat = null;
      core = null;
   }

   @Nullable
   private static <T> T getProvider(@NotNull Class<T> clazz) {
      RegisteredServiceProvider<T> provider = core.getServer().getServicesManager().getRegistration(clazz);
      return provider == null ? null : provider.getProvider();
   }

   private static void setPermission() {
      permission = (Permission)getProvider(Permission.class);
      if (permission != null) {
         core.info("Found permissions provider: " + permission.getName());
      }

   }

   /** @deprecated */
   @Deprecated
   private static void setEconomy() {
      economy = (Economy)getProvider(Economy.class);
      if (economy != null) {
         core.info("Found economy provider: " + economy.getName());
      }

   }

   private static void setChat() {
      chat = (Chat)getProvider(Chat.class);
      if (chat != null) {
         core.info("Found chat provider: " + chat.getName());
      }

   }

   public static void onServiceRegisterEvent(@NotNull ServiceRegisterEvent event) {
      Object provider = event.getProvider().getProvider();
      if (economy == null && provider instanceof Economy) {
         setEconomy();
      } else if (permission == null && provider instanceof Permission) {
         setPermission();
      } else if (chat == null && provider instanceof Chat) {
         setChat();
      }

   }

   public static boolean hasPermissions() {
      return permission != null;
   }

   @Nullable
   public static Permission getPermissions() {
      return permission;
   }

   public static boolean hasChat() {
      return chat != null;
   }

   @Nullable
   public static Chat getChat() {
      return chat;
   }

   /** @deprecated */
   @Deprecated
   public static boolean hasEconomy() {
      return economy != null;
   }

   /** @deprecated */
   @Deprecated
   @Nullable
   public static Economy getEconomy() {
      return economy;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static String getEconomyName() {
      return hasEconomy() ? economy.getName() : "null";
   }

   @NotNull
   public static String getPermissionGroup(@NotNull Player player) {
      if (hasPermissions() && permission.hasGroupSupport()) {
         String group = permission.getPrimaryGroup(player);
         return group == null ? "" : group.toLowerCase();
      } else {
         return "";
      }
   }

   @NotNull
   public static Set<String> getPermissionGroups(@NotNull Player player) {
      if (hasPermissions() && permission.hasGroupSupport()) {
         String[] groups = permission.getPlayerGroups(player);
         if (groups == null) {
            groups = new String[]{getPermissionGroup(player)};
         }

         return (Set)Stream.of(groups).map(String::toLowerCase).collect(Collectors.toSet());
      } else {
         return Collections.emptySet();
      }
   }

   @NotNull
   public static String getPrefix(@NotNull Player player) {
      return hasChat() ? chat.getPlayerPrefix(player) : "";
   }

   @NotNull
   public static String getSuffix(@NotNull Player player) {
      return hasChat() ? chat.getPlayerSuffix(player) : "";
   }

   /** @deprecated */
   @Deprecated
   public static double getBalance(@NotNull Player player) {
      return getBalance((OfflinePlayer)player);
   }

   /** @deprecated */
   @Deprecated
   public static double getBalance(@NotNull OfflinePlayer player) {
      return economy.getBalance(player);
   }

   /** @deprecated */
   @Deprecated
   public static boolean addMoney(@NotNull Player player, double amount) {
      return deposit((OfflinePlayer)player, amount);
   }

   /** @deprecated */
   @Deprecated
   public static boolean addMoney(@NotNull OfflinePlayer player, double amount) {
      return deposit(player, amount);
   }

   /** @deprecated */
   @Deprecated
   public static boolean deposit(@NotNull Player player, double amount) {
      return deposit((OfflinePlayer)player, amount);
   }

   /** @deprecated */
   @Deprecated
   public static boolean deposit(@NotNull OfflinePlayer player, double amount) {
      return economy.depositPlayer(player, Math.abs(amount)).transactionSuccess();
   }

   /** @deprecated */
   @Deprecated
   public static boolean takeMoney(@NotNull Player player, double amount) {
      return withdraw((OfflinePlayer)player, amount);
   }

   /** @deprecated */
   @Deprecated
   public static boolean takeMoney(@NotNull OfflinePlayer player, double amount) {
      return withdraw(player, Math.abs(amount));
   }

   /** @deprecated */
   @Deprecated
   public static boolean withdraw(@NotNull Player player, double amount) {
      return withdraw((OfflinePlayer)player, amount);
   }

   /** @deprecated */
   @Deprecated
   public static boolean withdraw(@NotNull OfflinePlayer player, double amount) {
      return economy.withdrawPlayer(player, Math.abs(amount)).transactionSuccess();
   }
}
