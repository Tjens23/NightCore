package su.nightexpress.nightcore.language;

import java.io.File;
import java.io.InputStream;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.NightCorePlugin;
import su.nightexpress.nightcore.config.FileConfig;
import su.nightexpress.nightcore.language.entry.LangElement;
import su.nightexpress.nightcore.manager.SimpleManager;
import su.nightexpress.nightcore.util.Plugins;
import su.nightexpress.nightcore.util.Reflex;
import su.nightexpress.nightcore.util.StringUtil;

public class LangManager extends SimpleManager<NightCorePlugin> {
   public static final String DEFAULT_LANGUAGE = "en";
   public static final String DIR_LANG = "/lang/";
   private FileConfig config;

   public LangManager(@NotNull NightCorePlugin plugin) {
      super(plugin);
   }

   protected void onLoad() {
      this.plugin.extractResources("/lang/");
      String langCode = this.plugin.getLanguage();
      String realCode = this.validateConfig(langCode);
      this.config = FileConfig.loadOrExtract(this.plugin, "/lang/", this.getFileName(realCode));
   }

   protected void onShutdown() {
   }

   private boolean isPacked(@NotNull String filePath) {
      if (!filePath.startsWith("/")) {
         filePath = "/" + filePath;
      }

      try {
         InputStream inputStream = this.plugin.getClass().getResourceAsStream(filePath);

         boolean var3;
         try {
            var3 = inputStream != null;
         } catch (Throwable var6) {
            if (inputStream != null) {
               try {
                  inputStream.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (inputStream != null) {
            inputStream.close();
         }

         return var3;
      } catch (Exception var7) {
         return false;
      }
   }

   @NotNull
   private String validateConfig(@NotNull String langCode) {
      String fileName = this.getFileName(langCode);
      File file = new File(String.valueOf(this.plugin.getDataFolder()) + "/lang/", fileName);
      if (!file.exists() && !isDefault(langCode)) {
         if (this.isPacked("/lang/" + fileName)) {
            return langCode;
         } else {
            this.plugin.warn("Locale file for '" + langCode + "' language not found. Using default 'en' locale.");
            return "en";
         }
      } else {
         return langCode;
      }
   }

   public void loadEntries(@NotNull Class<?> clazz) {
      Reflex.getFields(clazz, LangElement.class).forEach((entry) -> {
         entry.load(this.plugin);
      });
   }

   /** @deprecated */
   @Deprecated
   public void loadEnum(@NotNull Class<? extends Enum<?>> clazz) {
      Enum[] var2 = (Enum[])clazz.getEnumConstants();
      int var3 = var2.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         Object eName = var2[var4];
         String name = eName.toString();
         String var10000 = clazz.getSimpleName();
         String path = var10000 + "." + name;
         String val = StringUtil.capitalizeUnderscored(name);
         this.getConfig().addMissing(path, val);
      }

   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public String getEnum(@NotNull Enum<?> entry) {
      String var10000 = entry.getDeclaringClass().getSimpleName();
      String path = var10000 + "." + entry.name();
      String locEnum = this.config.getString(path);
      if (locEnum == null && Plugins.getCore() != this.plugin) {
         return Plugins.getCore().getLangManager().getEnum(entry);
      } else {
         return locEnum == null ? StringUtil.capitalizeFully(entry.name()) : locEnum;
      }
   }

   public static boolean isDefault(@NotNull String langCode) {
      return langCode.equalsIgnoreCase("en");
   }

   @NotNull
   public String getFileName(@NotNull String langCode) {
      return "messages_" + langCode + ".yml";
   }

   @NotNull
   public FileConfig getConfig() {
      return this.config;
   }
}
