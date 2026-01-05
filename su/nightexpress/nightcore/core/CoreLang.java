package su.nightexpress.nightcore.core;

import net.md_5.bungee.api.chat.HoverEvent.Action;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.language.entry.LangEnum;
import su.nightexpress.nightcore.language.entry.LangItem;
import su.nightexpress.nightcore.language.entry.LangString;
import su.nightexpress.nightcore.language.entry.LangText;
import su.nightexpress.nightcore.language.entry.LangUIButton;
import su.nightexpress.nightcore.ui.menu.click.ClickKey;
import su.nightexpress.nightcore.util.Placeholders;
import su.nightexpress.nightcore.util.text.tag.Tags;
import su.nightexpress.nightcore.util.text.tag.impl.ClickTag;
import su.nightexpress.nightcore.util.text.tag.impl.ColorTag;

public class CoreLang {
   public static final LangEnum<ClickKey> CLICK_KEY = LangEnum.of("ClickKey", ClickKey.class, (map) -> {
      map.put(ClickKey.LEFT, "L-Click");
      map.put(ClickKey.RIGHT, "R-Click");
      map.put(ClickKey.SHIFT_LEFT, "Shift + L-Click");
      map.put(ClickKey.SHIFT_RIGHT, "Shift + R-Click");
      map.put(ClickKey.DROP_KEY, "Drop [Q]");
      map.put(ClickKey.SWAP_KEY, "Swap [F]");
      map.put(ClickKey.DRAG_N_DROP, "Drag & Drop");
   });
   public static final LangString COMMAND_ARGUMENT_FORMAT_REQUIRED;
   public static final LangString COMMAND_ARGUMENT_FORMAT_OPTIONAL;
   public static final LangString COMMAND_FLAG_FORMAT;
   public static final LangString COMMAND_ARGUMENT_NAME_GENERIC;
   public static final LangString COMMAND_ARGUMENT_NAME_TYPE;
   public static final LangString COMMAND_ARGUMENT_NAME_NAME;
   public static final LangString COMMAND_ARGUMENT_NAME_PLAYER;
   public static final LangString COMMAND_ARGUMENT_NAME_WORLD;
   public static final LangString COMMAND_ARGUMENT_NAME_AMOUNT;
   public static final LangString COMMAND_ARGUMENT_NAME_MATERIAL;
   public static final LangString COMMAND_ARGUMENT_NAME_ITEM_MATERIAL;
   public static final LangString COMMAND_ARGUMENT_NAME_BLOCK_MATERIAL;
   public static final LangString COMMAND_ARGUMENT_NAME_ENCHANTMENT;
   public static final LangText COMMAND_HELP_LIST;
   public static final LangString COMMAND_HELP_ENTRY;
   public static final LangString COMMAND_HELP_DESC;
   public static final LangString COMMAND_CHECKPERM_DESC;
   public static final LangString COMMAND_DUMPITEM_DESC;
   public static final LangString COMMAND_RELOAD_DESC;
   public static final LangText COMMAND_RELOAD_DONE;
   public static final LangString TIME_DAY;
   public static final LangString TIME_HOUR;
   public static final LangString TIME_MINUTE;
   public static final LangString TIME_SECOND;
   public static final LangString TIME_DELIMITER;
   public static final LangString OTHER_YES;
   public static final LangString OTHER_NO;
   public static final LangString OTHER_ENABLED;
   public static final LangString OTHER_DISABLED;
   public static final LangString OTHER_ANY;
   public static final LangString OTHER_NONE;
   public static final LangString OTHER_NEVER;
   public static final LangString OTHER_ONE_TIMED;
   public static final LangString OTHER_UNLIMITED;
   public static final LangString OTHER_INFINITY;
   public static final LangString ENTRY_GOOD;
   public static final LangString ENTRY_BAD;
   public static final LangString ENTRY_WARN;
   public static final LangText ERROR_INVALID_PLAYER;
   public static final LangText ERROR_INVALID_WORLD;
   public static final LangText ERROR_INVALID_NUMBER;
   /** @deprecated */
   @Deprecated
   public static final LangText ERROR_INVALID_MATERIAL;
   /** @deprecated */
   @Deprecated
   public static final LangText ERROR_INVALID_ENCHANTMENT;
   public static final LangText ERROR_NO_PERMISSION;
   public static final LangText ERROR_COMMAND_PARSE_FLAG;
   public static final LangText ERROR_COMMAND_PARSE_ARGUMENT;
   public static final LangText ERROR_COMMAND_INVALID_PLAYER_ARGUMENT;
   public static final LangText ERROR_COMMAND_INVALID_WORLD_ARGUMENT;
   public static final LangText ERROR_COMMAND_INVALID_NUMBER_ARGUMENT;
   public static final LangText ERROR_COMMAND_INVALID_MATERIAL_ARGUMENT;
   public static final LangText ERROR_COMMAND_INVALID_ENCHANTMENT_ARGUMENT;
   public static final LangText ERROR_COMMAND_NOT_YOURSELF;
   public static final LangText ERROR_COMMAND_PLAYER_ONLY;
   public static final LangText ERROR_COMMAND_USAGE;
   /** @deprecated */
   @Deprecated
   public static final LangText EDITOR_ACTION_EXIT;
   public static final LangString DIALOG_HEADER;
   public static final LangString DIALOG_DEFAULT_PROMPT;
   public static final LangText DIALOG_INFO_EXIT;
   /** @deprecated */
   @Deprecated
   public static final LangString EDITOR_INPUT_HEADER_MAIN;
   /** @deprecated */
   @Deprecated
   public static final LangString EDITOR_INPUT_HEADER_ERROR;
   /** @deprecated */
   @Deprecated
   public static final LangString EDITOR_INPUT_ERROR_NOT_INTEGER;
   /** @deprecated */
   @Deprecated
   public static final LangString EDITOR_INPUT_ERROR_GENERIC;
   public static final LangString EDITOR_BUTTON_NAME;
   public static final LangString EDITOR_BUTTON_DESCRIPTION;
   public static final LangString EDITOR_BUTTON_CURRENT_DEFAULT_NAME;
   public static final LangString EDITOR_BUTTON_CURRENT_INFO;
   public static final LangString EDITOR_BUTTON_CLICK_KEY;
   /** @deprecated */
   @Deprecated
   public static final LangItem EDITOR_ITEM_CLOSE;
   /** @deprecated */
   @Deprecated
   public static final LangItem EDITOR_ITEM_RETURN;
   /** @deprecated */
   @Deprecated
   public static final LangItem EDITOR_ITEM_NEXT_PAGE;
   /** @deprecated */
   @Deprecated
   public static final LangItem EDITOR_ITEM_PREVIOUS_PAGE;
   public static final LangUIButton EDITOR_ITEM_EXIT;
   public static final LangUIButton EDITOR_ITEM_BACK;
   public static final LangUIButton EDITOR_ITEM_NEXT;
   public static final LangUIButton EDITOR_ITEM_PREVIOUS;

   @NotNull
   public static String getYesOrNo(boolean value) {
      return (value ? OTHER_YES : OTHER_NO).getString();
   }

   @NotNull
   public static String getEnabledOrDisabled(boolean value) {
      return (value ? OTHER_ENABLED : OTHER_DISABLED).getString();
   }

   @NotNull
   public static String goodEntry(@NotNull String str) {
      return ENTRY_GOOD.getString().replace("%entry%", str);
   }

   @NotNull
   public static String badEntry(@NotNull String str) {
      return ENTRY_BAD.getString().replace("%entry%", str);
   }

   @NotNull
   public static String warnEntry(@NotNull String str) {
      return ENTRY_WARN.getString().replace("%entry%", str);
   }

   static {
      COMMAND_ARGUMENT_FORMAT_REQUIRED = LangString.of("Command.Argument.Type.Required", Tags.LIGHT_RED.enclose("<%name%>"));
      COMMAND_ARGUMENT_FORMAT_OPTIONAL = LangString.of("Command.Argument.Type.Optional", Tags.LIGHT_YELLOW.enclose("[%name%]"));
      COMMAND_FLAG_FORMAT = LangString.of("Command.Flag.Format", Tags.LIGHT_GRAY.enclose("[%name%]"));
      COMMAND_ARGUMENT_NAME_GENERIC = LangString.of("Command.Argument.Name.Generic", "value");
      COMMAND_ARGUMENT_NAME_TYPE = LangString.of("Command.Argument.Name.Type", "type");
      COMMAND_ARGUMENT_NAME_NAME = LangString.of("Command.Argument.Name.Name", "name");
      COMMAND_ARGUMENT_NAME_PLAYER = LangString.of("Command.Argument.Name.Player", "player");
      COMMAND_ARGUMENT_NAME_WORLD = LangString.of("Command.Argument.Name.World", "world");
      COMMAND_ARGUMENT_NAME_AMOUNT = LangString.of("Command.Argument.Name.Amount", "amount");
      COMMAND_ARGUMENT_NAME_MATERIAL = LangString.of("Command.Argument.Name.Material", "material");
      COMMAND_ARGUMENT_NAME_ITEM_MATERIAL = LangString.of("Command.Argument.Name.ItemMaterial", "item type");
      COMMAND_ARGUMENT_NAME_BLOCK_MATERIAL = LangString.of("Command.Argument.Name.BlockMaterial", "block type");
      COMMAND_ARGUMENT_NAME_ENCHANTMENT = LangString.of("Command.Argument.Name.Enchantment", "enchantment");
      String[] var10001 = new String[]{Placeholders.TAG_NO_PREFIX, " ", null, null, null, null, null, null};
      String var10004 = Tags.YELLOW.enclose(Tags.BOLD.enclose("%name%"));
      var10001[2] = "  " + var10004 + Tags.GRAY.enclose(" - ") + Tags.YELLOW.enclose(Tags.BOLD.enclose("Commands:"));
      var10001[3] = " ";
      ColorTag var3 = Tags.GRAY;
      String var10005 = Tags.RED.enclose(Tags.BOLD.enclose("<>"));
      var10001[4] = var3.enclose("  " + var10005 + " - Required, " + Tags.GREEN.enclose(Tags.BOLD.enclose("[]")) + " - Optional.");
      var10001[5] = " ";
      var10001[6] = "%entry%";
      var10001[7] = " ";
      COMMAND_HELP_LIST = LangText.of("Command.Help.List", var10001);
      String var1 = Tags.YELLOW.enclose("/%command_label%");
      COMMAND_HELP_ENTRY = LangString.of("Command.Help.Entry", "  " + var1 + " " + Tags.ORANGE.enclose("%command_usage%") + Tags.GRAY.enclose(" - %command_description%"));
      COMMAND_HELP_DESC = LangString.of("Command.Help.Desc", "Show help page.");
      COMMAND_CHECKPERM_DESC = LangString.of("Command.CheckPerm.Desc", "Print player permission info.");
      COMMAND_DUMPITEM_DESC = LangString.of("Command.DumpItem.Desc", "Print item components info.");
      COMMAND_RELOAD_DESC = LangString.of("Command.Reload.Desc", "Reload the plugin.");
      COMMAND_RELOAD_DONE = LangText.of("Command.Reload.Done", Tags.LIGHT_GRAY.enclose("Plugin " + Tags.LIGHT_GREEN.enclose("reloaded") + "!"));
      TIME_DAY = LangString.of("Time.Day", "%amount%d.");
      TIME_HOUR = LangString.of("Time.Hour", "%amount%h.");
      TIME_MINUTE = LangString.of("Time.Min", "%amount%min.");
      TIME_SECOND = LangString.of("Time.Sec", "%amount%sec.");
      TIME_DELIMITER = LangString.of("Time.Delimiter", " ");
      OTHER_YES = LangString.of("Other.Yes", Tags.GREEN.enclose("Yes"));
      OTHER_NO = LangString.of("Other.No", Tags.RED.enclose("No"));
      OTHER_ENABLED = LangString.of("Other.Enabled", Tags.GREEN.enclose("Enabled"));
      OTHER_DISABLED = LangString.of("Other.Disabled", Tags.RED.enclose("Disabled"));
      OTHER_ANY = LangString.of("Other.Any", "Any");
      OTHER_NONE = LangString.of("Other.None", "None");
      OTHER_NEVER = LangString.of("Other.Never", "Never");
      OTHER_ONE_TIMED = LangString.of("Other.OneTimed", "One-Timed");
      OTHER_UNLIMITED = LangString.of("Other.Unlimited", "Unlimited");
      OTHER_INFINITY = LangString.of("Other.Infinity", "∞");
      var1 = Tags.GREEN.enclose("✔");
      ENTRY_GOOD = LangString.of("Entry.Good", var1 + " " + Tags.GRAY.enclose("%entry%"));
      var1 = Tags.RED.enclose("✘");
      ENTRY_BAD = LangString.of("Entry.Bad", var1 + " " + Tags.GRAY.enclose("%entry%"));
      var1 = Tags.ORANGE.enclose("[❗]");
      ENTRY_WARN = LangString.of("Entry.Warn", var1 + " " + Tags.GRAY.enclose("%entry%"));
      ERROR_INVALID_PLAYER = LangText.of("Error.Invalid_Player", Tags.RED.enclose("Invalid player!"));
      ERROR_INVALID_WORLD = LangText.of("Error.Invalid_World", Tags.RED.enclose("Invalid world!"));
      ERROR_INVALID_NUMBER = LangText.of("Error.Invalid_Number", Tags.RED.enclose("Invalid number!"));
      ERROR_INVALID_MATERIAL = LangText.of("Error.InvalidMaterial", Tags.RED.enclose("Invalid material!"));
      ERROR_INVALID_ENCHANTMENT = LangText.of("Error.InvalidEnchantment", Tags.RED.enclose("Invalid enchantment!"));
      ERROR_NO_PERMISSION = LangText.of("Error.NoPermission", Tags.RED.enclose("You don't have permissions to do that!"));
      ColorTag var2 = Tags.LIGHT_GRAY;
      String var10002 = Tags.LIGHT_RED.enclose("%value%");
      ERROR_COMMAND_PARSE_FLAG = LangText.of("Error.Command.ParseFlag", var2.enclose("Invalid value " + var10002 + " for " + Tags.LIGHT_RED.enclose("%name%") + " flag."));
      var2 = Tags.LIGHT_GRAY;
      var10002 = Tags.LIGHT_RED.enclose("%value%");
      ERROR_COMMAND_PARSE_ARGUMENT = LangText.of("Error.Command.ParseArgument", var2.enclose("Invalid value " + var10002 + " for " + Tags.LIGHT_RED.enclose("%name%") + " argument."));
      ERROR_COMMAND_INVALID_PLAYER_ARGUMENT = LangText.of("Error.Command.Argument.InvalidPlayer", Tags.LIGHT_GRAY.enclose(Tags.LIGHT_RED.enclose("Can not find player %value%") + "!"));
      ERROR_COMMAND_INVALID_WORLD_ARGUMENT = LangText.of("Error.Command.Argument.InvalidWorld", Tags.LIGHT_GRAY.enclose(Tags.LIGHT_RED.enclose("Can not find world %value%") + "!"));
      ERROR_COMMAND_INVALID_NUMBER_ARGUMENT = LangText.of("Error.Command.Argument.InvalidNumber", Tags.LIGHT_GRAY.enclose(Tags.LIGHT_RED.enclose("%value%") + " is not a valid number!"));
      ERROR_COMMAND_INVALID_MATERIAL_ARGUMENT = LangText.of("Error.Command.Argument.InvalidMaterial", Tags.LIGHT_GRAY.enclose(Tags.LIGHT_RED.enclose("%value%") + " is not a valid material!"));
      ERROR_COMMAND_INVALID_ENCHANTMENT_ARGUMENT = LangText.of("Error.Command.Argument.InvalidEnchantment", Tags.LIGHT_GRAY.enclose(Tags.LIGHT_RED.enclose("%value%") + " is not a valid enchantment!"));
      ERROR_COMMAND_NOT_YOURSELF = LangText.of("Error.Command.NotYourself", Tags.RED.enclose("This command can not be used on yourself."));
      ERROR_COMMAND_PLAYER_ONLY = LangText.of("Error.Command.PlayerOnly", Tags.RED.enclose("This command is for players only."));
      var10001 = new String[]{Placeholders.TAG_NO_PREFIX, " ", null, null, null};
      var10004 = Tags.RED.enclose("Error: ");
      var10001[2] = var10004 + Tags.GRAY.enclose("Wrong arguments!");
      var10004 = Tags.RED.enclose("Usage: ");
      var10001[3] = var10004 + Tags.YELLOW.enclose("/%command_label%") + " " + Tags.ORANGE.enclose("%command_usage%");
      var10001[4] = " ";
      ERROR_COMMAND_USAGE = LangText.of("Error.Command.Usage", var10001);
      var10001 = new String[]{Placeholders.TAG_NO_PREFIX, "", null, null};
      var3 = Tags.GRAY;
      ClickTag var0 = Tags.CLICK;
      String var10006 = Tags.HOVER.enclose(Tags.GREEN.enclose("[Here]"), Action.SHOW_TEXT, Tags.GRAY.enclose("Click to cancel"));
      var10001[2] = var3.enclose("Click " + var0.enclose(var10006, net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/#exit") + " to leave input mode.");
      var10001[3] = "";
      EDITOR_ACTION_EXIT = LangText.of("Editor.Action.Exit", var10001);
      DIALOG_HEADER = LangString.of("Dialog.Header", Tags.LIGHT_YELLOW.enclose("%time%"));
      DIALOG_DEFAULT_PROMPT = LangString.of("Dialog.DefaultPrompt", Tags.LIGHT_GRAY.enclose("Enter " + Tags.LIGHT_GREEN.enclose("[Value]")));
      var10001 = new String[]{Placeholders.TAG_NO_PREFIX, "", null, null};
      var3 = Tags.GRAY;
      var0 = Tags.CLICK;
      var10006 = Tags.HOVER.encloseHint(Tags.GREEN.enclose("[Here]"), Tags.GRAY.enclose("Click to cancel."));
      var10001[2] = var3.enclose("Click " + var0.encloseRun(var10006, "/#exit") + " to leave input mode.");
      var10001[3] = "";
      DIALOG_INFO_EXIT = LangText.of("Dialog.Info.Exit", var10001);
      EDITOR_INPUT_HEADER_MAIN = LangString.of("Editor.Input.Header.Main", Tags.GREEN.enclose(Tags.BOLD.enclose("Input Mode")));
      EDITOR_INPUT_HEADER_ERROR = LangString.of("Editor.Input.Header.Error", Tags.RED.enclose(Tags.BOLD.enclose("ERROR")));
      EDITOR_INPUT_ERROR_NOT_INTEGER = LangString.of("Editor.Input.Error.NotInteger", Tags.GRAY.enclose("Expecting " + Tags.RED.enclose("whole") + " number!"));
      EDITOR_INPUT_ERROR_GENERIC = LangString.of("Editor.Input.Error.Generic", Tags.GRAY.enclose("Invalid value!"));
      EDITOR_BUTTON_NAME = LangString.of("Editor.Button.Name", Tags.LIGHT_YELLOW.enclose(Tags.BOLD.enclose("%name%")));
      EDITOR_BUTTON_DESCRIPTION = LangString.of("Editor.Button.Description", Tags.GRAY.enclose("%entry%"));
      EDITOR_BUTTON_CURRENT_DEFAULT_NAME = LangString.of("Editor.Button.Current.DefaultName", "Current");
      EDITOR_BUTTON_CURRENT_INFO = LangString.of("Editor.Button.Current.Info", Tags.LIGHT_YELLOW.enclose("● " + Tags.LIGHT_GRAY.enclose("%name%: ") + "%value%"));
      var1 = Tags.LIGHT_YELLOW.enclose("[▶]");
      EDITOR_BUTTON_CLICK_KEY = LangString.of("Editor.Button.ClickKey", var1 + " " + Tags.LIGHT_GRAY.enclose("%name% to " + Tags.LIGHT_YELLOW.enclose("%value%") + "."));
      EDITOR_ITEM_CLOSE = LangItem.of("Editor.Generic.Close", Tags.LIGHT_RED.enclose(Tags.BOLD.enclose("Exit")));
      EDITOR_ITEM_RETURN = LangItem.of("Editor.Generic.Return", Tags.LIGHT_GRAY.enclose(Tags.BOLD.enclose("Return")));
      EDITOR_ITEM_NEXT_PAGE = LangItem.of("Editor.Generic.NextPage", Tags.LIGHT_GRAY.enclose("Next Page →"));
      EDITOR_ITEM_PREVIOUS_PAGE = LangItem.of("Editor.Generic.PreviousPage", Tags.LIGHT_GRAY.enclose("← Previous Page"));
      EDITOR_ITEM_EXIT = LangUIButton.builder("Editor.Item.Exit", Tags.LIGHT_RED.enclose(Tags.BOLD.enclose("Exit"))).build();
      EDITOR_ITEM_BACK = LangUIButton.builder("Editor.Item.Return", Tags.LIGHT_GRAY.enclose(Tags.BOLD.enclose("Return"))).build();
      EDITOR_ITEM_NEXT = LangUIButton.builder("Editor.Item.NextPage", Tags.LIGHT_GRAY.enclose(Tags.UNBOLD.enclose("Next Page →"))).build();
      EDITOR_ITEM_PREVIOUS = LangUIButton.builder("Editor.Item.PreviousPage", Tags.LIGHT_GRAY.enclose(Tags.UNBOLD.enclose("← Previous Page"))).build();
   }
}
