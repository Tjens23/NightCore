package su.nightexpress.nightcore.db;

import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.NightPlugin;
import su.nightexpress.nightcore.db.config.UserdataConfig;
import su.nightexpress.nightcore.db.listener.UserListener;
import su.nightexpress.nightcore.manager.AbstractManager;
import su.nightexpress.nightcore.util.Players;

public abstract class AbstractUserManager<P extends NightPlugin, U extends AbstractUser> extends AbstractManager<P> {
   private final UserdataConfig config;
   private final AbstractUserDataManager<P, U> dataManager;
   private final Map<UUID, U> loadedByIdMap;
   private final Map<String, U> loadedByNameMap;

   public AbstractUserManager(@NotNull P plugin, @NotNull AbstractUserDataManager<P, U> dataManager) {
      super(plugin);
      this.config = UserdataConfig.read(plugin);
      this.dataManager = dataManager;
      this.loadedByIdMap = new ConcurrentHashMap();
      this.loadedByNameMap = new ConcurrentHashMap();
   }

   protected void onLoad() {
      this.addListener(new UserListener((NightPlugin)this.plugin, this));
      this.addAsyncTask(this::saveScheduled, this.config.getSaveInterval());
      this.addAsyncTask(this::unloadExpired, this.config.getCacheCleanupInterval());
      ((NightPlugin)this.plugin).onPostLoad(this::loadOnline);
   }

   protected void onShutdown() {
      this.saveLoaded();
      this.loadedByIdMap.clear();
      this.loadedByNameMap.clear();
   }

   protected void onLoad(@NotNull U user) {
   }

   protected void onUnload(@NotNull U user) {
   }

   public void loadOnline() {
      Players.getOnline().forEach((player) -> {
         U user = this.getOrFetch(player.getUniqueId());
         if (user != null) {
            this.cachePermanent(user);
         }

      });
   }

   public void unloadExpired() {
      this.getLoaded().forEach((user) -> {
         if (user.isCacheExpired() && !user.isOnline()) {
            this.unload(user);
         }

      });
   }

   public final void handleJoin(@NotNull Player player) {
      U user = this.getLoaded(player);
      if (user != null) {
         this.cachePermanent(user);
      }
   }

   public final void handleQuit(@NotNull Player player) {
      U user = this.getLoaded(player.getUniqueId());
      if (user != null) {
         user.setName(player.getName());
         user.setLastOnline(System.currentTimeMillis());
         ((NightPlugin)this.plugin).runTaskAsync((task) -> {
            this.saveInDatabase(user);
         });
         this.cacheTemporary(user);
      }
   }

   public void saveScheduled() {
      Set<U> users = (Set)this.getLoaded().stream().filter(AbstractUser::isAutoSaveReady).collect(Collectors.toCollection(HashSet::new));
      if (!users.isEmpty()) {
         this.dataManager.saveUsers(users);
         users.forEach((user) -> {
            user.disableAutoSave();
            user.setAutoSyncIn(this.config.getSaveSyncPause());
         });
      }
   }

   public void saveLoaded() {
      this.dataManager.saveUsers(this.getLoaded());
   }

   public void save(@NotNull Player player) {
      U user = this.getLoaded(player.getUniqueId());
      if (user != null) {
         this.save(user);
      }
   }

   public void save(@NotNull U user) {
      user.setAutoSaveIn(this.config.getSaveDelay());
      user.disableAutoSync();
   }

   private void load(@NotNull U user) {
      user.onLoad();
      this.cacheTemporary(user);
      this.onLoad(user);
   }

   private void unload(@NotNull U user) {
      user.onUnload();
      this.onUnload(user);
      this.loadedByIdMap.remove(user.getId());
      this.loadedByNameMap.remove(user.getName().toLowerCase());
   }

   @NotNull
   public abstract U create(@NotNull UUID var1, @NotNull String var2);

   public void cacheTemporary(@NotNull U user) {
      user.setCacheFor(this.config.getCacheLifetime());
      this.cache(user);
   }

   public void cachePermanent(@NotNull U user) {
      user.setPermanentCache();
      this.cache(user);
   }

   private void cache(@NotNull U user) {
      this.loadedByIdMap.putIfAbsent(user.getId(), user);
      this.loadedByNameMap.putIfAbsent(user.getName().toLowerCase(), user);
   }

   public boolean isInDatabase(@NotNull String name) {
      return this.dataManager.isUserExists(name);
   }

   public boolean isInDatabase(@NotNull UUID uuid) {
      return this.dataManager.isUserExists(uuid);
   }

   public void addInDatabase(@NotNull U user) {
      this.dataManager.insertUser(user);
   }

   public void saveInDatabase(@NotNull U user) {
      this.dataManager.saveUser(user);
   }

   @Nullable
   public U getFromDatabase(@NotNull String name) {
      return this.dataManager.getUser(name);
   }

   @Nullable
   public U getFromDatabase(@NotNull UUID uuid) {
      return this.dataManager.getUser(uuid);
   }

   @NotNull
   public final U getOrFetch(@NotNull Player player) {
      UUID uuid = player.getUniqueId();
      U user = this.getLoaded(uuid);
      if (user != null) {
         return user;
      } else {
         if (Players.isReal(player)) {
            user = this.getOrFetch(uuid);
            if (user != null) {
               NightPlugin var10000 = (NightPlugin)this.plugin;
               String var10001 = String.valueOf(uuid);
               var10000.warn("Main thread user data load for '" + var10001 + "' aka '" + player.getName() + "'.");
               return user;
            }
         }

         return this.create(uuid, player.getName());
      }
   }

   @Nullable
   public final U getOrFetch(@NotNull String name) {
      U user = this.getLoaded(name);
      if (user != null) {
         return user;
      } else {
         user = this.getFromDatabase(name);
         if (user != null) {
            this.load(user);
         }

         return user;
      }
   }

   @Nullable
   public final U getOrFetch(@NotNull UUID uuid) {
      U user = this.getLoaded(uuid);
      if (user != null) {
         return user;
      } else {
         user = this.getFromDatabase(uuid);
         if (user != null) {
            this.load(user);
         }

         return user;
      }
   }

   public final CompletableFuture<U> getUserDataAsync(@NotNull String name) {
      return CompletableFuture.supplyAsync(() -> {
         return this.getOrFetch(name);
      });
   }

   public final CompletableFuture<U> getUserDataAsync(@NotNull UUID uuid) {
      return CompletableFuture.supplyAsync(() -> {
         return this.getOrFetch(uuid);
      });
   }

   public void manageUser(@NotNull String name, Consumer<U> consumer) {
      this.manageUser(() -> {
         return this.getLoaded(name);
      }, () -> {
         return this.getUserDataAsync(name);
      }, consumer);
   }

   public void manageUser(@NotNull UUID playerId, Consumer<U> consumer) {
      this.manageUser(() -> {
         return this.getLoaded(playerId);
      }, () -> {
         return this.getUserDataAsync(playerId);
      }, consumer);
   }

   public void manageUserSynchronized(@NotNull String name, Consumer<U> consumer) {
      this.manageUserSynchronized(() -> {
         return this.getLoaded(name);
      }, () -> {
         return this.getUserDataAsync(name);
      }, consumer);
   }

   public void manageUserSynchronized(@NotNull UUID playerId, Consumer<U> consumer) {
      this.manageUserSynchronized(() -> {
         return this.getLoaded(playerId);
      }, () -> {
         return this.getUserDataAsync(playerId);
      }, consumer);
   }

   private void manageUserSynchronized(@NotNull Supplier<U> loadedSupplier, @NotNull Supplier<CompletableFuture<U>> fetchSupplier, @NotNull Consumer<U> consumer) {
      this.manageUser(loadedSupplier, fetchSupplier, (user) -> {
         ((NightPlugin)this.plugin).runTask((task) -> {
            consumer.accept(user);
         });
      });
   }

   public void manageUser(@NotNull Player player, Consumer<U> consumer) {
      this.manageUser(player, consumer, false);
   }

   public void manageUserWithSave(@NotNull Player player, Consumer<U> consumer) {
      this.manageUser(player, consumer, true);
   }

   private void manageUser(@NotNull Player player, Consumer<U> consumer, boolean save) {
      U user = this.getLoaded(player);
      if (user != null) {
         consumer.accept(user);
         if (save) {
            this.save(user);
         }

      }
   }

   private void manageUser(@NotNull Supplier<U> loadedSupplier, @NotNull Supplier<CompletableFuture<U>> fetchSupplier, @NotNull Consumer<U> consumer) {
      U user = (AbstractUser)loadedSupplier.get();
      if (user != null) {
         consumer.accept(user);
      } else {
         ((CompletableFuture)fetchSupplier.get()).thenAccept(consumer);
      }

   }

   @NotNull
   public Set<U> getAll() {
      Set<U> users = this.getLoaded();
      Stream var10000 = this.dataManager.getUsers().stream().filter((user) -> {
         return !this.isLoaded(user.getId());
      });
      Objects.requireNonNull(users);
      var10000.forEach(users::add);
      return users;
   }

   @NotNull
   public Set<U> getLoaded() {
      return new HashSet(this.loadedByIdMap.values());
   }

   @NotNull
   public Map<UUID, U> getLoadedByIdMap() {
      return this.loadedByIdMap;
   }

   @NotNull
   public Map<String, U> getLoadedByNameMap() {
      return this.loadedByNameMap;
   }

   @Nullable
   public U getLoaded(@NotNull Player player) {
      return this.getLoaded(player.getUniqueId());
   }

   @Nullable
   public U getLoaded(@NotNull UUID uuid) {
      return (AbstractUser)this.loadedByIdMap.get(uuid);
   }

   @Nullable
   public U getLoaded(@NotNull String name) {
      return (AbstractUser)this.loadedByNameMap.get(name.toLowerCase());
   }

   public boolean isLoaded(@NotNull Player player) {
      return this.isLoaded(player.getUniqueId());
   }

   public boolean isLoaded(@NotNull UUID id) {
      return this.loadedByIdMap.containsKey(id);
   }

   public boolean isLoaded(@NotNull String name) {
      return this.loadedByNameMap.containsKey(name.toLowerCase());
   }
}
