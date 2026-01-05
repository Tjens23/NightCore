package su.nightexpress.nightcore.menu.click;

import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;

/** @deprecated */
@Deprecated
public enum ClickType {
   LEFT,
   RIGHT,
   SHIFT_LEFT,
   SHIFT_RIGHT,
   DROP_KEY,
   SWAP_KEY,
   NUMBER_1,
   NUMBER_2,
   NUMBER_3,
   NUMBER_4,
   NUMBER_5,
   NUMBER_6,
   NUMBER_7,
   NUMBER_8,
   NUMBER_9;

   @NotNull
   public static ClickType from(@NotNull InventoryClickEvent event) {
      if (event.getClick() == org.bukkit.event.inventory.ClickType.DROP) {
         return DROP_KEY;
      } else if (event.getClick() == org.bukkit.event.inventory.ClickType.SWAP_OFFHAND) {
         return SWAP_KEY;
      } else if (event.getHotbarButton() >= 0) {
         ClickType var10000;
         switch(event.getHotbarButton()) {
         case 0:
            var10000 = NUMBER_1;
            break;
         case 1:
            var10000 = NUMBER_2;
            break;
         case 2:
            var10000 = NUMBER_3;
            break;
         case 3:
            var10000 = NUMBER_4;
            break;
         case 4:
            var10000 = NUMBER_5;
            break;
         case 5:
            var10000 = NUMBER_6;
            break;
         case 6:
            var10000 = NUMBER_7;
            break;
         case 7:
            var10000 = NUMBER_8;
            break;
         case 8:
            var10000 = NUMBER_9;
            break;
         default:
            throw new IllegalStateException("Unexpected value: " + event.getHotbarButton());
         }

         return var10000;
      } else if (event.isShiftClick()) {
         return event.isLeftClick() ? SHIFT_LEFT : SHIFT_RIGHT;
      } else {
         return event.isLeftClick() ? LEFT : RIGHT;
      }
   }

   // $FF: synthetic method
   private static ClickType[] $values() {
      return new ClickType[]{LEFT, RIGHT, SHIFT_LEFT, SHIFT_RIGHT, DROP_KEY, SWAP_KEY, NUMBER_1, NUMBER_2, NUMBER_3, NUMBER_4, NUMBER_5, NUMBER_6, NUMBER_7, NUMBER_8, NUMBER_9};
   }
}
