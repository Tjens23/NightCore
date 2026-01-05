package su.nightexpress.nightcore.util;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FileUtil {
   public static void copy(@NotNull InputStream inputStream, @NotNull File file) {
      try {
         FileOutputStream outputStream = new FileOutputStream(file);
         byte[] array = new byte[1024];

         int read;
         while((read = inputStream.read(array)) > 0) {
            outputStream.write(array, 0, read);
         }

         outputStream.close();
         inputStream.close();
      } catch (IOException var5) {
         var5.printStackTrace();
      }

   }

   public static boolean create(@NotNull File file) {
      if (file.exists()) {
         return false;
      } else {
         File parent = file.getParentFile();
         if (parent == null) {
            return false;
         } else {
            parent.mkdirs();

            try {
               return file.createNewFile();
            } catch (IOException var3) {
               var3.printStackTrace();
               return false;
            }
         }
      }
   }

   @NotNull
   public static List<File> getConfigFiles(@NotNull String path) {
      return getConfigFiles(path, false);
   }

   @NotNull
   public static List<File> getConfigFiles(@NotNull String path, boolean deep) {
      return getFiles(path, ".yml", deep);
   }

   @NotNull
   public static List<File> getFiles(@NotNull String path) {
      return getFiles(path, false);
   }

   @NotNull
   public static List<File> getFiles(@NotNull String path, boolean deep) {
      return getFiles(path, (String)null, deep);
   }

   @NotNull
   public static List<File> getFiles(@NotNull String path, @Nullable String extension, boolean deep) {
      List<File> files = new ArrayList();
      File folder = new File(path);
      File[] listOfFiles = folder.listFiles();
      if (listOfFiles == null) {
         return files;
      } else {
         File[] var6 = listOfFiles;
         int var7 = listOfFiles.length;

         for(int var8 = 0; var8 < var7; ++var8) {
            File file = var6[var8];
            if (file.isFile()) {
               if (extension == null || file.getName().endsWith(extension)) {
                  files.add(file);
               }
            } else if (file.isDirectory() && deep) {
               files.addAll(getFiles(file.getPath(), true));
            }
         }

         return files;
      }
   }

   @NotNull
   public static List<File> getFolders(@NotNull String path) {
      File folder = new File(path);
      File[] listOfFiles = folder.listFiles();
      return listOfFiles == null ? Collections.emptyList() : Stream.of(listOfFiles).filter(File::isDirectory).toList();
   }

   public static boolean deleteRecursive(@NotNull String path) {
      return deleteRecursive(new File(path));
   }

   public static boolean deleteRecursive(@NotNull File dir) {
      if (!dir.exists()) {
         return false;
      } else {
         File[] inside = dir.listFiles();
         if (inside != null) {
            File[] var2 = inside;
            int var3 = inside.length;

            for(int var4 = 0; var4 < var3; ++var4) {
               File file = var2[var4];
               deleteRecursive(file);
            }
         }

         return dir.delete();
      }
   }

   public static void extractResources(@NotNull File pluginFile, @NotNull String fromPath, @NotNull File destination) {
      if (destination.exists() || destination.mkdirs()) {
         try {
            JarFile jar = new JarFile(pluginFile);
            Enumeration entries = jar.entries();

            while(true) {
               JarEntry entry;
               File file;
               do {
                  String path;
                  do {
                     do {
                        if (!entries.hasMoreElements()) {
                           jar.close();
                           return;
                        }

                        entry = (JarEntry)entries.nextElement();
                        path = entry.getName();
                     } while(entry.isDirectory());
                  } while(!path.startsWith(fromPath));

                  file = new File(destination, path.replaceFirst(fromPath, ""));
               } while(file.exists());

               create(file);
               InputStream inputStream = jar.getInputStream(entry);
               FileOutputStream outputStream = new FileOutputStream(file);

               while(inputStream.available() > 0) {
                  outputStream.write(inputStream.read());
               }

               outputStream.close();
               inputStream.close();
            }
         } catch (IOException var10) {
            var10.printStackTrace();
         }
      }
   }
}
