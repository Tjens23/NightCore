package su.nightexpress.nightcore.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Lists {
   /** @deprecated */
   @Deprecated
   @NotNull
   public static List<String> worldNames() {
      return BukkitThing.worldNames();
   }

   public static int indexOf(Object[] array, @NotNull Object objectToFind) {
      return indexOf(array, objectToFind, 0);
   }

   public static int indexOf(Object[] array, @NotNull Object objectToFind, int startIndex) {
      if (array != null && array.length != 0) {
         if (!array.getClass().getComponentType().isInstance(objectToFind)) {
            return -1;
         } else {
            if (startIndex < 0) {
               startIndex = 0;
            }

            for(int index = startIndex; index < array.length; ++index) {
               if (objectToFind.equals(array[index])) {
                  return index;
               }
            }

            return -1;
         }
      } else {
         return -1;
      }
   }

   public static boolean contains(Object[] array, Object objectToFind) {
      return indexOf(array, objectToFind) != -1;
   }

   public static int indexOf(int[] array, int valueToFind) {
      return indexOf(array, valueToFind, 0);
   }

   public static int indexOf(int[] array, int valueToFind, int startIndex) {
      if (array != null && array.length != 0) {
         if (startIndex < 0) {
            startIndex = 0;
         }

         for(int index = startIndex; index < array.length; ++index) {
            if (valueToFind == array[index]) {
               return index;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static boolean contains(int[] array, int valueToFind) {
      return indexOf(array, valueToFind) != -1;
   }

   @NotNull
   public static <T, R> Set<R> modify(@NotNull Set<T> set, @NotNull Function<T, R> function) {
      return (Set)set.stream().map(function).collect(Collectors.toCollection(HashSet::new));
   }

   @NotNull
   public static <T, R> List<R> modify(@NotNull List<T> set, @NotNull Function<T, R> function) {
      return (List)set.stream().map(function).collect(Collectors.toCollection(ArrayList::new));
   }

   @NotNull
   public static <T> List<List<T>> split(@NotNull List<T> list, int targetSize) {
      List<List<T>> lists = new ArrayList();
      if (targetSize <= 0) {
         return lists;
      } else {
         for(int index = 0; index < list.size(); index += targetSize) {
            lists.add(list.subList(index, Math.min(index + targetSize, list.size())));
         }

         return lists;
      }
   }

   @NotNull
   public static List<String> replace(@NotNull List<String> origin, @NotNull String var, String... with) {
      return replace(origin, var, Arrays.asList(with));
   }

   @NotNull
   public static List<String> replace(@NotNull List<String> origin, @NotNull String var, @NotNull List<String> with) {
      List<String> replaced = new ArrayList();
      Iterator var4 = origin.iterator();

      while(var4.hasNext()) {
         String line = (String)var4.next();
         if (line.equalsIgnoreCase(var)) {
            replaced.addAll(with);
         } else {
            replaced.add(line);
         }
      }

      return replaced;
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static List<String> stripEmpty(@NotNull List<String> original) {
      List<String> stripped = new ArrayList();

      for(int index = 0; index < original.size(); ++index) {
         String line = (String)original.get(index);
         if (line.isEmpty()) {
            String last = stripped.isEmpty() ? null : (String)stripped.get(stripped.size() - 1);
            if (last == null || last.isEmpty() || index == original.size() - 1) {
               continue;
            }
         }

         stripped.add(line);
      }

      return stripped;
   }

   @NotNull
   public static List<String> getSequentialMatches(@NotNull List<String> results, @NotNull String input) {
      if (input.isBlank()) {
         return results;
      } else {
         char[] inputChars = input.toCharArray();
         List<String> goods = new ArrayList();
         Iterator var4 = results.iterator();

         while(true) {
            label39:
            while(true) {
               String resultItem;
               int itemLength;
               do {
                  if (!var4.hasNext()) {
                     return goods;
                  }

                  resultItem = (String)var4.next();
                  itemLength = resultItem.length();
               } while(input.length() > itemLength);

               int lastIndex = -1;
               char[] var8 = inputChars;
               int var9 = inputChars.length;

               for(int var10 = 0; var10 < var9; ++var10) {
                  char letter = var8[var10];
                  int nextIndex = lastIndex;
                  if (lastIndex < 0) {
                     nextIndex = 0;
                  } else if (lastIndex < itemLength - 1) {
                     nextIndex = lastIndex + 1;
                  }

                  letter = Character.toLowerCase(letter);
                  int index = resultItem.toLowerCase().indexOf(letter, nextIndex);
                  if (index <= lastIndex) {
                     continue label39;
                  }

                  lastIndex = index;
               }

               goods.add(resultItem);
            }
         }
      }
   }

   @NotNull
   public static <K, V extends Comparable<? super V>> Map<K, V> sortAscent(@NotNull Map<K, V> map) {
      return sort(map, Entry.comparingByValue());
   }

   @NotNull
   public static <K, V extends Comparable<? super V>> Map<K, V> sortDescent(@NotNull Map<K, V> map) {
      return sort(map, Collections.reverseOrder(Entry.comparingByValue()));
   }

   @SafeVarargs
   @NotNull
   public static <T> List<T> newList(T... values) {
      List<T> list = new ArrayList();
      Collections.addAll(list, values);
      return list;
   }

   @SafeVarargs
   @NotNull
   public static <T> Set<T> newSet(T... values) {
      Set<T> list = new HashSet();
      Collections.addAll(list, values);
      return list;
   }

   @NotNull
   public static <K, V extends Comparable<? super V>> Map<K, V> sort(@NotNull Map<K, V> map, @NotNull Comparator<Entry<K, V>> comparator) {
      return (Map)(new LinkedList(map.entrySet())).stream().sorted(comparator).collect(Collectors.toMap(Entry::getKey, Entry::getValue, (old, nev) -> {
         return nev;
      }, LinkedHashMap::new));
   }

   @NotNull
   public static List<String> getEnums(@NotNull Class<? extends Enum<?>> clazz) {
      return new ArrayList(Stream.of((Enum[])clazz.getEnumConstants()).map(Object::toString).toList());
   }

   /** @deprecated */
   @Deprecated
   @NotNull
   public static String getEnums(@NotNull Class<? extends Enum<?>> clazz, @NotNull String delimiter) {
      return StringUtil.inlineEnum(clazz, delimiter);
   }

   @NotNull
   public static <T extends Enum<T>> T next(@NotNull Enum<T> numeration) {
      return shifted(numeration, 1);
   }

   @NotNull
   public static <T extends Enum<T>> T next(@NotNull Enum<T> numeration, @NotNull Predicate<T> predicate) {
      return shifted(numeration, 1, predicate);
   }

   @NotNull
   public static <T extends Enum<T>> T previous(@NotNull Enum<T> numeration) {
      return shifted(numeration, -1);
   }

   @NotNull
   public static <T extends Enum<T>> T previous(@NotNull Enum<T> numeration, @NotNull Predicate<T> predicate) {
      return shifted(numeration, -1, predicate);
   }

   @NotNull
   public static <T extends Enum<T>> T shifted(@NotNull Enum<T> numeration, int shift) {
      return shifted(numeration, shift, (Predicate)null);
   }

   @NotNull
   private static <T extends Enum<T>> T shifted(@NotNull Enum<T> numeration, int shift, @Nullable Predicate<T> predicate) {
      T[] values = (Enum[])numeration.getDeclaringClass().getEnumConstants();
      return shifted(values, numeration, shift, predicate);
   }

   @NotNull
   private static <T extends Enum<T>> T shifted(T[] values, @NotNull Enum<T> origin, int shift, @Nullable Predicate<T> predicate) {
      if (predicate != null) {
         T source = (Enum)origin.getDeclaringClass().cast(origin);
         List<T> filtered = new ArrayList(Arrays.asList(values));
         filtered.removeIf((num) -> {
            return !predicate.test(num) && num != source;
         });
         int currentIndex = filtered.indexOf(source);
         return currentIndex < 0 | filtered.isEmpty() ? source : (Enum)shifted((List)filtered, currentIndex, shift);
      } else {
         return (Enum)shifted((Object[])values, origin.ordinal(), shift);
      }
   }

   @NotNull
   public static <T> T shifted(T[] values, int currentIndex, int shift) {
      int index = currentIndex + shift;
      return values[index < values.length && index >= 0 ? index : 0];
   }

   @NotNull
   public static <T> T shifted(@NotNull List<T> values, int currentIndex, int shift) {
      int index = currentIndex + shift;
      return index < 0 ? values.get(values.size() - 1) : values.get(index >= values.size() ? 0 : index);
   }
}
