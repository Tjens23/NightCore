package su.nightexpress.nightcore.database;

import java.util.UUID;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightCorePlugin;

/** @deprecated */
@Deprecated
public abstract class AbstractUser<P extends NightCorePlugin> implements DataUser {
   protected final P plugin;
   protected final UUID uuid;
   protected String name;
   protected long dateCreated;
   protected long lastOnline;
   protected long cachedUntil;
   protected long autoSaveIn;
   protected long nextSyncIn;

   public AbstractUser(@NotNull P plugin, @NotNull UUID uuid, @NotNull String name, long dateCreated, long lastOnline) {
      this.plugin = plugin;
      this.uuid = uuid;
      this.name = name;
      this.setDateCreated(dateCreated);
      this.setLastOnline(lastOnline);
      this.setCachedUntil(-1L);
   }

   public void onLoad() {
   }

   public void onUnload() {
   }

   private long getTimestamp(double seconds) {
      return seconds < 0.0D ? -1L : System.currentTimeMillis() + (long)(1000.0D * seconds);
   }

   public boolean isCacheExpired() {
      return this.getCachedUntil() > 0L && System.currentTimeMillis() >= this.getCachedUntil();
   }

   public boolean isAutoSaveReady() {
      return this.getAutoSaveIn() > 0L && System.currentTimeMillis() >= this.getAutoSaveIn();
   }

   public boolean isSyncReady() {
      return this.getNextSyncIn() >= 0L && System.currentTimeMillis() >= this.getNextSyncIn();
   }

   public void cancelAutoSave() {
      this.setAutoSaveIn(-1.0D);
   }

   public void cancelSynchronization() {
      this.setNextSyncIn(-1);
   }

   public long getCachedUntil() {
      return this.cachedUntil;
   }

   public void setCachedUntil(long cachedUntil) {
      this.cachedUntil = cachedUntil;
   }

   public long getAutoSaveIn() {
      return this.autoSaveIn;
   }

   public void setAutoSaveIn(double seconds) {
      this.autoSaveIn = this.getTimestamp(seconds);
   }

   public long getNextSyncIn() {
      return this.nextSyncIn;
   }

   public void setNextSyncIn(int seconds) {
      this.nextSyncIn = this.getTimestamp((double)seconds);
   }

   @NotNull
   public final UUID getId() {
      return this.uuid;
   }

   @NotNull
   public final String getName() {
      return this.name;
   }

   public void setName(String name) {
      this.name = name;
   }

   public final long getDateCreated() {
      return this.dateCreated;
   }

   public final void setDateCreated(long dateCreated) {
      this.dateCreated = dateCreated;
   }

   public final long getLastOnline() {
      return this.lastOnline;
   }

   public final void setLastOnline(long lastOnline) {
      this.lastOnline = lastOnline;
   }

   public final boolean isOnline() {
      return this.getPlayer() != null;
   }

   @NotNull
   public final OfflinePlayer getOfflinePlayer() {
      return this.plugin.getServer().getOfflinePlayer(this.getId());
   }

   @Nullable
   public final Player getPlayer() {
      return this.plugin.getServer().getPlayer(this.getId());
   }

   public String toString() {
      String var10000 = String.valueOf(this.uuid);
      return "AbstractUser [uuid=" + var10000 + ", name=" + this.name + ", lastOnline=" + this.lastOnline + "]";
   }
}
