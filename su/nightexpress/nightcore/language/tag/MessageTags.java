package su.nightexpress.nightcore.language.tag;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.language.tag.impl.NoPrefixTag;
import su.nightexpress.nightcore.language.tag.impl.OutputTag;
import su.nightexpress.nightcore.language.tag.impl.PlaceholderTag;
import su.nightexpress.nightcore.language.tag.impl.SoundTag;

public class MessageTags {
   private static final Map<String, MessageTag> REGISTRY = new HashMap();
   public static final NoPrefixTag NO_PREFIX = new NoPrefixTag();
   public static final OutputTag OUTPUT = new OutputTag();
   public static final SoundTag SOUND = new SoundTag();
   public static final PlaceholderTag PLACEHOLDER = new PlaceholderTag();

   public static void registerTags(@NotNull MessageTag... tags) {
      MessageTag[] var1 = tags;
      int var2 = tags.length;

      for(int var3 = 0; var3 < var2; ++var3) {
         MessageTag tag = var1[var3];
         registerTag(tag);
      }

   }

   public static void registerTag(@NotNull MessageTag tag, @NotNull String... aliases) {
      REGISTRY.put(tag.getName(), tag);
      String[] var2 = aliases;
      int var3 = aliases.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         String alias = var2[var4];
         REGISTRY.put(alias, tag);
      }

   }

   @NotNull
   public static Collection<MessageTag> getTags() {
      return REGISTRY.values();
   }

   public static MessageTag getTag(@NotNull String name) {
      return (MessageTag)REGISTRY.get(name.toLowerCase());
   }

   static {
      registerTags(NO_PREFIX, OUTPUT, SOUND, PLACEHOLDER);
   }
}
