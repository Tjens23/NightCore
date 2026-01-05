package su.nightexpress.nightcore.util.text.tag.api;

import java.util.HashSet;
import java.util.Set;
import org.jetbrains.annotations.NotNull;

public class Tag {
   public static final char OPEN_BRACKET = '<';
   public static final char CLOSE_BRACKET = '>';
   public static final char CLOSE_SLASH = '/';
   protected final String name;
   protected final Set<String> aliases;

   public Tag(@NotNull String name) {
      this(name, new String[0]);
   }

   public Tag(@NotNull String name, @NotNull String[] aliases) {
      this.name = name.toLowerCase();
      this.aliases = new HashSet();
      String[] var3 = aliases;
      int var4 = aliases.length;

      for(int var5 = 0; var5 < var4; ++var5) {
         String alias = var3[var5];
         this.aliases.add(alias.toLowerCase());
      }

      this.aliases.add(this.name);
   }

   @NotNull
   public static String brackets(@NotNull String str) {
      return "<" + str + ">";
   }

   @NotNull
   public static String closedBrackets(@NotNull String str) {
      return brackets("/" + str);
   }

   public final boolean isNamed(@NotNull String name) {
      return this.name.equalsIgnoreCase(name) || this.aliases.contains(name.toLowerCase());
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public final String getFullName() {
      return this.getBracketsName();
   }

   @NotNull
   public final String getClosingName() {
      return closedBrackets(this.getName());
   }

   @NotNull
   public final String getBracketsName() {
      return brackets(this.getName());
   }

   @NotNull
   public final String getName() {
      return this.name;
   }

   @NotNull
   public final Set<String> getAliases() {
      return this.aliases;
   }

   public String toString() {
      return "Tag{name='" + this.name + "'}";
   }
}
