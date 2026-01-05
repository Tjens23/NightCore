package su.nightexpress.nightcore.util.random;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import org.jetbrains.annotations.NotNull;

public class Rnd {
   public static final MTRandom RANDOM = new MTRandom();

   public static float getChance() {
      return nextFloat() * 100.0F;
   }

   public static int get(int n) {
      return nextInt(n);
   }

   public static int get(int min, int max) {
      return min + (int)Math.floor(RANDOM.nextDouble() * (double)(max - min + 1));
   }

   public static double getDouble(double max) {
      return getDouble(0.0D, max);
   }

   public static double getDouble(double min, double max) {
      return min + (max - min) * RANDOM.nextDouble();
   }

   @NotNull
   public static <E> E get(@NotNull E[] list) {
      return list[get(list.length)];
   }

   public static int get(int[] list) {
      return list[get(list.length)];
   }

   @NotNull
   public static <E> E get(@NotNull List<E> list) {
      if (list.isEmpty()) {
         throw new NoSuchElementException("Empty list provided!");
      } else {
         return list.get(get(list.size()));
      }
   }

   @NotNull
   public static <E> E get(@NotNull Set<E> list) {
      return get((List)(new ArrayList(list)));
   }

   @NotNull
   public static <T> T getByWeight(@NotNull Map<T, Double> itemsMap) {
      List<WeightedItem<T>> items = new ArrayList();
      itemsMap.forEach((item, weight) -> {
         items.add(WeightedItem.of(item, weight));
      });
      return getByWeight((List)items);
   }

   @NotNull
   public static <T> T getByWeight(@NotNull List<WeightedItem<T>> items) {
      items.sort(Comparator.comparing(WeightedItem::getWeight));
      double totalWeight = items.stream().mapToDouble(WeightedItem::getWeight).sum();
      int index = 0;

      for(double roll = nextDouble() * totalWeight; index < items.size() - 1; ++index) {
         roll -= ((WeightedItem)items.get(index)).getWeight();
         if (roll <= 0.0D) {
            break;
         }
      }

      return ((WeightedItem)items.get(index)).getItem();
   }

   public static boolean chance(int chance) {
      return chance >= 1 && (chance > 99 || nextInt(99) + 1 <= chance);
   }

   public static boolean chance(double chance) {
      return nextDouble() <= chance / 100.0D;
   }

   public static int nextInt(int n) {
      return (int)Math.floor(RANDOM.nextDouble() * (double)n);
   }

   public static int nextInt() {
      return RANDOM.nextInt();
   }

   public static double nextDouble() {
      return RANDOM.nextDouble();
   }

   public static float nextFloat() {
      return RANDOM.nextFloat();
   }

   public static double nextGaussian() {
      return RANDOM.nextGaussian();
   }

   public static boolean nextBoolean() {
      return RANDOM.nextBoolean();
   }
}
