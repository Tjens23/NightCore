package su.nightexpress.nightcore.database.sql;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.database.AbstractConnector;
import su.nightexpress.nightcore.database.sql.query.UpdateEntity;
import su.nightexpress.nightcore.database.sql.query.UpdateQuery;

/** @deprecated */
@Deprecated
public class SQLQueries {
   public static boolean hasTable(@NotNull AbstractConnector connector, @NotNull String table) {
      try {
         Connection connection = connector.getConnection();

         boolean var6;
         try {
            DatabaseMetaData metaData = connection.getMetaData();
            ResultSet tables = metaData.getTables((String)null, (String)null, table, (String[])null);
            boolean has = tables.next();
            tables.close();
            var6 = has;
         } catch (Throwable var8) {
            if (connection != null) {
               try {
                  connection.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }
            }

            throw var8;
         }

         if (connection != null) {
            connection.close();
         }

         return var6;
      } catch (SQLException var9) {
         var9.printStackTrace();
         return false;
      }
   }

   public static boolean hasColumn(@NotNull AbstractConnector connector, @NotNull String table, @NotNull SQLColumn column) {
      String sql = "SELECT * FROM " + table;
      String columnName = column.getName();

      try {
         Connection connection = connector.getConnection();

         boolean var11;
         label89: {
            boolean var17;
            try {
               label90: {
                  Statement statement;
                  label91: {
                     statement = connection.createStatement();

                     try {
                        ResultSet resultSet = statement.executeQuery(sql);
                        ResultSetMetaData metaData = resultSet.getMetaData();
                        int columns = metaData.getColumnCount();

                        for(int index = 1; index <= columns; ++index) {
                           if (columnName.equals(metaData.getColumnName(index))) {
                              var11 = true;
                              break label91;
                           }
                        }

                        var17 = false;
                     } catch (Throwable var14) {
                        if (statement != null) {
                           try {
                              statement.close();
                           } catch (Throwable var13) {
                              var14.addSuppressed(var13);
                           }
                        }

                        throw var14;
                     }

                     if (statement != null) {
                        statement.close();
                     }
                     break label90;
                  }

                  if (statement != null) {
                     statement.close();
                  }
                  break label89;
               }
            } catch (Throwable var15) {
               if (connection != null) {
                  try {
                     connection.close();
                  } catch (Throwable var12) {
                     var15.addSuppressed(var12);
                  }
               }

               throw var15;
            }

            if (connection != null) {
               connection.close();
            }

            return var17;
         }

         if (connection != null) {
            connection.close();
         }

         return var11;
      } catch (SQLException var16) {
         var16.printStackTrace();
         return false;
      }
   }

   public static void executeStatement(@NotNull AbstractConnector connector, @NotNull String sql) {
      executeStatement(connector, sql, Collections.emptySet());
   }

   public static void executeStatement(@NotNull AbstractConnector connector, @NotNull String sql, @NotNull Collection<String> values1) {
      executeStatement(connector, sql, values1, Collections.emptySet());
   }

   public static void executeStatement(@NotNull AbstractConnector connector, @NotNull String sql, @NotNull Collection<String> values1, @NotNull Collection<String> values2) {
      try {
         Connection connection = connector.getConnection();

         try {
            PreparedStatement statement = connection.prepareStatement(sql);

            try {
               int count = 1;
               Iterator var7 = values1.iterator();

               String columnValue;
               while(var7.hasNext()) {
                  columnValue = (String)var7.next();
                  statement.setString(count++, columnValue);
               }

               var7 = values2.iterator();

               while(var7.hasNext()) {
                  columnValue = (String)var7.next();
                  statement.setString(count++, columnValue);
               }

               statement.executeUpdate();
            } catch (Throwable var11) {
               if (statement != null) {
                  try {
                     statement.close();
                  } catch (Throwable var10) {
                     var11.addSuppressed(var10);
                  }
               }

               throw var11;
            }

            if (statement != null) {
               statement.close();
            }
         } catch (Throwable var12) {
            if (connection != null) {
               try {
                  connection.close();
               } catch (Throwable var9) {
                  var12.addSuppressed(var9);
               }
            }

            throw var12;
         }

         if (connection != null) {
            connection.close();
         }
      } catch (SQLException var13) {
         var13.printStackTrace();
      }

   }

   public static void executeUpdate(@NotNull AbstractConnector connector, @NotNull UpdateQuery query) {
      executeUpdates(connector, query);
   }

   public static void executeUpdates(@NotNull AbstractConnector connector, @NotNull UpdateQuery query) {
      if (!query.isEmpty()) {
         List<UpdateEntity> entities = query.getEntities();
         String sql = query.getSQL();

         try {
            Connection connection = connector.getConnection();

            try {
               PreparedStatement statement = connection.prepareStatement(sql);

               try {
                  int entityCount = 0;
                  Iterator var7 = entities.iterator();

                  while(var7.hasNext()) {
                     UpdateEntity entity = (UpdateEntity)var7.next();
                     int paramCount = 1;
                     Iterator var10 = entity.getValues().iterator();

                     String conditionValue;
                     while(var10.hasNext()) {
                        conditionValue = (String)var10.next();
                        statement.setString(paramCount++, conditionValue);
                     }

                     var10 = entity.getWheres().iterator();

                     while(var10.hasNext()) {
                        conditionValue = (String)var10.next();
                        statement.setString(paramCount++, conditionValue);
                     }

                     statement.addBatch();
                     ++entityCount;
                     if (entityCount % 500 == 0 || entityCount == entities.size()) {
                        statement.executeBatch();
                     }
                  }
               } catch (Throwable var14) {
                  if (statement != null) {
                     try {
                        statement.close();
                     } catch (Throwable var13) {
                        var14.addSuppressed(var13);
                     }
                  }

                  throw var14;
               }

               if (statement != null) {
                  statement.close();
               }
            } catch (Throwable var15) {
               if (connection != null) {
                  try {
                     connection.close();
                  } catch (Throwable var12) {
                     var15.addSuppressed(var12);
                  }
               }

               throw var15;
            }

            if (connection != null) {
               connection.close();
            }
         } catch (SQLException var16) {
            var16.printStackTrace();
         }

      }
   }

   @NotNull
   public static <T> List<T> executeQuery(@NotNull AbstractConnector connector, @NotNull String sql, @NotNull Collection<String> values, @NotNull Function<ResultSet, T> dataFunction, int amount) {
      ArrayList list = new ArrayList();

      try {
         Connection connection = connector.getConnection();

         try {
            PreparedStatement statement = connection.prepareStatement(sql);

            try {
               int count = 1;
               Iterator var9 = values.iterator();

               while(var9.hasNext()) {
                  String wValue = (String)var9.next();
                  statement.setString(count++, wValue);
               }

               ResultSet resultSet = statement.executeQuery();

               while(resultSet.next() && (amount < 0 || list.size() < amount)) {
                  list.add(dataFunction.apply(resultSet));
               }

               resultSet.close();
            } catch (Throwable var13) {
               if (statement != null) {
                  try {
                     statement.close();
                  } catch (Throwable var12) {
                     var13.addSuppressed(var12);
                  }
               }

               throw var13;
            }

            if (statement != null) {
               statement.close();
            }
         } catch (Throwable var14) {
            if (connection != null) {
               try {
                  connection.close();
               } catch (Throwable var11) {
                  var14.addSuppressed(var11);
               }
            }

            throw var14;
         }

         if (connection != null) {
            connection.close();
         }
      } catch (SQLException var15) {
         var15.printStackTrace();
      }

      list.removeIf(Objects::isNull);
      return list;
   }
}
