package su.nightexpress.nightcore.command.experimental;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TabContext {
   private final CommandSender sender;
   private final Player player;
   private final String label;
   private final String[] args;
   private int index;

   public TabContext(@NotNull CommandSender sender, @NotNull String label, String[] args, int index) {
      this.sender = sender;
      Player var10001;
      if (sender instanceof Player) {
         Player user = (Player)sender;
         var10001 = user;
      } else {
         var10001 = null;
      }

      this.player = var10001;
      this.label = label;
      this.args = args;
      this.index = index;
   }

   @NotNull
   public CommandSender getSender() {
      return this.sender;
   }

   @Nullable
   public Player getPlayer() {
      return this.player;
   }

   @NotNull
   public Player getPlayerOrThrow() {
      if (this.player != null) {
         return this.player;
      } else {
         throw new IllegalStateException("TabContext is not bound to a player!");
      }
   }

   @NotNull
   public String getLabel() {
      return this.label;
   }

   @NotNull
   public String[] getArgs() {
      return this.args;
   }

   public int getIndex() {
      return this.index;
   }

   public void setIndex(int index) {
      this.index = index;
   }

   public String getAtIndex() {
      return this.args[this.index];
   }

   public String getInput() {
      return this.args[this.args.length - 1];
   }
}
