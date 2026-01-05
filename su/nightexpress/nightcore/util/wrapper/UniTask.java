package su.nightexpress.nightcore.util.wrapper;

import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.NightCorePlugin;

/** @deprecated */
@Deprecated
public class UniTask {
   private final NightCorePlugin plugin;
   private final Runnable runnable;
   private long interval;
   private boolean async;
   private int taskId;

   public UniTask(@NotNull NightCorePlugin plugin, @NotNull Runnable runnable) {
      this(plugin, runnable, 0L);
   }

   public UniTask(@NotNull NightCorePlugin plugin, @NotNull Runnable runnable, int interval) {
      this(plugin, runnable, interval, false);
   }

   public UniTask(@NotNull NightCorePlugin plugin, @NotNull Runnable runnable, int interval, boolean async) {
      this(plugin, runnable, (long)interval * 20L, async);
   }

   public UniTask(@NotNull NightCorePlugin plugin, @NotNull Runnable runnable, long interval) {
      this(plugin, runnable, interval, false);
   }

   public UniTask(@NotNull NightCorePlugin plugin, @NotNull Runnable runnable, long interval, boolean async) {
      this.plugin = plugin;
      this.runnable = runnable;
      this.interval = interval;
      this.async = async;
      this.taskId = -1;
   }

   /** @deprecated */
   @Deprecated
   public UniTask setSecondsInterval(int interval) {
      return this.setTicksInterval((long)interval * 20L);
   }

   /** @deprecated */
   @Deprecated
   public UniTask setTicksInterval(long interval) {
      this.interval = interval;
      return this;
   }

   /** @deprecated */
   @Deprecated
   public UniTask setAsync() {
      return this.setAsync(true);
   }

   /** @deprecated */
   @Deprecated
   public UniTask setAsync(boolean async) {
      this.async = async;
      return this;
   }

   public boolean isRunning() {
      return this.taskId >= 0 && this.plugin.getScheduler().isCurrentlyRunning(this.taskId);
   }

   public final void restart() {
      this.stop();
      this.start();
   }

   public UniTask start() {
      if (this.taskId < 0 && this.interval > 0L) {
         if (this.async) {
            this.taskId = this.plugin.getScheduler().runTaskTimerAsynchronously(this.plugin, this.runnable, 0L, this.interval).getTaskId();
         } else {
            this.taskId = this.plugin.getScheduler().runTaskTimer(this.plugin, this.runnable, 0L, this.interval).getTaskId();
         }

         return this;
      } else {
         return this;
      }
   }

   public boolean stop() {
      if (this.taskId < 0) {
         return false;
      } else {
         this.plugin.getServer().getScheduler().cancelTask(this.taskId);
         this.taskId = -1;
         return true;
      }
   }
}
