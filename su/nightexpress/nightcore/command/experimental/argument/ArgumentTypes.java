package su.nightexpress.nightcore.command.experimental.argument;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.command.experimental.builder.ArgumentBuilder;
import su.nightexpress.nightcore.core.CoreLang;
import su.nightexpress.nightcore.util.BukkitThing;
import su.nightexpress.nightcore.util.NumberUtil;
import su.nightexpress.nightcore.util.Players;

public class ArgumentTypes {
   public static final ArgumentParser<String> STRING = (string, context) -> {
      return string;
   };
   public static final ArgumentParser<Boolean> BOOLEAN = (string, context) -> {
      return Boolean.parseBoolean(string);
   };
   public static final ArgumentParser<Integer> INTEGER = (string, context) -> {
      return (Integer)NumberUtil.parseInteger(string).orElse((Object)null);
   };
   public static final ArgumentParser<Integer> INTEGER_ABS = (string, context) -> {
      return (Integer)NumberUtil.parseInteger(string).map(Math::abs).orElse((Object)null);
   };
   public static final ArgumentParser<Integer> INTEGER_COMPACT = (string, context) -> {
      return (Integer)NumberUtil.parseIntCompact(string).orElse((Object)null);
   };
   public static final ArgumentParser<Integer> INTEGER_COMPACT_ABS = (string, context) -> {
      return (Integer)NumberUtil.parseIntCompact(string).map(Math::abs).orElse((Object)null);
   };
   public static final ArgumentParser<Double> DOUBLE = (string, context) -> {
      return (Double)NumberUtil.parseDouble(string).orElse((Object)null);
   };
   public static final ArgumentParser<Double> DOUBLE_ABS = (string, context) -> {
      return (Double)NumberUtil.parseDouble(string).map(Math::abs).orElse((Object)null);
   };
   public static final ArgumentParser<Double> DOUBLE_COMPACT = (string, context) -> {
      return (Double)NumberUtil.parseCompact(string).orElse((Object)null);
   };
   public static final ArgumentParser<Double> DOUBLE_COMPACT_ABS = (string, context) -> {
      return (Double)NumberUtil.parseCompact(string).map(Math::abs).orElse((Object)null);
   };
   public static final ArgumentParser<Player> PLAYER = (string, context) -> {
      return Players.getPlayer(string);
   };
   public static final ArgumentParser<World> WORLD = (string, context) -> {
      return Bukkit.getWorld(string);
   };
   public static final ArgumentParser<Material> MATERIAL = (string, context) -> {
      return BukkitThing.getMaterial(string);
   };
   public static final ArgumentParser<Material> ITEM_MATERIAL = (string, context) -> {
      Material material = BukkitThing.getMaterial(string);
      return material != null && material.isItem() ? material : null;
   };
   public static final ArgumentParser<Material> BLOCK_MATERIAL = (string, context) -> {
      Material material = BukkitThing.getMaterial(string);
      return material != null && material.isBlock() ? material : null;
   };
   public static final ArgumentParser<Enchantment> ENCHANTMENT = (string, context) -> {
      return BukkitThing.getEnchantment(string);
   };

   @NotNull
   public static ArgumentBuilder<String> string(@NotNull String name) {
      return CommandArgument.builder(name, STRING).localized(CoreLang.COMMAND_ARGUMENT_NAME_GENERIC);
   }

   @NotNull
   public static ArgumentBuilder<Boolean> bool(@NotNull String name) {
      return CommandArgument.builder(name, BOOLEAN).localized(CoreLang.COMMAND_ARGUMENT_NAME_GENERIC);
   }

   @NotNull
   public static ArgumentBuilder<Integer> integer(@NotNull String name) {
      return numeric(name, INTEGER);
   }

   @NotNull
   public static ArgumentBuilder<Integer> integerAbs(@NotNull String name) {
      return numeric(name, INTEGER_ABS);
   }

   @NotNull
   public static ArgumentBuilder<Integer> integerCompact(@NotNull String name) {
      return numeric(name, INTEGER_COMPACT);
   }

   @NotNull
   public static ArgumentBuilder<Integer> integerCompactAbs(@NotNull String name) {
      return numeric(name, INTEGER_COMPACT_ABS);
   }

   @NotNull
   public static ArgumentBuilder<Double> decimal(@NotNull String name) {
      return numeric(name, DOUBLE);
   }

   @NotNull
   public static ArgumentBuilder<Double> decimalAbs(@NotNull String name) {
      return numeric(name, DOUBLE_ABS);
   }

   @NotNull
   public static ArgumentBuilder<Double> decimalCompact(@NotNull String name) {
      return numeric(name, DOUBLE_COMPACT);
   }

   @NotNull
   public static ArgumentBuilder<Double> decimalCompactAbs(@NotNull String name) {
      return numeric(name, DOUBLE_COMPACT_ABS);
   }

   @NotNull
   private static <T extends Number> ArgumentBuilder<T> numeric(@NotNull String name, @NotNull ArgumentParser<T> parser) {
      return CommandArgument.builder(name, parser).localized(CoreLang.COMMAND_ARGUMENT_NAME_GENERIC).customFailure(CoreLang.ERROR_COMMAND_INVALID_NUMBER_ARGUMENT);
   }

   @NotNull
   public static ArgumentBuilder<Player> player(@NotNull String name) {
      return CommandArgument.builder(name, PLAYER).localized(CoreLang.COMMAND_ARGUMENT_NAME_PLAYER).customFailure(CoreLang.ERROR_COMMAND_INVALID_PLAYER_ARGUMENT).withSamples((tabContext) -> {
         return Players.playerNames(tabContext.getPlayer());
      });
   }

   @NotNull
   public static ArgumentBuilder<String> playerName(@NotNull String name) {
      return CommandArgument.builder(name, STRING).localized(CoreLang.COMMAND_ARGUMENT_NAME_PLAYER).withSamples((tabContext) -> {
         return Players.playerNames(tabContext.getPlayer());
      });
   }

   @NotNull
   public static ArgumentBuilder<World> world(@NotNull String name) {
      return CommandArgument.builder(name, WORLD).localized(CoreLang.COMMAND_ARGUMENT_NAME_WORLD).customFailure(CoreLang.ERROR_COMMAND_INVALID_WORLD_ARGUMENT).withSamples((tabContext) -> {
         return BukkitThing.worldNames();
      });
   }

   @NotNull
   public static ArgumentBuilder<Material> material(@NotNull String name) {
      return CommandArgument.builder(name, MATERIAL).localized(CoreLang.COMMAND_ARGUMENT_NAME_MATERIAL).customFailure(CoreLang.ERROR_COMMAND_INVALID_MATERIAL_ARGUMENT);
   }

   @NotNull
   public static ArgumentBuilder<Material> itemMaterial(@NotNull String name) {
      return CommandArgument.builder(name, ITEM_MATERIAL).localized(CoreLang.COMMAND_ARGUMENT_NAME_ITEM_MATERIAL).customFailure(CoreLang.ERROR_COMMAND_INVALID_MATERIAL_ARGUMENT);
   }

   @NotNull
   public static ArgumentBuilder<Material> blockMaterial(@NotNull String name) {
      return CommandArgument.builder(name, BLOCK_MATERIAL).localized(CoreLang.COMMAND_ARGUMENT_NAME_BLOCK_MATERIAL).customFailure(CoreLang.ERROR_COMMAND_INVALID_MATERIAL_ARGUMENT);
   }

   @NotNull
   public static ArgumentBuilder<Enchantment> enchantment(@NotNull String name) {
      return CommandArgument.builder(name, ENCHANTMENT).localized(CoreLang.COMMAND_ARGUMENT_NAME_ENCHANTMENT).customFailure(CoreLang.ERROR_COMMAND_INVALID_ENCHANTMENT_ARGUMENT);
   }
}
