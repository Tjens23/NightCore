package su.nightexpress.nightcore.util.text.tag;

import java.awt.Color;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightCore;
import su.nightexpress.nightcore.config.FileConfig;
import su.nightexpress.nightcore.util.text.tag.api.Tag;
import su.nightexpress.nightcore.util.text.tag.impl.ClickTag;
import su.nightexpress.nightcore.util.text.tag.impl.ColorTag;
import su.nightexpress.nightcore.util.text.tag.impl.FontStyleTag;
import su.nightexpress.nightcore.util.text.tag.impl.FontTag;
import su.nightexpress.nightcore.util.text.tag.impl.GradientTag;
import su.nightexpress.nightcore.util.text.tag.impl.HexColorTag;
import su.nightexpress.nightcore.util.text.tag.impl.HoverTag;
import su.nightexpress.nightcore.util.text.tag.impl.LineBreakTag;
import su.nightexpress.nightcore.util.text.tag.impl.ResetTag;
import su.nightexpress.nightcore.util.text.tag.impl.ShortHexColorTag;
import su.nightexpress.nightcore.util.text.tag.impl.TranslationTag;

public class Tags {
   public static final String FILE_NAME = "colors.yml";
   private static final String COLORS_PATH = "Colors";
   private static final Map<String, Tag> REGISTRY = new HashMap();
   public static final GradientTag GRADIENT = new GradientTag();
   public static final LineBreakTag LINE_BREAK = new LineBreakTag();
   public static final FontTag FONT = new FontTag();
   public static final HoverTag HOVER = new HoverTag();
   public static final ClickTag CLICK = new ClickTag();
   public static final ResetTag RESET = new ResetTag();
   public static final HexColorTag HEX_COLOR = new HexColorTag();
   public static final ShortHexColorTag HEX_COLOR_SHORT = new ShortHexColorTag();
   public static final TranslationTag TRANSLATE = new TranslationTag();
   public static final FontStyleTag BOLD;
   public static final FontStyleTag ITALIC;
   public static final FontStyleTag OBFUSCATED;
   public static final FontStyleTag STRIKETHROUGH;
   public static final FontStyleTag UNDERLINED;
   public static final FontStyleTag UNBOLD;
   public static final FontStyleTag UNITALIC;
   public static final FontStyleTag UNOBFUSCATED;
   public static final FontStyleTag UNSTRIKETHROUGH;
   public static final FontStyleTag UNUNDERLINED;
   public static final ColorTag BLACK;
   public static final ColorTag WHITE;
   public static final ColorTag GRAY;
   public static final ColorTag GREEN;
   public static final ColorTag YELLOW;
   public static final ColorTag ORANGE;
   public static final ColorTag RED;
   public static final ColorTag BLUE;
   public static final ColorTag CYAN;
   public static final ColorTag PURPLE;
   public static final ColorTag PINK;
   public static final ColorTag DARK_GRAY;
   public static final ColorTag LIGHT_GRAY;
   public static final ColorTag LIGHT_GREEN;
   public static final ColorTag LIGHT_YELLOW;
   public static final ColorTag LIGHT_ORANGE;
   public static final ColorTag LIGHT_RED;
   public static final ColorTag LIGHT_BLUE;
   public static final ColorTag LIGHT_CYAN;
   public static final ColorTag LIGHT_PURPLE;
   public static final ColorTag LIGHT_PINK;

   public static void loadColorsFromFile(@NotNull NightCore core) {
      FileConfig config = FileConfig.loadOrExtract(core, "colors.yml");
      if (config.getSection("Colors").isEmpty()) {
         getTags().forEach((tag) -> {
            if (tag instanceof ColorTag) {
               ColorTag colorTag = (ColorTag)tag;
               Iterator var3 = colorTag.getAliases().iterator();

               while(var3.hasNext()) {
                  String alias = (String)var3.next();
                  config.set("Colors." + alias, colorTag.toHexString());
               }

            }
         });
      }

      config.getSection("Colors").forEach((name) -> {
         String hex = config.getString("Colors." + name);
         if (hex != null) {
            Color color = TagUtils.colorFromHexString(hex);
            registerTag(new ColorTag(name, color));
         }
      });
      config.saveChanges();
   }

   @NotNull
   public static Collection<Tag> getTags() {
      return REGISTRY.values();
   }

   public static void registerTags(@NotNull Tag... tags) {
      Tag[] var1 = tags;
      int var2 = tags.length;

      for(int var3 = 0; var3 < var2; ++var3) {
         Tag tag = var1[var3];
         registerTag(tag);
      }

   }

   public static void registerTag(@NotNull Tag tag) {
      Iterator var1 = tag.getAliases().iterator();

      while(var1.hasNext()) {
         String alias = (String)var1.next();
         REGISTRY.put(alias, tag);
      }

   }

   @Nullable
   public static Tag getTag(@NotNull String name) {
      return (Tag)REGISTRY.get(name.toLowerCase());
   }

   static {
      BOLD = new FontStyleTag("b", new String[]{"bold"}, FontStyleTag.Style.BOLD, false);
      ITALIC = new FontStyleTag("i", new String[]{"em", "italic"}, FontStyleTag.Style.ITALIC, false);
      OBFUSCATED = new FontStyleTag("o", new String[]{"obfuscated", "obf"}, FontStyleTag.Style.OBFUSCATED, false);
      STRIKETHROUGH = new FontStyleTag("s", new String[]{"strikethrough", "st"}, FontStyleTag.Style.STRIKETHROUGH, false);
      UNDERLINED = new FontStyleTag("u", new String[]{"underlined"}, FontStyleTag.Style.UNDERLINED, false);
      UNBOLD = BOLD.inverted();
      UNITALIC = ITALIC.inverted();
      UNOBFUSCATED = OBFUSCATED.inverted();
      UNSTRIKETHROUGH = STRIKETHROUGH.inverted();
      UNUNDERLINED = UNDERLINED.inverted();
      BLACK = new ColorTag("black", "#000000");
      WHITE = new ColorTag("white", "#ffffff");
      GRAY = new ColorTag("gray", "#aaa8a8");
      GREEN = new ColorTag("green", "#74ea31");
      YELLOW = new ColorTag("yellow", "#ead931");
      ORANGE = new ColorTag("orange", "#ea9631");
      RED = new ColorTag("red", "#ea3131");
      BLUE = new ColorTag("blue", "#3196ea");
      CYAN = new ColorTag("cyan", "#31eace");
      PURPLE = new ColorTag("purple", "#bd31ea");
      PINK = new ColorTag("pink", "#ea31b2");
      DARK_GRAY = new ColorTag("dgray", new String[]{"dark_gray"}, "#6c6c62");
      LIGHT_GRAY = new ColorTag("lgray", new String[]{"light_gray"}, "#d4d9d8");
      LIGHT_GREEN = new ColorTag("lgreen", new String[]{"light_green"}, "#91f251");
      LIGHT_YELLOW = new ColorTag("lyellow", new String[]{"light_yellow"}, "#ffeea2");
      LIGHT_ORANGE = new ColorTag("lorange", new String[]{"light_orange"}, "#fdba5e");
      LIGHT_RED = new ColorTag("lred", new String[]{"light_red"}, "#fd5e5e");
      LIGHT_BLUE = new ColorTag("lblue", new String[]{"light_blue"}, "#5e9dfd");
      LIGHT_CYAN = new ColorTag("lcyan", new String[]{"light_cyan"}, "#5edefd");
      LIGHT_PURPLE = new ColorTag("lpurple", new String[]{"light_purple"}, "#e39fff");
      LIGHT_PINK = new ColorTag("lpink", new String[]{"light_pink"}, "#fd8ddb");
      registerTags(BLACK, WHITE, GRAY, GREEN, YELLOW, ORANGE, RED, BLUE, CYAN, PURPLE, PINK, DARK_GRAY, LIGHT_GRAY, LIGHT_GREEN, LIGHT_YELLOW, LIGHT_ORANGE, LIGHT_RED, LIGHT_BLUE, LIGHT_CYAN, LIGHT_PURPLE, LIGHT_PINK);
      registerTags(BOLD, ITALIC, OBFUSCATED, STRIKETHROUGH, UNDERLINED, UNBOLD, UNITALIC, UNOBFUSCATED, UNSTRIKETHROUGH, UNUNDERLINED);
      registerTags(GRADIENT, LINE_BREAK, FONT, HOVER, CLICK, RESET, HEX_COLOR, HEX_COLOR_SHORT, TRANSLATE);
      registerTag(new ColorTag("dark_blue", "#0000AA"));
      registerTag(new ColorTag("dark_green", "#00AA00"));
      registerTag(new ColorTag("dark_aqua", "#00AAAA"));
      registerTag(new ColorTag("dark_red", "#AA0000"));
      registerTag(new ColorTag("dark_purple", "#AA00AA"));
      registerTag(new ColorTag("gold", "#FFAA00"));
      registerTag(new ColorTag("aqua", "#55FFFF"));
   }
}
