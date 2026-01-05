package su.nightexpress.nightcore.menu;

/** @deprecated */
@Deprecated
public enum MenuSize {
   CHEST_9(9),
   CHEST_18(18),
   CHEST_27(27),
   CHEST_36(36),
   CHEST_45(45),
   CHEST_54(54);

   private final int size;

   private MenuSize(int param3) {
      this.size = size;
   }

   public int getSize() {
      return this.size;
   }

   // $FF: synthetic method
   private static MenuSize[] $values() {
      return new MenuSize[]{CHEST_9, CHEST_18, CHEST_27, CHEST_36, CHEST_45, CHEST_54};
   }
}
