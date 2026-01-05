package su.nightexpress.nightcore.ui.dialog;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.md_5.bungee.api.chat.ClickEvent.Action;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.core.CoreLang;
import su.nightexpress.nightcore.ui.menu.Menu;
import su.nightexpress.nightcore.ui.menu.MenuRegistry;
import su.nightexpress.nightcore.ui.menu.MenuViewer;
import su.nightexpress.nightcore.util.Placeholders;
import su.nightexpress.nightcore.util.Players;
import su.nightexpress.nightcore.util.text.NightMessage;
import su.nightexpress.nightcore.util.text.tag.Tags;
import su.nightexpress.nightcore.util.text.tag.impl.ColorTag;
import su.nightexpress.nightcore.util.time.TimeFormats;

public class DialogManager {
   private static final Map<UUID, Dialog> DIALOG_MAP = new HashMap();
   public static final String EXIT = "#exit";
   public static final String VALUES = "#values";

   public static void shutdown() {
      DIALOG_MAP.clear();
   }

   @NotNull
   public static Set<Dialog> getDialogs() {
      return new HashSet(DIALOG_MAP.values());
   }

   public static void tickDialogs() {
      getDialogs().forEach(DialogManager::tickDialog);
   }

   private static void tickDialog(@NotNull Dialog dialog) {
      if (dialog.isExpired()) {
         stopDialog(dialog);
      } else {
         displayPrompt(dialog, 0);
         dialog.tick();
      }
   }

   private static void displayPrompt(@NotNull Dialog dialog, int fade) {
      Player player = dialog.getPlayer();
      String title = NightMessage.asLegacy(CoreLang.DIALOG_HEADER.getString().replace("%time%", TimeFormats.toLiteral(dialog.getLifetimeMillis())));
      String sub = NightMessage.asLegacy(dialog.getPrompt());
      player.sendTitle(title, sub, fade, 40, 20);
   }

   public static boolean isInDialog(@NotNull Player player) {
      return getDialog(player) != null;
   }

   @Nullable
   public static Dialog getDialog(@NotNull Player player) {
      return (Dialog)DIALOG_MAP.get(player.getUniqueId());
   }

   public static void startDialog(@NotNull Dialog.Builder builder) {
      startDialog(builder.build());
   }

   public static void startDialog(@NotNull Dialog dialog) {
      Player player = dialog.getPlayer();
      MenuViewer viewer = MenuRegistry.getViewer(player);
      if (viewer != null) {
         dialog.setLastMenu(viewer.getMenu());
         dialog.setLastPage(viewer.getPage());
      }

      displaySuggestions(dialog, 1);
      displayPrompt(dialog, 20);
      DIALOG_MAP.put(player.getUniqueId(), dialog);
      CoreLang.DIALOG_INFO_EXIT.getMessage().send(player);
   }

   public static void stopDialog(@NotNull Player player) {
      Dialog dialog = getDialog(player);
      if (dialog != null) {
         stopDialog(dialog);
      }
   }

   public static void stopDialog(@NotNull Dialog dialog) {
      Player player = dialog.getPlayer();
      Menu menu = dialog.getLastMenu();
      if (menu != null) {
         menu.flush(player, (viewer) -> {
            viewer.setPage(dialog.getLastPage());
         });
      }

      DIALOG_MAP.remove(player.getUniqueId());
   }

   public static void displaySuggestions(@NotNull Dialog dialog, int page) {
      List<String> suggestions = dialog.getSuggestions();
      if (suggestions != null && !suggestions.isEmpty()) {
         boolean autoRun = dialog.isSuggestionAutoRun();
         int perPage = 10;
         int pages = (int)Math.ceil((double)suggestions.size() / (double)perPage);
         if (page < 1) {
            page = 1;
         } else if (page > pages) {
            page = pages;
         }

         int skip = (page - 1) * perPage;
         boolean isLastPage = page == pages;
         boolean isFirstPage = page == 1;
         List<String> items = suggestions.stream().skip((long)skip).limit((long)perPage).toList();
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
            builder.append(Tags.LIGHT_RED.enclose(Tags.HOVER.encloseHint(Tags.CLICK.encloseRun("[<]", "/#values " + (page - 1)), Tags.GRAY.enclose("Previous Page"))));
         }

         builder.append(Tags.YELLOW.enclose(" " + page));
         builder.append(Tags.ORANGE.enclose("/"));
         builder.append(Tags.YELLOW.enclose(pages + " "));
         if (isLastPage) {
            builder.append(Tags.GRAY.enclose("[>]"));
         } else {
            builder.append(Tags.LIGHT_RED.enclose(Tags.HOVER.encloseHint(Tags.CLICK.encloseRun("[>]", "/#values " + (page + 1)), Tags.GRAY.enclose("Next Page"))));
         }

         builder.append(Tags.ORANGE.enclose(" " + "=".repeat(9)));
         Players.sendModernMessage(dialog.getPlayer(), builder.toString());
      }
   }
}
