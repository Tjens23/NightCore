package su.nightexpress.nightcore.language;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.NightCore;
import su.nightexpress.nightcore.config.FileConfig;
import su.nightexpress.nightcore.util.BukkitThing;
import su.nightexpress.nightcore.util.FileUtil;
import su.nightexpress.nightcore.util.StringUtil;
import su.nightexpress.nightcore.util.Version;

public class LangAssets {
   private static FileConfig config;

   public static void load(@NotNull NightCore core) {
      String langCode = core.getLanguage();
      String assetsCode = downloadAssets(core, langCode);
      config = FileConfig.loadOrExtract(core, "/lang/", getFileName(assetsCode));
      if (Version.isAtLeast(Version.MC_1_21)) {
         loadDamageTypes();
      }

   }

   public static void shutdown() {
      config.saveChanges();
      config = null;
   }

   private static void loadDamageTypes() {
      BukkitThing.allFromRegistry(Registry.DAMAGE_TYPE).forEach((damageType) -> {
         getOrCreate("DamageType", (Keyed)damageType);
      });
   }

   @NotNull
   private static String downloadAssets(@NotNull NightCore plugin, @NotNull String langCode) {
      File file = new File(plugin.getDataFolder().getAbsolutePath() + "/lang/", getFileName(langCode));
      if (file.exists()) {
         return langCode;
      } else {
         FileUtil.create(file);
         String url = "https://github.com/nulli0n/nightcore-spigot/raw/master/assets/" + langCode + ".yml";

         try {
            BufferedInputStream in = new BufferedInputStream((new URL(url)).openStream());

            String var8;
            try {
               FileOutputStream fileOutputStream = new FileOutputStream(file);

               try {
                  plugin.info("Downloading '" + langCode + "' assets from github...");
                  byte[] dataBuffer = new byte[1024];

                  int bytesRead;
                  while((bytesRead = in.read(dataBuffer, 0, 1024)) != -1) {
                     fileOutputStream.write(dataBuffer, 0, bytesRead);
                  }

                  var8 = langCode;
               } catch (Throwable var11) {
                  try {
                     fileOutputStream.close();
                  } catch (Throwable var10) {
                     var11.addSuppressed(var10);
                  }

                  throw var11;
               }

               fileOutputStream.close();
            } catch (Throwable var12) {
               try {
                  in.close();
               } catch (Throwable var9) {
                  var12.addSuppressed(var9);
               }

               throw var12;
            }

            in.close();
            return var8;
         } catch (IOException var13) {
            plugin.error("Could not download language assets for '" + langCode + "' (no such assets?).");
            return LangManager.isDefault(langCode) ? langCode : downloadAssets(plugin, "en");
         }
      }
   }

   @NotNull
   private static String getFileName(@NotNull String langCode) {
      return "assets_" + langCode + ".yml";
   }

   @NotNull
   public static FileConfig getConfig() {
      return config;
   }

   @NotNull
   public static String get(@NotNull PotionEffectType type) {
      return getAsset("PotionEffectType", (Keyed)type);
   }

   @NotNull
   public static String get(@NotNull EntityType type) {
      return getAsset("EntityType", (Keyed)type);
   }

   @NotNull
   public static String get(@NotNull Material type) {
      return getAsset("Material", (Keyed)type);
   }

   @NotNull
   public static String get(@NotNull World world) {
      return getOrCreate("World", (Keyed)world);
   }

   @NotNull
   public static String get(@NotNull Enchantment enchantment) {
      return getOrCreate("Enchantment", (Keyed)enchantment);
   }

   @NotNull
   public static String get(@NotNull DamageType damageType) {
      return getOrCreate("DamageType", (Keyed)damageType);
   }

   @NotNull
   public static String getAsset(@NotNull String path, @NotNull Keyed keyed) {
      return getAsset(path, BukkitThing.toString(keyed));
   }

   @NotNull
   public static String getAsset(@NotNull String path, @NotNull String nameRaw) {
      return (String)getAsset(path + "." + nameRaw).orElse(nameRaw);
   }

   @NotNull
   public static Optional<String> getAsset(@NotNull String path) {
      return Optional.ofNullable(config.getString(path));
   }

   @NotNull
   public static String getOrCreate(@NotNull String path, @NotNull Keyed keyed) {
      return getOrCreate(path, BukkitThing.toString(keyed));
   }

   @NotNull
   public static String getOrCreate(@NotNull String path, @NotNull String nameRaw) {
      config.addMissing(path + "." + nameRaw, StringUtil.capitalizeUnderscored(nameRaw));
      return getAsset(path, nameRaw);
   }
}
