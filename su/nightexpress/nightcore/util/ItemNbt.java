package su.nightexpress.nightcore.util;

import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightCore;
import su.nightexpress.nightcore.core.CoreConfig;

public class ItemNbt {
   private static final Class<?> ITEM_STACK_CLASS = Reflex.getNMSClass("net.minecraft.world.item", "ItemStack");
   private static final Class<?> COMPOUND_TAG_CLASS = Reflex.getNMSClass("net.minecraft.nbt", "CompoundTag", "NBTTagCompound");
   private static final Class<?> NBT_IO_CLASS = Reflex.getNMSClass("net.minecraft.nbt", "NbtIo", "NBTCompressedStreamTools");
   private static final Class<?> CRAFT_ITEM_STACK_CLASS;
   private static final Method CRAFT_ITEM_STACK_AS_NMS_COPY;
   private static final Method CRAFT_ITEM_STACK_AS_BUKKIT_COPY;
   private static final Method NBT_IO_WRITE;
   private static final Method NBT_IO_READ;
   private static final Class<?> TAG_PARSER_CLASS;
   private static final Method PARSE_TAG;
   private static final Class<?> DATA_FIXERS_CLASS;
   private static final Method GET_DATA_FIXER;
   private static final Class<?> NBT_OPS_CLASS;
   private static final Class<?> REFERENCES_CLASS;
   private static final int DATA_FIXER_SOURCE_VERSION = 3700;
   private static final int DATA_FXIER_TARGET_VERSION = 3953;
   private static DataFixer DATA_FIXER;
   private static Object NBT_OPS_INSTANCE;
   private static Object REFERENCE_ITEM_STACK;
   private static Method MINECRAFT_SERVER_REGISTRY_ACCESS;
   private static Method ITEM_STACK_PARSE_OPTIONAL;
   private static Method ITEM_STACK_SAVE_OPTIONAL;
   private static Constructor<?> NBT_TAG_COMPOUND_NEW;
   private static Method NMS_ITEM_OF;
   private static Method NMS_SAVE;
   private static boolean useRegistry;
   private static Object registryAccess;

   public static boolean load(@NotNull NightCore core) {
      if (Version.isBehind(Version.MC_1_20_6)) {
         return true;
      } else {
         useRegistry = true;
         Class<?> craftServerClass = Reflex.getNMSClass(Version.CRAFTBUKKIT_PACKAGE, "CraftServer");
         if (craftServerClass == null) {
            core.error("Could not find 'CraftServer' class in craftbukkit package: '" + Version.CRAFTBUKKIT_PACKAGE + "'.");
            return false;
         } else {
            Method getServer = Reflex.getMethod(craftServerClass, "getServer");
            if (getServer != null && MINECRAFT_SERVER_REGISTRY_ACCESS != null) {
               try {
                  Object craftServer = craftServerClass.cast(Bukkit.getServer());
                  Object minecraftServer = getServer.invoke(craftServer);
                  registryAccess = MINECRAFT_SERVER_REGISTRY_ACCESS.invoke(minecraftServer);
                  return true;
               } catch (ReflectiveOperationException var5) {
                  var5.printStackTrace();
                  return false;
               }
            } else {
               core.error("Could not find proper class(es) for ItemStack compression util.");
               return false;
            }
         }
      }
   }

   public static boolean test() {
      ItemStack testItem = new ItemStack(Material.DIAMOND_SWORD);
      ItemUtil.editMeta(testItem, (meta) -> {
         meta.setDisplayName("Test Item");
         meta.setLore(Lists.newList("Test Lore 1", "Test Lore 2", "Test Lore 3"));
         meta.addEnchant(Enchantment.FIRE_ASPECT, 10, true);
      });
      String nbt = compress(testItem);
      if (nbt == null) {
         return false;
      } else {
         ItemStack decompressed = decompress(nbt);
         return decompressed != null && decompressed.isSimilar(testItem);
      }
   }

   @Nullable
   public static String compress(@NotNull ItemStack item) {
      if (CRAFT_ITEM_STACK_AS_NMS_COPY != null && NBT_IO_WRITE != null) {
         ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
         DataOutputStream dataOutput = new DataOutputStream(outputStream);

         try {
            Object itemStack = CRAFT_ITEM_STACK_AS_NMS_COPY.invoke((Object)null, item);
            Object compoundTag;
            if (useRegistry) {
               if (ITEM_STACK_SAVE_OPTIONAL == null) {
                  return null;
               }

               compoundTag = ITEM_STACK_SAVE_OPTIONAL.invoke(itemStack, registryAccess);
            } else {
               if (NBT_TAG_COMPOUND_NEW == null || NMS_SAVE == null) {
                  return null;
               }

               compoundTag = NBT_TAG_COMPOUND_NEW.newInstance();
               NMS_SAVE.invoke(itemStack, compoundTag);
            }

            NBT_IO_WRITE.invoke((Object)null, compoundTag, dataOutput);
            return (new BigInteger(1, outputStream.toByteArray())).toString(32);
         } catch (ReflectiveOperationException var5) {
            var5.printStackTrace();
            return null;
         }
      } else {
         return null;
      }
   }

   @Nullable
   public static ItemStack decompress(@NotNull String compressed) {
      if (NBT_IO_READ != null && CRAFT_ITEM_STACK_AS_BUKKIT_COPY != null) {
         ByteArrayInputStream inputStream = new ByteArrayInputStream((new BigInteger(compressed, 32)).toByteArray());

         try {
            Object compoundTag = NBT_IO_READ.invoke((Object)null, new DataInputStream(inputStream));
            if (Version.isAtLeast(Version.MC_1_20_6) && (Boolean)CoreConfig.DATA_FIXER_ENABLED.get()) {
               Dynamic<?> dynamic = new Dynamic((DynamicOps)NBT_OPS_INSTANCE, compoundTag);
               compoundTag = DATA_FIXER.update((TypeReference)REFERENCE_ITEM_STACK, dynamic, 3700, 3953).getValue();
            }

            Object itemStack;
            if (useRegistry) {
               if (ITEM_STACK_PARSE_OPTIONAL == null) {
                  return null;
               }

               itemStack = ITEM_STACK_PARSE_OPTIONAL.invoke((Object)null, registryAccess, compoundTag);
            } else {
               if (NMS_ITEM_OF == null) {
                  return null;
               }

               itemStack = NMS_ITEM_OF.invoke((Object)null, compoundTag);
            }

            return (ItemStack)CRAFT_ITEM_STACK_AS_BUKKIT_COPY.invoke((Object)null, itemStack);
         } catch (ReflectiveOperationException var5) {
            var5.printStackTrace();
            return null;
         }
      } else {
         throw new UnsupportedOperationException("Unsupported server version!");
      }
   }

   @Nullable
   public static String getTagString(@NotNull ItemStack item) {
      if (CRAFT_ITEM_STACK_AS_NMS_COPY == null) {
         throw new UnsupportedOperationException("Unsupported server version!");
      } else {
         try {
            Object itemStack = CRAFT_ITEM_STACK_AS_NMS_COPY.invoke((Object)null, item);
            Object compoundTag;
            if (useRegistry) {
               if (ITEM_STACK_SAVE_OPTIONAL == null) {
                  return null;
               }

               compoundTag = ITEM_STACK_SAVE_OPTIONAL.invoke(itemStack, registryAccess);
            } else {
               if (NBT_TAG_COMPOUND_NEW == null || NMS_SAVE == null) {
                  return null;
               }

               compoundTag = NBT_TAG_COMPOUND_NEW.newInstance();
               NMS_SAVE.invoke(itemStack, compoundTag);
            }

            return compoundTag.toString();
         } catch (ReflectiveOperationException var3) {
            var3.printStackTrace();
            return null;
         }
      }
   }

   @Nullable
   public static ItemStack fromTagString(@NotNull String tagString) {
      if (TAG_PARSER_CLASS != null && PARSE_TAG != null && CRAFT_ITEM_STACK_AS_BUKKIT_COPY != null) {
         try {
            Object compoundTag = Reflex.invokeMethod(PARSE_TAG, (Object)null, tagString);
            Object itemStack;
            if (useRegistry) {
               if (ITEM_STACK_PARSE_OPTIONAL == null) {
                  return null;
               }

               itemStack = ITEM_STACK_PARSE_OPTIONAL.invoke((Object)null, registryAccess, compoundTag);
            } else {
               if (NMS_ITEM_OF == null) {
                  return null;
               }

               itemStack = NMS_ITEM_OF.invoke((Object)null, compoundTag);
            }

            return (ItemStack)CRAFT_ITEM_STACK_AS_BUKKIT_COPY.invoke((Object)null, itemStack);
         } catch (ReflectiveOperationException var3) {
            var3.printStackTrace();
            return null;
         }
      } else {
         throw new UnsupportedOperationException("Unsupported server version!");
      }
   }

   @NotNull
   public static List<String> compress(@NotNull ItemStack[] items) {
      return compress(Arrays.asList(items));
   }

   @NotNull
   public static List<String> compress(@NotNull List<ItemStack> items) {
      return new ArrayList(items.stream().map(ItemNbt::compress).filter(Objects::nonNull).toList());
   }

   public static ItemStack[] decompress(@NotNull List<String> list) {
      List<ItemStack> items = list.stream().map(ItemNbt::decompress).filter(Objects::nonNull).toList();
      return (ItemStack[])items.toArray(new ItemStack[list.size()]);
   }

   static {
      CRAFT_ITEM_STACK_CLASS = Reflex.getNMSClass(Version.CRAFTBUKKIT_PACKAGE + ".inventory", "CraftItemStack");
      CRAFT_ITEM_STACK_AS_NMS_COPY = Reflex.getMethod(CRAFT_ITEM_STACK_CLASS, "asNMSCopy", ItemStack.class);
      CRAFT_ITEM_STACK_AS_BUKKIT_COPY = Reflex.getMethod(CRAFT_ITEM_STACK_CLASS, "asBukkitCopy", ITEM_STACK_CLASS);
      NBT_IO_WRITE = Reflex.getMethod(NBT_IO_CLASS, "a", COMPOUND_TAG_CLASS, DataOutput.class);
      NBT_IO_READ = Reflex.getMethod(NBT_IO_CLASS, "a", DataInput.class);
      TAG_PARSER_CLASS = Reflex.getNMSClass("net.minecraft.nbt", "TagParser", "MojangsonParser");
      PARSE_TAG = TAG_PARSER_CLASS == null ? null : Reflex.getMethod(TAG_PARSER_CLASS, "a", String.class);
      DATA_FIXERS_CLASS = Reflex.getNMSClass("net.minecraft.util.datafix", "DataFixers", "DataConverterRegistry");
      GET_DATA_FIXER = Reflex.getMethod(DATA_FIXERS_CLASS, "a");
      NBT_OPS_CLASS = Reflex.getNMSClass("net.minecraft.nbt", "NbtOps", "DynamicOpsNBT");
      REFERENCES_CLASS = Reflex.getNMSClass("net.minecraft.util.datafix.fixes", "References", "DataConverterTypes");
      if (GET_DATA_FIXER != null) {
         DATA_FIXER = (DataFixer)Reflex.invokeMethod(GET_DATA_FIXER, DATA_FIXERS_CLASS);
      }

      if (NBT_OPS_CLASS != null) {
         NBT_OPS_INSTANCE = Reflex.getFieldValue(NBT_OPS_CLASS, "a");
      }

      if (REFERENCES_CLASS != null) {
         REFERENCE_ITEM_STACK = Reflex.getFieldValue(REFERENCES_CLASS, "t");
      }

      if (Version.isAtLeast(Version.MC_1_20_6)) {
         Class<?> minecraftServerClass = Reflex.getNMSClass("net.minecraft.server", "MinecraftServer");
         Class<?> holderLookupProviderClass = Reflex.getNMSClass("net.minecraft.core", "HolderLookup$a");
         String registryAccessName = "bc";
         if (Version.isAtLeast(Version.MC_1_21_3)) {
            registryAccessName = "ba";
         }

         MINECRAFT_SERVER_REGISTRY_ACCESS = Reflex.getMethod(minecraftServerClass, registryAccessName);
         ITEM_STACK_PARSE_OPTIONAL = Reflex.getMethod(ITEM_STACK_CLASS, "a", holderLookupProviderClass, COMPOUND_TAG_CLASS);
         ITEM_STACK_SAVE_OPTIONAL = Reflex.getMethod(ITEM_STACK_CLASS, "b", holderLookupProviderClass);
      } else {
         NBT_TAG_COMPOUND_NEW = Reflex.getConstructor(COMPOUND_TAG_CLASS);
         NMS_ITEM_OF = Reflex.getMethod(ITEM_STACK_CLASS, "a", COMPOUND_TAG_CLASS);
         NMS_SAVE = Reflex.getMethod(ITEM_STACK_CLASS, "b", COMPOUND_TAG_CLASS);
      }

   }
}
