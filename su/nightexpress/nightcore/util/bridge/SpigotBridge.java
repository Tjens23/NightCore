package su.nightexpress.nightcore.util.bridge;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.NightCore;
import su.nightexpress.nightcore.util.Reflex;
import su.nightexpress.nightcore.util.Version;
import su.nightexpress.nightcore.util.text.NightMessage;

public class SpigotBridge implements Software {
   private static final String FIELD_COMMAND_MAP = "commandMap";
   private static final String FIELD_KNOWN_COMMANDS = "knownCommands";
   private static SimpleCommandMap commandMap;
   private static AtomicInteger entityCounter;

   public boolean initialize(@NotNull NightCore core) {
      loadCommandMap();
      loadEntityCounter(core);
      return true;
   }

   private static void loadCommandMap() {
      commandMap = (SimpleCommandMap)Reflex.getFieldValue(Bukkit.getServer(), "commandMap");
   }

   private static void loadEntityCounter(NightCore core) {
      Class<?> entityClass = Reflex.getClass("net.minecraft.world.entity", "Entity");
      if (entityClass == null) {
         core.error("Could not find NMS Entity class!");
      } else {
         String fieldName = "c";
         if (Version.isAtLeast(Version.V1_19_R3) && Version.isBehind(Version.MC_1_20_6)) {
            fieldName = "d";
         }

         Object object = Reflex.getFieldValue(entityClass, fieldName);
         if (object instanceof AtomicInteger) {
            AtomicInteger atomicInteger = (AtomicInteger)object;
            entityCounter = atomicInteger;
         } else {
            if (object == null) {
               core.error("Could not find entity counter field!");
            } else {
               core.error("Field '" + fieldName + "' in " + entityClass.getName() + " class is " + object.getClass().getName() + " (expected AtomicInteger)");
            }

         }
      }
   }

   @NotNull
   public String getName() {
      return "spigot-bridge";
   }

   public boolean isSpigot() {
      return true;
   }

   public boolean isPaper() {
      return false;
   }

   @NotNull
   public InventoryView createView(@NotNull InventoryViewBuilder<?> builder, @NotNull String title, @NotNull Player player) {
      Reflex.setFieldValue(builder, "title", NightMessage.asLegacy(title));
      return builder.build(player);
   }

   @NotNull
   public SimpleCommandMap getCommandMap() {
      return commandMap;
   }

   @NotNull
   public Map<String, Command> getKnownCommands(@NotNull SimpleCommandMap commandMap) {
      Map<String, Command> knownCommands = (Map)Reflex.getFieldValue(commandMap, "knownCommands");
      return knownCommands == null ? Collections.emptyMap() : knownCommands;
   }

   public int nextEntityId() {
      return entityCounter.incrementAndGet();
   }
}
