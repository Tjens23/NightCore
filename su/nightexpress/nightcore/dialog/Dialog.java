package su.nightexpress.nightcore.dialog;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import net.md_5.bungee.api.chat.ClickEvent.Action;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.core.CoreLang;
import su.nightexpress.nightcore.menu.api.Menu;
import su.nightexpress.nightcore.menu.impl.AbstractMenu;
import su.nightexpress.nightcore.util.Placeholders;
import su.nightexpress.nightcore.util.Players;
import su.nightexpress.nightcore.util.text.NightMessage;
import su.nightexpress.nightcore.util.text.TextRoot;
import su.nightexpress.nightcore.util.text.tag.Tags;
import su.nightexpress.nightcore.util.text.tag.impl.ColorTag;

/** @deprecated */
@Deprecated
public class Dialog {
   private static final Map<UUID, Dialog> DIALOG_MAP = new ConcurrentHashMap();
   private static final int DEFAULT_TIMEOUT = 60;
   public static final String EXIT = "#exit";
   public static final String VALUES = "#values";
   private final Player player;
   private final DialogHandler handler;
   private Menu lastMenu;
   private List<String> suggestions;
   private long timeoutDate;

   public Dialog(@NotNull Player player, @NotNull DialogHandler handler) {
      this.player = player;
      this.handler = handler;
      this.suggestions = new ArrayList();
      this.setTimeout(60);
   }

   public boolean isTimedOut() {
      return this.timeoutDate > 0L && System.currentTimeMillis() >= this.timeoutDate;
   }

   @NotNull
   public Player getPlayer() {
      return this.player;
   }

   @NotNull
   public DialogHandler getHandler() {
      return this.handler;
   }

   @Nullable
   public Menu getLastMenu() {
      return this.lastMenu;
   }

   @NotNull
   public Dialog setLastMenu(@Nullable Menu lastMenu) {
      this.lastMenu = lastMenu;
      return this;
   }

   @NotNull
   public List<String> getSuggestions() {
      return this.suggestions;
   }

   @NotNull
   public Dialog setSuggestions(@NotNull Collection<String> suggestions, boolean autoRun) {
      this.suggestions = (List)suggestions.stream().sorted(String::compareTo).collect(Collectors.toCollection(ArrayList::new));
      this.displaySuggestions(autoRun, 1);
      return this;
   }

   public long getTimeoutDate() {
      return this.timeoutDate;
   }

   public void setTimeout(int timeout) {
      this.timeoutDate = System.currentTimeMillis() + TimeUnit.MILLISECONDS.convert((long)timeout, TimeUnit.SECONDS);
   }

   public void displaySuggestions(boolean autoRun, int page) {
      List<String> values = this.getSuggestions();
      if (!values.isEmpty()) {
         int perPage = 10;
         int pages = (int)Math.ceil((double)values.size() / (double)perPage);
         if (page < 1) {
            page = 1;
         } else if (page > pages) {
            page = pages;
         }

         int skip = (page - 1) * perPage;
         boolean isLastPage = page == pages;
         boolean isFirstPage = page == 1;
         List<String> items = values.stream().skip((long)skip).limit((long)perPage).toList();
         Action action = autoRun ? Action.RUN_COMMAND : Action.SUGGEST_COMMAND;
         StringBuilder var10000 = new StringBuilder();
         ColorTag var10001 = Tags.ORANGE;
         String var10002 = "=".repeat(8);
         StringBuilder builder = var10000.append(var10001.enclose(var10002 + "[ " + Tags.YELLOW.enclose("Value Helper") + " ]" + "=".repeat(8))).append(Placeholders.TAG_LINE_BREAK);
         items.forEach((element) -> {
            String hoverHint = Tags.GRAY.enclose("Click me to select " + Tags.CYAN.enclose(element) + ".");
            String clickCommand = element.charAt(0) == '/' ? element : "/" + element;
            builder.append(Tags.DARK_GRAY.enclose("> ")).append(Tags.GREEN.enclose(Tags.HOVER.encloseHint(Tags.CLICK.enclose(element, action, clickCommand), hoverHint)));
            builder.append(Placeholders.TAG_LINE_BREAK);
         });
         builder.append(Tags.ORANGE.enclose("=".repeat(9))).append(" ");
         if (isFirstPage) {
            builder.append(Tags.GRAY.enclose("[<]"));
         } else {
            builder.append(Tags.LIGHT_RED.enclose(Tags.HOVER.encloseHint(Tags.CLICK.encloseRun("[<]", "/#values " + (page - 1) + " " + autoRun), Tags.GRAY.enclose("Previous Page"))));
         }

         builder.append(Tags.YELLOW.enclose(" " + page));
         builder.append(Tags.ORANGE.enclose("/"));
         builder.append(Tags.YELLOW.enclose(pages + " "));
         if (isLastPage) {
            builder.append(Tags.GRAY.enclose("[>]"));
         } else {
            builder.append(Tags.LIGHT_RED.enclose(Tags.HOVER.encloseHint(Tags.CLICK.encloseRun("[>]", "/#values " + (page + 1) + " " + autoRun), Tags.GRAY.enclose("Next Page"))));
         }

         builder.append(Tags.ORANGE.enclose(" " + "=".repeat(9)));
         Players.sendModernMessage(this.player, builder.toString());
      }
   }

   /** @deprecated */
   @Deprecated
   public void prompt(@NotNull String text) {
      this.sendInfo(CoreLang.EDITOR_INPUT_HEADER_MAIN.getMessage().toLegacy(), NightMessage.asLegacy(text));
   }

   public void prompt(@NotNull TextRoot text) {
      this.info(CoreLang.EDITOR_INPUT_HEADER_MAIN.getMessage(), text);
   }

   /** @deprecated */
   @Deprecated
   public void error(@NotNull String text) {
      this.sendInfo(CoreLang.EDITOR_INPUT_HEADER_ERROR.getMessage().toLegacy(), NightMessage.asLegacy(text));
   }

   public void error(@NotNull TextRoot text) {
      this.info(CoreLang.EDITOR_INPUT_HEADER_ERROR.getMessage(), text);
   }

   public void info(@NotNull TextRoot title, @NotNull TextRoot text) {
      this.sendInfo(title.toLegacy(), text.toLegacy());
   }

   /** @deprecated */
   @Deprecated
   public void info(@NotNull String title, @NotNull String text) {
      this.sendInfo(NightMessage.asLegacy(title), NightMessage.asLegacy(text));
   }

   private void sendInfo(@NotNull String title, @NotNull String text) {
      this.getPlayer().sendTitle(title, text, 20, 32767, 20);
   }

   public static void checkTimeOut() {
      (new HashSet(DIALOG_MAP.values())).forEach((dialog) -> {
         if (dialog.isTimedOut()) {
            stop(dialog.player);
         }

      });
   }

   @NotNull
   public static Dialog create(@NotNull Player player, @NotNull DialogHandler handler) {
      Dialog dialog = (new Dialog(player, handler)).setLastMenu(AbstractMenu.getMenu(player));
      DIALOG_MAP.put(player.getUniqueId(), dialog);
      CoreLang.EDITOR_ACTION_EXIT.getMessage().send(player);
      return dialog;
   }

   @Nullable
   public static Dialog get(@NotNull Player player) {
      return (Dialog)DIALOG_MAP.get(player.getUniqueId());
   }

   public static void stop(@NotNull Player player) {
      Dialog dialog = (Dialog)DIALOG_MAP.remove(player.getUniqueId());
      if (dialog != null) {
         Menu menu = dialog.getLastMenu();
         if (menu != null) {
            menu.open(player);
         }

         player.sendTitle("", "", 1, 1, 1);
      }
   }

   public static void shutdown() {
      DIALOG_MAP.clear();
   }

   public static boolean contains(@NotNull Player player) {
      return get(player) != null;
   }
}
