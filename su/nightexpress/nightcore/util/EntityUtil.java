package su.nightexpress.nightcore.util;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EntityUtil {
   public static final EquipmentSlot[] EQUIPMENT_SLOTS;

   public static int nextEntityId() {
      return Version.software().nextEntityId();
   }

   public static double getAttribute(@NotNull LivingEntity entity, @NotNull Attribute attribute) {
      AttributeInstance instance = entity.getAttribute(attribute);
      return instance == null ? 0.0D : instance.getValue();
   }

   public static double getAttributeBase(@NotNull LivingEntity entity, @NotNull Attribute attribute) {
      AttributeInstance instance = entity.getAttribute(attribute);
      return instance == null ? 0.0D : instance.getBaseValue();
   }

   @NotNull
   public static Map<EquipmentSlot, ItemStack> getEquippedItems(@NotNull LivingEntity entity) {
      return getEquippedItems(entity, EQUIPMENT_SLOTS);
   }

   @NotNull
   public static Map<EquipmentSlot, ItemStack> getEquippedItems(@NotNull LivingEntity entity, @NotNull EquipmentSlot... slots) {
      EntityEquipment equipment = entity.getEquipment();
      if (equipment == null) {
         return Collections.emptyMap();
      } else {
         Map<EquipmentSlot, ItemStack> map = new HashMap();
         EquipmentSlot[] var4 = slots;
         int var5 = slots.length;

         for(int var6 = 0; var6 < var5; ++var6) {
            EquipmentSlot slot = var4[var6];
            if (!slot.name().equalsIgnoreCase("BODY")) {
               map.put(slot, equipment.getItem(slot));
            }
         }

         return map;
      }
   }

   @NotNull
   public static Map<EquipmentSlot, ItemStack> getEquippedHands(@NotNull LivingEntity entity) {
      return getEquippedItems(entity, EquipmentSlot.HAND, EquipmentSlot.OFF_HAND);
   }

   @NotNull
   public static Map<EquipmentSlot, ItemStack> getEquippedArmor(@NotNull LivingEntity entity) {
      return getEquippedItems(entity, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD);
   }

   @Nullable
   public static BlockFace getDirection(@NotNull Entity entity) {
      float yaw = (float)Math.round(entity.getLocation().getYaw() / 90.0F);
      if (yaw != -4.0F && yaw != 0.0F && yaw != 4.0F) {
         if (yaw != -1.0F && yaw != 3.0F) {
            if (yaw != -2.0F && yaw != 2.0F) {
               return yaw != -3.0F && yaw != 1.0F ? null : BlockFace.WEST;
            } else {
               return BlockFace.NORTH;
            }
         } else {
            return BlockFace.EAST;
         }
      } else {
         return BlockFace.SOUTH;
      }
   }

   static {
      EQUIPMENT_SLOTS = new EquipmentSlot[]{EquipmentSlot.HAND, EquipmentSlot.OFF_HAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   }
}
