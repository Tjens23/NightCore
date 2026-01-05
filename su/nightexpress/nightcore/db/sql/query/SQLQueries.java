package su.nightexpress.nightcore.db.sql.query;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import org.jetbrains.annotations.NotNull;
import su.nightexpress.nightcore.db.config.DatabaseType;
import su.nightexpress.nightcore.db.connection.AbstractConnector;
import su.nightexpress.nightcore.db.connection.impl.SQLiteConnector;
import su.nightexpress.nightcore.db.sql.column.Column;
import su.nightexpress.nightcore.db.sql.column.ColumnType;
import su.nightexpress.nightcore.db.sql.query.impl.SelectQuery;
import su.nightexpress.nightcore.db.sql.query.type.AbstractQuery;
import su.nightexpress.nightcore.db.sql.util.SQLUtils;
import su.nightexpress.nightcore.util.Lists;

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

   public static boolean hasColumn(@NotNull AbstractConnector connector, @NotNull String table, @NotNull Column column) {
      return hasColumn(connector, table, column.getName());
   }

   public static boolean hasColumn(@NotNull AbstractConnector connector, @NotNull String table, @NotNull String columnName) {
      String sql = "SELECT * FROM " + table;

      try {
         Connection connection = connector.getConnection();

         boolean var10;
         label89: {
            boolean var16;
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
                              var10 = true;
                              break label91;
                           }
                        }

                        var16 = false;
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
                     break label90;
                  }

                  if (statement != null) {
                     statement.close();
                  }
                  break label89;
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

            return var16;
         }

         if (connection != null) {
            connection.close();
         }

         return var10;
      } catch (SQLException var15) {
         var15.printStackTrace();
         return false;
      }
   }

   public static void addColumn(@NotNull AbstractConnector connector, @NotNull DatabaseType type, @NotNull String table, @NotNull Column column, @NotNull String defVal) {
      if (!hasColumn(connector, table, column)) {
         StringBuilder builder = (new StringBuilder()).append("ALTER TABLE ").append(table).append(" ADD ").append(column.getName()).append(" ").append(column.formatType(type));
         if (connector instanceof SQLiteConnector || column.getType() != ColumnType.STRING) {
            builder.append(" DEFAULT ").append("'").append(defVal).append("'");
         }

         executeSimpleQuery(connector, builder.toString());
      }
   }

   public static void renameColumn(@NotNull AbstractConnector connector, @NotNull String table, @NotNull Column column, @NotNull String toName) {
      renameColumn(connector, table, column.getName(), toName);
   }

   public static void renameColumn(@NotNull AbstractConnector connector, @NotNull String table, @NotNull String columnName, @NotNull String toName) {
      if (hasColumn(connector, table, columnName)) {
         String sql = "ALTER TABLE " + table + " RENAME COLUMN " + columnName + " TO " + toName;
         executeSimpleQuery(connector, sql);
      }
   }

   public static void dropColumn(@NotNull AbstractConnector connector, @NotNull String table, @NotNull Column column) {
      dropColumn(connector, table, column.getName());
   }

   public static void dropColumn(@NotNull AbstractConnector connector, @NotNull String table, @NotNull String columnName) {
      if (hasColumn(connector, table, columnName)) {
         String sql = "ALTER TABLE " + table + " DROP COLUMN " + columnName;
         executeSimpleQuery(connector, sql);
      }
   }

   public static void createTable(@NotNull AbstractConnector connector, @NotNull DatabaseType type, @NotNull String table, @NotNull List<Column> columns) {
      if (!columns.isEmpty()) {
         StringBuilder idBuilder = (new StringBuilder(SQLUtils.escape("id"))).append(" ").append(ColumnType.INTEGER.build(type, 11));
         if (type == DatabaseType.SQLITE) {
            idBuilder.append(" PRIMARY KEY AUTOINCREMENT");
         } else {
            idBuilder.append(" PRIMARY KEY AUTO_INCREMENT");
         }

         String columnNames = (String)columns.stream().map((column) -> {
            String var10000 = column.getNameEscaped();
            return var10000 + " " + column.formatType(type);
         }).collect(Collectors.joining(", "));
         String var10000 = String.valueOf(idBuilder);
         String allColumns = var10000 + ", " + columnNames;
         String sql = "CREATE TABLE IF NOT EXISTS " + table + "(" + allColumns + ");";
         executeSimpleQuery(connector, sql);
      }
   }

   public static void renameTable(@NotNull AbstractConnector connector, @NotNull DatabaseType type, @NotNull String table, @NotNull String toName) {
      if (hasTable(connector, table)) {
         StringBuilder sql = new StringBuilder();
         if (type == DatabaseType.MYSQL) {
            sql.append("RENAME TABLE ").append(table).append(" TO ").append(toName).append(";");
         } else {
            sql.append("ALTER TABLE ").append(table).append(" RENAME TO ").append(toName);
         }

         executeSimpleQuery(connector, sql.toString());
      }
   }

   public static void executeSimpleQuery(@NotNull AbstractConnector connector, @NotNull String sql) {
      try {
         Connection connection = connector.getConnection();

         try {
            PreparedStatement statement = connection.prepareStatement(sql);

            try {
               statement.executeUpdate();
            } catch (Throwable var8) {
               if (statement != null) {
                  try {
                     statement.close();
                  } catch (Throwable var7) {
                     var8.addSuppressed(var7);
                  }
               }

               throw var8;
            }

            if (statement != null) {
               statement.close();
            }
         } catch (Throwable var9) {
            if (connection != null) {
               try {
                  connection.close();
               } catch (Throwable var6) {
                  var9.addSuppressed(var6);
               }
            }

            throw var9;
         }

         if (connection != null) {
            connection.close();
         }
      } catch (SQLException var10) {
         var10.printStackTrace();
      }

   }

   public static <T> void executeQuery(@NotNull AbstractConnector connector, @NotNull String table, @NotNull AbstractQuery<T> query, @NotNull T entity) {
      executeQuery(connector, table, query, (Collection)Lists.newList(entity));
   }

   public static <T> void executeQuery(@NotNull AbstractConnector connector, @NotNull String table, @NotNull AbstractQuery<T> query, @NotNull Collection<T> entities) {
      if (!query.isEmpty()) {
         String sql = query.createSQL(table);

         try {
            Connection connection = connector.getConnection();

            try {
               PreparedStatement statement = connection.prepareStatement(sql);

               try {
                  int entityCount = 0;
                  Iterator var8 = entities.iterator();

                  label58:
                  while(true) {
                     do {
                        if (!var8.hasNext()) {
                           break label58;
                        }

                        T entity = var8.next();
                        query.onExecute(statement, entity);
                        statement.addBatch();
                        ++entityCount;
                     } while(entityCount % 500 != 0 && entityCount != entities.size());

                     statement.executeBatch();
                  }
               } catch (Throwable var12) {
                  if (statement != null) {
                     try {
                        statement.close();
                     } catch (Throwable var11) {
                        var12.addSuppressed(var11);
                     }
                  }

                  throw var12;
               }

               if (statement != null) {
                  statement.close();
               }
            } catch (Throwable var13) {
               if (connection != null) {
                  try {
                     connection.close();
                  } catch (Throwable var10) {
                     var13.addSuppressed(var10);
                  }
               }

               throw var13;
            }

            if (connection != null) {
               connection.close();
            }
         } catch (SQLException var14) {
            var14.printStackTrace();
         }

      }
   }

   @NotNull
   public static <T> List<T> executeSelect(@NotNull AbstractConnector connector, @NotNull String table, @NotNull SelectQuery<T> query) {
      ArrayList<T> list = new ArrayList();
      if (query.isEmpty()) {
         return list;
      } else {
         String sql = query.createSQL(table);

         try {
            Connection connection = connector.getConnection();

            try {
               PreparedStatement statement = connection.prepareStatement(sql);

               try {
                  query.onExecute(statement, list);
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

         return list;
      }
   }
}
