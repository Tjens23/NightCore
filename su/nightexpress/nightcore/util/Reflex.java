package su.nightexpress.nightcore.util;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import su.nightexpress.nightcore.core.CoreLogger;

public class Reflex {
   public static Class<?> getClass(@NotNull String path, @NotNull String name) {
      return getClass(path + "." + name);
   }

   public static Class<?> getInnerClass(@NotNull String path, @NotNull String name) {
      return getClass(path + "$" + name);
   }

   public static Class<?> getNMSClass(@NotNull String path, @NotNull String realName) {
      return getNMSClass(path, realName, (String)null);
   }

   public static Class<?> getNMSClass(@NotNull String path, @NotNull String realName, @Nullable String obfName) {
      Class<?> byRealName = getClass(path + "." + realName, false);
      if (byRealName != null) {
         return byRealName;
      } else {
         if (obfName != null) {
            Class<?> byObfName = getClass(path + "." + obfName, false);
            if (byObfName != null) {
               return byObfName;
            }
         }

         CoreLogger.warn("NMS class not found: " + path + "[" + realName + " / " + obfName + "]");
         return null;
      }
   }

   private static Class<?> getClass(@NotNull String path) {
      return getClass(path, true);
   }

   private static Class<?> getClass(@NotNull String path, boolean printError) {
      try {
         return Class.forName(path);
      } catch (ClassNotFoundException var3) {
         if (printError) {
            var3.printStackTrace();
         }

         return null;
      }
   }

   public static Constructor<?> getConstructor(@NotNull Class<?> source, Class<?>... types) {
      try {
         Constructor<?> constructor = source.getDeclaredConstructor(types);
         constructor.setAccessible(true);
         return constructor;
      } catch (ReflectiveOperationException var3) {
         var3.printStackTrace();
         return null;
      }
   }

   public static Object invokeConstructor(@NotNull Constructor<?> constructor, Object... obj) {
      try {
         return constructor.newInstance(obj);
      } catch (ReflectiveOperationException var3) {
         var3.printStackTrace();
         return null;
      }
   }

   @NotNull
   public static <T> List<T> getFields(@NotNull Class<?> source, @NotNull Class<T> type) {
      List<T> list = new ArrayList();
      Iterator var3 = getFields(source).iterator();

      while(var3.hasNext()) {
         Field field = (Field)var3.next();
         if (field.getDeclaringClass().equals(source) && Modifier.isStatic(field.getModifiers()) && Modifier.isFinal(field.getModifiers()) && type.isAssignableFrom(field.getType()) && field.trySetAccessible()) {
            try {
               list.add(type.cast(field.get((Object)null)));
            } catch (IllegalAccessException | IllegalArgumentException var6) {
               var6.printStackTrace();
            }
         }
      }

      return list;
   }

   @NotNull
   public static List<Field> getFields(@NotNull Class<?> source) {
      List<Field> result = new ArrayList();

      for(Class clazz = source; clazz != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
         if (!result.isEmpty()) {
            result.addAll(0, Arrays.asList(clazz.getDeclaredFields()));
         } else {
            Collections.addAll(result, clazz.getDeclaredFields());
         }
      }

      return result;
   }

   public static Field getField(@NotNull Class<?> source, @NotNull String name) {
      try {
         return source.getDeclaredField(name);
      } catch (NoSuchFieldException var4) {
         Class<?> superClass = source.getSuperclass();
         return superClass == null ? null : getField(superClass, name);
      }
   }

   public static Object getFieldValue(@NotNull Object source, @NotNull String name) {
      try {
         Class<?> clazz = source instanceof Class ? (Class)source : source.getClass();
         Field field = getField(clazz, name);
         if (field == null) {
            return null;
         } else {
            field.setAccessible(true);
            return field.get(source);
         }
      } catch (IllegalAccessException var4) {
         var4.printStackTrace();
         return null;
      }
   }

   public static boolean setFieldValue(@NotNull Object source, @NotNull String name, @Nullable Object value) {
      try {
         boolean isStatic = source instanceof Class;
         Class<?> clazz = isStatic ? (Class)source : source.getClass();
         Field field = getField(clazz, name);
         if (field == null) {
            return false;
         } else {
            field.setAccessible(true);
            field.set(isStatic ? null : source, value);
            return true;
         }
      } catch (IllegalAccessException var6) {
         var6.printStackTrace();
         return false;
      }
   }

   public static Method getMethod(@NotNull Class<?> source, @NotNull String name, @NotNull Class<?>... params) {
      try {
         return source.getDeclaredMethod(name, params);
      } catch (NoSuchMethodException var5) {
         Class<?> superClass = source.getSuperclass();
         return superClass == null ? null : getMethod(superClass, name);
      }
   }

   public static Object invokeMethod(@NotNull Method method, @Nullable Object by, @Nullable Object... param) {
      method.setAccessible(true);

      try {
         return method.invoke(by, param);
      } catch (IllegalArgumentException | InvocationTargetException | IllegalAccessException var4) {
         var4.printStackTrace();
         return null;
      }
   }
}
