package su.nightexpress.nightcore.util.text.tag.decorator;

import java.awt.Color;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.jetbrains.annotations.NotNull;

public class GradientColorDecorator implements ColorDecorator {
   private final Color color;
   private final Color colorEnd;
   private Color[] colors;
   private int colorIndex;

   public GradientColorDecorator(@NotNull Color color, @NotNull Color colorEnd) {
      this.color = color;
      this.colorEnd = colorEnd;
   }

   @NotNull
   public Color getColor() {
      return this.color;
   }

   @NotNull
   public Color getColorEnd() {
      return this.colorEnd;
   }

   public boolean isCreated() {
      return this.colors != null && this.colors.length > 0;
   }

   public boolean hasNextColor() {
      return this.isCreated() && this.colorIndex < this.colors.length;
   }

   public Color[] createGradient(int length) {
      this.colors = new Color[length];

      for(int index = 0; index < length; ++index) {
         double percent = (double)index / (double)length;
         int red = (int)((double)this.color.getRed() + percent * (double)(this.colorEnd.getRed() - this.color.getRed()));
         int green = (int)((double)this.color.getGreen() + percent * (double)(this.colorEnd.getGreen() - this.color.getGreen()));
         int blue = (int)((double)this.color.getBlue() + percent * (double)(this.colorEnd.getBlue() - this.color.getBlue()));
         Color color = new Color(red, green, blue);
         this.colors[index] = color;
      }

      return this.colors;
   }

   public Color[] getColors() {
      return this.colors;
   }

   public Color nextColor() {
      return this.colors[this.colorIndex++];
   }

   public Color getLatestcColor() {
      return this.colors[this.colors.length - 1];
   }

   public void decorate(@NotNull BaseComponent component) {
      if (component instanceof TextComponent) {
         TextComponent textComponent = (TextComponent)component;
         int length = 0;
         char[] var4 = textComponent.getText().toCharArray();
         int var5 = var4.length;

         for(int var6 = 0; var6 < var5; ++var6) {
            char letter = var4[var6];
            if (!Character.isWhitespace(letter)) {
               ++length;
            }

            textComponent.addExtra(new TextComponent(String.valueOf(letter)));
         }

         if (!this.isCreated()) {
            this.createGradient(length);
         }

         textComponent.setText("");
         textComponent.getExtra().forEach((extra) -> {
            if (extra instanceof TextComponent) {
               TextComponent extraText = (TextComponent)extra;
               if (extraText.getText().isBlank()) {
                  return;
               }
            }

            if (this.hasNextColor()) {
               extra.setColor(ChatColor.of(this.nextColor()));
            }

         });
      } else {
         if (!this.isCreated()) {
            this.createGradient(1);
         }

         if (this.hasNextColor()) {
            component.setColor(ChatColor.of(this.nextColor()));
         }

      }
   }
}
