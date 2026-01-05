package su.nightexpress.nightcore.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.profile.PlayerTextures;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.language.LangAssets;

public class ItemUtil {
   public static final String TEXTURES_HOST = "http://textures.minecraft.net/texture/";

   @NotNull
   public static String getItemName(@NotNull ItemStack item) {
      ItemMeta meta = item.getItemMeta();
      if (meta != null) {
         if (Version.isAtLeast(Version.MC_1_21) && meta.hasItemName()) {
            return meta.getItemName();
         }

         if (meta.hasDisplayName()) {
            return meta.getDisplayName();
         }
      }

      return LangAssets.get(item.getType());
   }

   @NotNull
   public static String getSerializedName(@NotNull ItemStack item) {
      if (Version.isSpigot()) {
         return getItemName(item);
      } else if (!item.hasItemMeta()) {
         return LangAssets.get(item.getType());
      } else {
         ItemMeta meta = item.getItemMeta();
         if (meta != null) {
            if (Version.isAtLeast(Version.MC_1_21) && meta.hasItemName()) {
               return (String)MiniMessage.miniMessage().serialize(meta.itemName());
            }

            Component displayName;
            if (Version.isAtLeast(Version.MC_1_21_4) && meta.hasCustomName()) {
               displayName = meta.customName();
               if (displayName != null) {
                  return (String)MiniMessage.miniMessage().serialize(displayName);
               }
            } else if (meta.hasDisplayName()) {
               displayName = meta.displayName();
               if (displayName != null) {
                  return (String)MiniMessage.miniMessage().serialize(displayName);
               }
            }
         }

         return LangAssets.get(item.getType());
      }
   }

   @NotNull
   public static List<String> getSerializedLore(@NotNull ItemStack item) {
      if (Version.isSpigot()) {
         return getLore(item);
      } else if (!item.hasItemMeta()) {
         return new ArrayList();
      } else {
         ItemMeta meta = item.getItemMeta();
         List<Component> lore = meta == null ? null : meta.lore();
         if (lore == null) {
            return new ArrayList();
         } else {
            Stream var10000 = lore.stream();
            MiniMessage var10001 = MiniMessage.miniMessage();
            Objects.requireNonNull(var10001);
            return var10000.map(var10001::serialize).toList();
         }
      }
   }

   public static void editMeta(@NotNull ItemStack item, @NotNull Consumer<ItemMeta> function) {
      editMeta(item, ItemMeta.class, function);
   }

   public static <T extends ItemMeta> void editMeta(@NotNull ItemStack item, @NotNull Class<T> clazz, @NotNull Consumer<T> function) {
      ItemMeta meta = item.getItemMeta();
      if (meta != null) {
         if (clazz.isAssignableFrom(meta.getClass())) {
            T specific = (ItemMeta)clazz.cast(meta);
            function.accept(specific);
            item.setItemMeta(specific);
         }
      }
   }

   public static void hideAttributes(@NotNull ItemStack itemStack) {
      editMeta(itemStack, (meta) -> {
         hideAttributes(meta, itemStack.getType());
      });
   }

   public static void hideAttributes(@NotNull ItemMeta meta, @NotNull Material material) {
      if (Version.isAtLeast(Version.MC_1_20_6) && material.isItem()) {
         EquipmentSlot slot = material.getEquipmentSlot();
         material.getDefaultAttributeModifiers(slot).forEach((attribute, modifier) -> {
            Collection<AttributeModifier> modifiers = meta.getAttributeModifiers() == null ? null : meta.getAttributeModifiers(attribute);
            if (modifiers == null || modifiers.isEmpty()) {
               meta.addAttributeModifier(attribute, modifier);
            }

         });
      }

      meta.addItemFlags(ItemFlag.values());
   }

   @NotNull
   public static List<String> getLore(@NotNull ItemStack item) {
      ItemMeta meta = item.getItemMeta();
      return (List)(meta != null && meta.getLore() != null ? meta.getLore() : new ArrayList());
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static ItemStack createCustomHead(@NotNull String texture) {
      ItemStack item = new ItemStack(Material.PLAYER_HEAD);
      setSkullTexture(item, texture);
      return item;
   }

   @NotNull
   public static ItemStack getSkinHead(@NotNull String texture) {
      ItemStack item = new ItemStack(Material.PLAYER_HEAD);
      setHeadSkin(item, texture);
      return item;
   }

   @Nullable
   public static PlayerProfile createSkinProfile(@NotNull String urlData) {
      if (urlData.isBlank()) {
         return null;
      } else {
         String name = urlData.substring(0, 16);
         if (!urlData.startsWith("http://textures.minecraft.net/texture/")) {
            urlData = "http://textures.minecraft.net/texture/" + urlData;
         }

         try {
            UUID uuid = UUID.nameUUIDFromBytes(urlData.getBytes());
            PlayerProfile profile = Bukkit.createPlayerProfile(uuid, name);
            URL url = URI.create(urlData).toURL();
            PlayerTextures textures = profile.getTextures();
            textures.setSkin(url);
            profile.setTextures(textures);
            return profile;
         } catch (Exception var6) {
            var6.printStackTrace();
            return null;
         }
      }
   }

   public static void setHeadSkin(@NotNull ItemStack item, @NotNull String urlData) {
      editMeta(item, SkullMeta.class, (meta) -> {
         meta.setOwnerProfile(createSkinProfile(urlData));
      });
   }

   @Nullable
   public static String getHeadSkin(@NotNull ItemStack item) {
      if (item.getType() != Material.PLAYER_HEAD) {
         return null;
      } else {
         ItemMeta var2 = item.getItemMeta();
         if (var2 instanceof SkullMeta) {
            SkullMeta meta = (SkullMeta)var2;
            PlayerProfile profile = meta.getOwnerProfile();
            if (profile == null) {
               return null;
            } else {
               URL skin = profile.getTextures().getSkin();
               if (skin == null) {
                  return null;
               } else {
                  String raw = skin.toString();
                  return raw.substring("http://textures.minecraft.net/texture/".length());
               }
            }
         } else {
            return null;
         }
      }
   }

   /** @deprecated */
   @Deprecated
   public static void setSkullTexture(@NotNull ItemStack item, @NotNull String value) {
      if (item.getType() == Material.PLAYER_HEAD) {
         try {
            byte[] decoded = Base64.getDecoder().decode(value);
            String decodedStr = new String(decoded, StandardCharsets.UTF_8);
            JsonElement element = JsonParser.parseString(decodedStr);
            String url = element.getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
            url = url.substring("http://textures.minecraft.net/texture/".length());
            setHeadSkin(item, url);
         } catch (Exception var6) {
            var6.printStackTrace();
         }

      }
   }

   public static boolean isTool(@NotNull ItemStack item) {
      return isAxe(item) || isHoe(item) || isPickaxe(item) || isShovel(item);
   }

   public static boolean isArmor(@NotNull ItemStack item) {
      return isHelmet(item) || isChestplate(item) || isLeggings(item) || isBoots(item);
   }

   public static boolean isBow(@NotNull ItemStack item) {
      return item.getType() == Material.BOW || item.getType() == Material.CROSSBOW;
   }

   public static boolean isSword(@NotNull ItemStack item) {
      return Tag.ITEMS_SWORDS.isTagged(item.getType());
   }

   public static boolean isAxe(@NotNull ItemStack item) {
      return Tag.ITEMS_AXES.isTagged(item.getType());
   }

   public static boolean isTrident(@NotNull ItemStack item) {
      return item.getType() == Material.TRIDENT;
   }

   public static boolean isPickaxe(@NotNull ItemStack item) {
      return Tag.ITEMS_PICKAXES.isTagged(item.getType());
   }

   public static boolean isShovel(@NotNull ItemStack item) {
      return Tag.ITEMS_SHOVELS.isTagged(item.getType());
   }

   public static boolean isHoe(@NotNull ItemStack item) {
      return Tag.ITEMS_HOES.isTagged(item.getType());
   }

   public static boolean isElytra(@NotNull ItemStack item) {
      return item.getType() == Material.ELYTRA;
   }

   public static boolean isFishingRod(@NotNull ItemStack item) {
      return item.getType() == Material.FISHING_ROD;
   }

   public static boolean isHelmet(@NotNull ItemStack item) {
      return getEquipmentSlot(item) == EquipmentSlot.HEAD;
   }

   public static boolean isChestplate(@NotNull ItemStack item) {
      return getEquipmentSlot(item) == EquipmentSlot.CHEST;
   }

   public static boolean isLeggings(@NotNull ItemStack item) {
      return getEquipmentSlot(item) == EquipmentSlot.LEGS;
   }

   public static boolean isBoots(@NotNull ItemStack item) {
      return getEquipmentSlot(item) == EquipmentSlot.FEET;
   }

   @NotNull
   public static EquipmentSlot getEquipmentSlot(@NotNull ItemStack item) {
      Material material = item.getType();
      return material.isItem() ? material.getEquipmentSlot() : EquipmentSlot.HAND;
   }

   /** @deprecated */
   @Deprecated
   @Nullable
   public static String compress(@NotNull ItemStack item) {
      return ItemNbt.compress(item);
   }

   /** @deprecated */
   @Deprecated
   @Nullable
   public static ItemStack decompress(@NotNull String compressed) {
      return ItemNbt.decompress(compressed);
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static List<String> compress(@NotNull ItemStack[] items) {
      return ItemNbt.compress(Arrays.asList(items));
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static List<String> compress(@NotNull List<ItemStack> items) {
      return new ArrayList(items.stream().map(ItemNbt::compress).filter(Objects::nonNull).toList());
   }

   /** @deprecated */
   @Deprecated
   public static ItemStack[] decompress(@NotNull List<String> list) {
      List<ItemStack> items = list.stream().map(ItemNbt::decompress).filter(Objects::nonNull).toList();
      return (ItemStack[])items.toArray(new ItemStack[list.size()]);
   }
}
