package su.nightexpress.nightcore.util.wrapper;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.Particle.DustOptions;
import org.bukkit.Particle.DustTransition;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.config.FileConfig;
import su.nightexpress.nightcore.util.BukkitThing;
import su.nightexpress.nightcore.util.StringUtil;
import su.nightexpress.nightcore.util.Version;

public class UniParticle {
   private final Particle particle;
   private Object data;

   public UniParticle(@Nullable Particle particle, @Nullable Object data) {
      this.particle = particle;
      this.data = data;
   }

   @NotNull
   public static UniParticle of(@Nullable Particle particle) {
      return of(particle, (Object)null);
   }

   @NotNull
   public static UniParticle of(@Nullable Particle particle, @Nullable Object data) {
      return new UniParticle(particle, data);
   }

   @NotNull
   public static UniParticle itemCrack(@NotNull ItemStack item) {
      Particle var = Version.isBehind(Version.MC_1_21_3) ? Particle.valueOf("ITEM_CRACK") : BukkitThing.getParticle("item");
      return new UniParticle(var, new ItemStack(item));
   }

   @NotNull
   public static UniParticle itemCrack(@NotNull Material material) {
      Particle var = Version.isBehind(Version.MC_1_21_3) ? Particle.valueOf("ITEM_CRACK") : BukkitThing.getParticle("item");
      return new UniParticle(var, new ItemStack(material));
   }

   @NotNull
   public static UniParticle blockCrack(@NotNull Material material) {
      Particle var = Version.isBehind(Version.MC_1_21_3) ? Particle.valueOf("BLOCK_CRACK") : BukkitThing.getParticle("block");
      return new UniParticle(var, material.createBlockData());
   }

   @NotNull
   public static UniParticle blockDust(@NotNull Material material) {
      return blockCrack(material);
   }

   @NotNull
   public static UniParticle blockMarker(@NotNull Material material) {
      return new UniParticle(Particle.BLOCK_MARKER, material.createBlockData());
   }

   @NotNull
   public static UniParticle fallingDust(@NotNull Material material) {
      return new UniParticle(Particle.FALLING_DUST, material.createBlockData());
   }

   @NotNull
   public static UniParticle redstone(@NotNull Color color, float size) {
      Particle var = Version.isBehind(Version.MC_1_21_3) ? Particle.valueOf("REDSTONE") : BukkitThing.getParticle("dust");
      return new UniParticle(var, new DustOptions(color, size));
   }

   @NotNull
   public static UniParticle read(@NotNull FileConfig config, @NotNull String path) {
      String name = config.getString(path + ".Name", "");
      Particle particle = (Particle)StringUtil.getEnum(name, Particle.class).orElse((Object)null);
      if (particle == null) {
         return of((Particle)null);
      } else {
         Class<?> dataType = particle.getDataType();
         Object data = null;
         if (dataType == BlockData.class) {
            Material material = Material.getMaterial(config.getString(path + ".Material", ""));
            data = material != null ? material.createBlockData() : Material.STONE.createBlockData();
         } else {
            Color colorStart;
            if (dataType == DustOptions.class) {
               colorStart = StringUtil.getColor(config.getString(path + ".Color", ""));
               double size = config.getDouble(path + ".Size", 1.0D);
               data = new DustOptions(colorStart, (float)size);
            } else if (dataType == Color.class) {
               data = StringUtil.getColor(config.getString(path + ".Color", ""));
            } else if (dataType == DustTransition.class) {
               colorStart = StringUtil.getColor(config.getString(path + ".Color_From", ""));
               Color colorEnd = StringUtil.getColor(config.getString(path + ".Color_To", ""));
               double size = config.getDouble(path + ".Size", 1.0D);
               data = new DustTransition(colorStart, colorEnd, (float)size);
            } else if (dataType == ItemStack.class) {
               ItemStack item = config.getItem(path + ".Item");
               data = item.getType().isAir() ? new ItemStack(Material.STONE) : item;
            } else if (dataType == Float.class) {
               data = (float)config.getDouble(path + ".floatValue", 1.0D);
            } else if (dataType == Integer.class) {
               data = config.getInt(path + ".intValue", 1);
            } else if (dataType != Void.class) {
               return of(Particle.CLOUD);
            }
         }

         return of(particle, data);
      }
   }

   public void write(@NotNull FileConfig config, @NotNull String path) {
      config.set(path + ".Name", this.isEmpty() ? "null" : this.getParticle().name());
      Object data = this.getData();
      if (data instanceof BlockData) {
         BlockData blockData = (BlockData)data;
         config.set(path + ".Material", blockData.getMaterial().name());
      } else {
         Color color;
         String var10001;
         int var10002;
         if (data instanceof DustTransition) {
            DustTransition dustTransition = (DustTransition)data;
            color = dustTransition.getColor();
            Color colorEnd = dustTransition.getToColor();
            var10001 = path + ".Color_From";
            var10002 = color.getRed();
            config.set(var10001, var10002 + "," + color.getGreen() + "," + color.getBlue());
            var10001 = path + ".Color_To";
            var10002 = colorEnd.getRed();
            config.set(var10001, var10002 + "," + colorEnd.getGreen() + "," + colorEnd.getBlue());
            config.set(path + ".Size", dustTransition.getSize());
         } else if (data instanceof DustOptions) {
            DustOptions dustOptions = (DustOptions)data;
            color = dustOptions.getColor();
            var10001 = path + ".Color";
            var10002 = color.getRed();
            config.set(var10001, var10002 + "," + color.getGreen() + "," + color.getBlue());
            config.set(path + ".Size", dustOptions.getSize());
         } else if (data instanceof Color) {
            Color color = (Color)data;
            var10001 = path + ".Color";
            var10002 = color.getRed();
            config.set(var10001, var10002 + "," + color.getGreen() + "," + color.getBlue());
         } else if (data instanceof ItemStack) {
            ItemStack item = (ItemStack)data;
            config.setItem(path + ".Item", item);
         } else if (data instanceof Float) {
            Float f = (Float)data;
            config.set(path + ".floatValue", f);
         } else if (data instanceof Integer) {
            Integer i = (Integer)data;
            config.set(path + ".intValue", i);
         }
      }

   }

   public boolean isEmpty() {
      return this.particle == null;
   }

   public Particle getParticle() {
      return this.particle;
   }

   @Nullable
   public Object getData() {
      return this.data;
   }

   public void validateData() {
      if (this.particle != null) {
         Class<?> dataType = this.particle.getDataType();
         if (this.data == null || !dataType.isAssignableFrom(this.data.getClass())) {
            if (dataType == BlockData.class) {
               this.data = Material.STONE.createBlockData();
            } else if (dataType == DustOptions.class) {
               this.data = new DustOptions(Color.WHITE, 1.0F);
            } else if (dataType == Color.class) {
               this.data = Color.WHITE;
            } else if (dataType == DustTransition.class) {
               this.data = new DustTransition(Color.BLACK, Color.WHITE, 1.0F);
            } else if (dataType == ItemStack.class) {
               this.data = new ItemStack(Material.STONE);
            } else if (dataType == Float.class) {
               this.data = 1.0F;
            } else if (dataType == Integer.class) {
               this.data = 1;
            }

         }
      }
   }

   public void play(@NotNull Location location, double speed, int amount) {
      this.play(location, 0.0D, speed, amount);
   }

   public void play(@NotNull Location location, double offsetAll, double speed, int amount) {
      this.play(location, offsetAll, offsetAll, offsetAll, speed, amount);
   }

   public void play(@NotNull Location location, double xOffset, double yOffset, double zOffset, double speed, int amount) {
      this.play((Player)null, location, xOffset, yOffset, zOffset, speed, amount);
   }

   public void play(@NotNull Player player, @NotNull Location location, double speed, int amount) {
      this.play(player, location, 0.0D, speed, amount);
   }

   public void play(@NotNull Player player, @NotNull Location location, double offsetAll, double speed, int amount) {
      this.play(player, location, offsetAll, offsetAll, offsetAll, speed, amount);
   }

   public void play(@Nullable Player player, @NotNull Location location, double xOffset, double yOffset, double zOffset, double speed, int amount) {
      if (!this.isEmpty()) {
         if (this.particle != null && (this.particle.getDataType() == Void.class || this.data != null)) {
            if (player == null) {
               World world = location.getWorld();
               if (world == null) {
                  return;
               }

               world.spawnParticle(this.getParticle(), location, amount, xOffset, yOffset, zOffset, speed, this.getData());
            } else {
               player.spawnParticle(this.getParticle(), location, amount, xOffset, yOffset, zOffset, speed, this.getData());
            }

         }
      }
   }
}
