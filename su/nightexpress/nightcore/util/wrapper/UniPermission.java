package su.nightexpress.nightcore.util.wrapper;

import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class UniPermission extends Permission {
   public UniPermission(@NotNull String name) {
      this(name, (String)null, (PermissionDefault)null);
   }

   public UniPermission(@NotNull String name, @Nullable PermissionDefault defaultValue) {
      this(name, (String)null, defaultValue);
   }

   public UniPermission(@NotNull String name, @Nullable String description) {
      this(name, description, PermissionDefault.OP);
   }

   public UniPermission(@NotNull String name, @Nullable String description, @Nullable PermissionDefault defaultValue) {
      super(name, description, defaultValue);
   }

   @NotNull
   public UniPermission description(String... desc) {
      this.setDescription(String.join(" ", desc));
      return this;
   }

   public void addChildren(@NotNull Permission... childrens) {
      Permission[] var2 = childrens;
      int var3 = childrens.length;

      for(int var4 = 0; var4 < var3; ++var4) {
         Permission children = var2[var4];
         children.addParent(this, true);
      }

   }
}
