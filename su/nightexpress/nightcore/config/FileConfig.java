package su.nightexpress.nightcore.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightCorePlugin;
import su.nightexpress.nightcore.util.BukkitThing;
import su.nightexpress.nightcore.util.Colorizer;
import su.nightexpress.nightcore.util.FileUtil;
import su.nightexpress.nightcore.util.ItemNbt;
import su.nightexpress.nightcore.util.ItemUtil;
import su.nightexpress.nightcore.util.LocationUtil;
import su.nightexpress.nightcore.util.NumberUtil;
import su.nightexpress.nightcore.util.Reflex;
import su.nightexpress.nightcore.util.StringUtil;
import su.nightexpress.nightcore.util.bukkit.NightItem;
import su.nightexpress.nightcore.util.bukkit.NightSound;
import su.nightexpress.nightcore.util.text.NightMessage;

public class FileConfig extends YamlConfiguration {
   public static final String EXTENSION = ".yml";
   private final File file;
   private boolean changed;

   public FileConfig(@NotNull String path, @NotNull String file) {
      this(new File(path, file));
   }

   public FileConfig(@NotNull File file) {
      this.changed = false;
      this.options().width(512);
      FileUtil.create(file);
      this.file = file;
      this.reload();
   }

   public static boolean isConfig(@NotNull File file) {
      return file.getName().endsWith(".yml");
   }

   @NotNull
   public static String getName(@NotNull File file) {
      String name = file.getName();
      return isConfig(file) ? name.substring(0, name.length() - ".yml".length()) : name;
   }

   @NotNull
   public static FileConfig loadOrExtract(@NotNull NightCorePlugin plugin, @NotNull String path, @NotNull String file) {
      if (!path.endsWith("/")) {
         path = path + "/";
      }

      return loadOrExtract(plugin, path + file);
   }

   @NotNull
   public static FileConfig loadOrExtract(@NotNull NightCorePlugin plugin, @NotNull String filePath) {
      if (!filePath.startsWith("/")) {
         filePath = "/" + filePath;
      }

      String var10002 = String.valueOf(plugin.getDataFolder());
      File file = new File(var10002 + filePath);
      if (FileUtil.create(file)) {
         try {
            InputStream input = plugin.getClass().getResourceAsStream(filePath);

            try {
               if (input != null) {
                  FileUtil.copy(input, file);
               }
            } catch (Throwable var7) {
               if (input != null) {
                  try {
                     input.close();
                  } catch (Throwable var6) {
                     var7.addSuppressed(var6);
                  }
               }

               throw var7;
            }

            if (input != null) {
               input.close();
            }
         } catch (Exception var8) {
            var8.printStackTrace();
         }
      }

      return new FileConfig(file);
   }

   @NotNull
   public static List<FileConfig> loadAll(@NotNull String path) {
      return loadAll(path, false);
   }

   @NotNull
   public static List<FileConfig> loadAll(@NotNull String path, boolean deep) {
      return FileUtil.getConfigFiles(path, deep).stream().map(FileConfig::new).toList();
   }

   public void initializeOptions(@NotNull Class<?> clazz) {
      initializeOptions(clazz, this);
   }

   public static void initializeOptions(@NotNull Class<?> clazz, @NotNull FileConfig config) {
      Iterator var2 = Reflex.getFields(clazz, ConfigValue.class).iterator();

      while(var2.hasNext()) {
         ConfigValue<?> value = (ConfigValue)var2.next();
         value.read(config);
      }

   }

   @NotNull
   public File getFile() {
      return this.file;
   }

   public void save() {
      try {
         this.save(this.file);
      } catch (IOException var2) {
         var2.printStackTrace();
      }

   }

   public boolean saveChanges() {
      if (!this.changed) {
         return false;
      } else {
         this.save();
         this.changed = false;
         return true;
      }
   }

   public boolean reload() {
      try {
         this.load(this.file);
         this.changed = false;
         return true;
      } catch (InvalidConfigurationException | IOException var2) {
         var2.printStackTrace();
         return false;
      }
   }

   public boolean addMissing(@NotNull String path, @Nullable Object val) {
      if (this.contains(path)) {
         return false;
      } else {
         this.set(path, val);
         return true;
      }
   }

   public void set(@NotNull String path, @Nullable Object value) {
      if (value instanceof Writeable) {
         Writeable writeable = (Writeable)value;
         writeable.write(this, path);
         this.changed = true;
      } else {
         if (value instanceof String) {
            String str = (String)value;
            value = Colorizer.plain(str);
         } else if (value instanceof Collection) {
            Collection<?> collection = (Collection)value;
            List<Object> list = new ArrayList(collection);
            list.replaceAll((obj) -> {
               Object var10000;
               if (obj instanceof String) {
                  String str = (String)obj;
                  var10000 = Colorizer.plain(str);
               } else {
                  var10000 = obj;
               }

               return var10000;
            });
            value = list;
         } else if (value instanceof Location) {
            Location location = (Location)value;
            value = LocationUtil.serialize(location);
         } else if (value instanceof Enum) {
            Enum<?> en = (Enum)value;
            value = en.name();
         }

         super.set(path, value);
         this.changed = true;
      }
   }

   public void setComments(@NotNull String path, @Nullable String... comments) {
      this.setComments(path, Arrays.asList(comments));
   }

   public void setInlineComments(@NotNull String path, @Nullable String... comments) {
      this.setInlineComments(path, Arrays.asList(comments));
   }

   public void setComments(@NotNull String path, @Nullable List<String> comments) {
      if (!this.getComments(path).equals(comments)) {
         super.setComments(path, comments);
         this.changed = true;
      }
   }

   public void setInlineComments(@NotNull String path, @Nullable List<String> comments) {
      super.setInlineComments(path, comments);
   }

   public boolean remove(@NotNull String path) {
      if (!this.contains(path)) {
         return false;
      } else {
         this.set(path, (Object)null);
         return true;
      }
   }

   @NotNull
   public Set<String> getSection(@NotNull String path) {
      ConfigurationSection section = this.getConfigurationSection(path);
      return section == null ? Collections.emptySet() : section.getKeys(false);
   }

   @Nullable
   public String getString(@NotNull String path) {
      String str = super.getString(path);
      return str != null && !str.isEmpty() ? str : null;
   }

   @NotNull
   public String getString(@NotNull String path, @Nullable String def) {
      String str = super.getString(path, def);
      return str == null ? "" : str;
   }

   @NotNull
   public Set<String> getStringSet(@NotNull String path) {
      return new HashSet(this.getStringList(path));
   }

   /** @deprecated */
   @Deprecated
   @Nullable
   public Location getLocation(@NotNull String path) {
      String raw = this.getString(path);
      return raw == null ? null : LocationUtil.deserialize(raw);
   }

   public int[] getIntArray(@NotNull String path) {
      return this.getIntArray(path, new int[0]);
   }

   public int[] getIntArray(@NotNull String path, int[] def) {
      String str = this.getString(path);
      return str == null ? def : NumberUtil.getIntArray(str);
   }

   public void setIntArray(@NotNull String path, int[] arr) {
      if (arr == null) {
         this.set(path, (Object)null);
      } else {
         this.set(path, String.join(",", IntStream.of(arr).boxed().map(String::valueOf).toList()));
      }
   }

   @NotNull
   public String[] getStringArray(@NotNull String path) {
      return this.getStringArray(path, new String[0]);
   }

   @NotNull
   public String[] getStringArray(@NotNull String path, @NotNull String[] def) {
      String str = this.getString(path);
      return str == null ? def : str.split(",");
   }

   public void setStringArray(@NotNull String path, String[] arr) {
      if (arr == null) {
         this.set(path, (Object)null);
      } else {
         this.set(path, String.join(",", arr));
      }
   }

   @Nullable
   public <T extends Enum<T>> T getEnum(@NotNull String path, @NotNull Class<T> clazz) {
      return (Enum)StringUtil.getEnum(this.getString(path), clazz).orElse((Object)null);
   }

   @NotNull
   public <T extends Enum<T>> T getEnum(@NotNull String path, @NotNull Class<T> clazz, @NotNull T def) {
      return (Enum)StringUtil.getEnum(this.getString(path), clazz).orElse(def);
   }

   @NotNull
   public <T extends Enum<T>> List<T> getEnumList(@NotNull String path, @NotNull Class<T> clazz) {
      return this.getStringSet(path).stream().map((str) -> {
         return (Enum)StringUtil.getEnum(str, clazz).orElse((Object)null);
      }).filter(Objects::nonNull).toList();
   }

   @NotNull
   public NightItem getCosmeticItem(@NotNull String path, @NotNull NightItem def) {
      return this.contains(path) ? this.getCosmeticItem(path) : def;
   }

   @NotNull
   public NightItem getCosmeticItem(@NotNull String path) {
      return NightItem.read(this, path);
   }

   @NotNull
   public NightSound getSound(@NotNull String path) {
      return this.contains(path + ".Name") ? NightSound.read(this, path) : NightSound.deserialize(this.getString(path, "null"));
   }

   public void setSound(@NotNull String path, @NotNull NightSound sound) {
      this.set(path, sound.serialize());
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemStack getItem(@NotNull String path, @Nullable ItemStack def) {
      ItemStack item = this.getItem(path);
      return item.getType().isAir() && def != null ? def : item;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public ItemStack getItem(@NotNull String path) {
      if (!path.isEmpty() && !path.endsWith(".")) {
         path = path + ".";
      }

      Material material = BukkitThing.getMaterial(this.getString(path + "Material", BukkitThing.toString(Material.AIR)));
      if (material != null && !material.isAir()) {
         ItemStack item = new ItemStack(material);
         item.setAmount(this.getInt(path + "Amount", 1));
         String headTexture = this.getString(path + "Head_Texture");
         String name;
         if (headTexture != null && !headTexture.isEmpty()) {
            try {
               byte[] decoded = Base64.getDecoder().decode(headTexture);
               String decodedStr = new String(decoded, StandardCharsets.UTF_8);
               JsonElement element = JsonParser.parseString(decodedStr);
               name = element.getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
               name = name.substring("http://textures.minecraft.net/texture/".length());
               this.set(path + "SkinURL", name);
               this.remove(path + "Head_Texture");
            } catch (Exception var15) {
               var15.printStackTrace();
            }
         }

         String headSkin = this.getString(path + "SkinURL");
         if (headSkin != null) {
            ItemUtil.setHeadSkin(item, headSkin);
         }

         ItemMeta meta = item.getItemMeta();
         if (meta == null) {
            return item;
         } else {
            int durability = this.getInt(path + "Durability");
            if (durability > 0 && meta instanceof Damageable) {
               Damageable damageable = (Damageable)meta;
               damageable.setDamage(durability);
            }

            name = this.getString(path + "Name");
            meta.setDisplayName(name != null ? NightMessage.asLegacy(name) : null);
            meta.setLore(NightMessage.asLegacy(this.getStringList(path + "Lore")));
            Iterator var9 = this.getSection(path + "Enchants").iterator();

            while(var9.hasNext()) {
               String sKey = (String)var9.next();
               Enchantment enchantment = BukkitThing.getEnchantment(sKey);
               if (enchantment != null) {
                  int level = this.getInt(path + "Enchants." + sKey);
                  if (level > 0) {
                     meta.addEnchant(enchantment, level, true);
                  }
               }
            }

            int model = this.getInt(path + "Custom_Model_Data");
            meta.setCustomModelData(model != 0 ? model : null);
            List<String> flags = this.getStringList(path + "Item_Flags");
            if (flags.contains("*")) {
               meta.addItemFlags(ItemFlag.values());
            } else {
               Stream var10000 = flags.stream().map((str) -> {
                  return (ItemFlag)StringUtil.getEnum(str, ItemFlag.class).orElse((Object)null);
               }).filter(Objects::nonNull);
               Objects.requireNonNull(meta);
               var10000.forEach((xva$0) -> {
                  meta.addItemFlags(new ItemFlag[]{xva$0});
               });
            }

            String colorRaw = this.getString(path + "Color");
            if (colorRaw != null && !colorRaw.isEmpty()) {
               Color color = StringUtil.getColor(colorRaw);
               if (meta instanceof LeatherArmorMeta) {
                  LeatherArmorMeta armorMeta = (LeatherArmorMeta)meta;
                  armorMeta.setColor(color);
               } else if (meta instanceof PotionMeta) {
                  PotionMeta potionMeta = (PotionMeta)meta;
                  potionMeta.setColor(color);
               }
            }

            meta.setUnbreakable(this.getBoolean(path + "Unbreakable"));
            item.setItemMeta(meta);
            return item;
         }
      } else {
         return new ItemStack(Material.AIR);
      }
   }

   /** @deprecated */
   @Deprecated
   public void setItem(@NotNull String path, @Nullable ItemStack item) {
      if (item == null) {
         this.set(path, (Object)null);
      } else {
         if (!path.endsWith(".")) {
            path = path + ".";
         }

         this.set(path.substring(0, path.length() - 1), (Object)null);
         Material material = item.getType();
         this.set(path + "Material", material.name());
         this.set(path + "Amount", item.getAmount() <= 1 ? null : item.getAmount());
         this.set(path + "SkinURL", ItemUtil.getHeadSkin(item));
         ItemMeta meta = item.getItemMeta();
         if (meta != null) {
            if (meta instanceof Damageable) {
               Damageable damageable = (Damageable)meta;
               this.set(path + "Durability", damageable.getDamage() <= 0 ? null : damageable.getDamage());
            }

            this.set(path + "Name", meta.getDisplayName().isEmpty() ? null : meta.getDisplayName());
            this.set(path + "Lore", meta.getLore());
            Iterator var9 = meta.getEnchants().entrySet().iterator();

            while(var9.hasNext()) {
               Entry<Enchantment, Integer> entry = (Entry)var9.next();
               this.set(path + "Enchants." + ((Enchantment)entry.getKey()).getKey().getKey(), entry.getValue());
            }

            this.set(path + "Custom_Model_Data", meta.hasCustomModelData() ? meta.getCustomModelData() : null);
            Color color = null;
            String colorRaw = null;
            if (meta instanceof PotionMeta) {
               PotionMeta potionMeta = (PotionMeta)meta;
               color = potionMeta.getColor();
            } else if (meta instanceof LeatherArmorMeta) {
               LeatherArmorMeta armorMeta = (LeatherArmorMeta)meta;
               color = armorMeta.getColor();
            }

            if (color != null) {
               int var10000 = color.getRed();
               colorRaw = var10000 + "," + color.getGreen() + "," + color.getBlue();
            }

            this.set(path + "Color", colorRaw);
            List<String> itemFlags = new ArrayList(meta.getItemFlags().stream().map(Enum::name).toList());
            this.set(path + "Item_Flags", itemFlags.isEmpty() ? null : itemFlags);
            this.set(path + "Unbreakable", meta.isUnbreakable() ? true : null);
         }
      }
   }

   @Nullable
   public ItemStack getItemEncoded(@NotNull String path) {
      String compressed = this.getString(path);
      return compressed == null ? null : ItemNbt.decompress(compressed);
   }

   public void setItemEncoded(@NotNull String path, @Nullable ItemStack item) {
      this.set(path, item == null ? null : ItemNbt.compress(item));
   }

   @NotNull
   public ItemStack[] getItemsEncoded(@NotNull String path) {
      return ItemNbt.decompress(this.getStringList(path));
   }

   public void setItemsEncoded(@NotNull String path, @NotNull List<ItemStack> item) {
      this.set(path, ItemNbt.compress(item));
   }
}
