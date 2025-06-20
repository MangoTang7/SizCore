package vip.mango2.mangocore.Utils;

import com.alibaba.druid.pool.DruidDataSource;
import org.bukkit.plugin.Plugin;
import org.jdbi.v3.core.HandleCallback;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.statement.PreparedBatch;

import vip.mango2.mangocore.Entity.DataBaseConfig;

import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.stream.Collectors;


public class DataBaseUtils {

    private DruidDataSource druidDataSource;
    private Jdbi jdbi;
    private final Plugin plugin;

    public DataBaseUtils(Plugin plugin, DataBaseConfig dataBaseConfig){
        this(plugin, dataBaseConfig, "database.log");
    }

    public DataBaseUtils(Plugin plugin, DataBaseConfig dataBaseConfig, String logFileName) {

        this.plugin = plugin;

        try {
            druidDataSource = new DruidDataSource();
            druidDataSource.setDriverClassName("com.mysql.jdbc.Driver"); // 使用 MySQL 的新驱动类
            druidDataSource.setUrl("jdbc:mysql://" + dataBaseConfig.getConnect()
                    + ":" + dataBaseConfig.getPort()
                    + "/" + dataBaseConfig.getDataBase()
                    + "?useSSL=false&allowPublicKeyRetrieval=true");
            druidDataSource.setUsername(dataBaseConfig.getUser());
            druidDataSource.setPassword(dataBaseConfig.getPassword());

            // 设置 Druid配置
            druidDataSource.setInitialSize(1); // 设置初始连接数
            druidDataSource.setMinIdle(5); // 设置最小空闲连接数
            druidDataSource.setMaxActive(20); // 设置最大连接数
            druidDataSource.setMaxWait(15000); // 设置获取连接的最大等待时间
            druidDataSource.setTimeBetweenConnectErrorMillis(30000); // 设置连接失败后重试的时间间隔
            jdbi = Jdbi.create(druidDataSource);
        }
        catch (Exception e) {
            MessageUtils.consoleMessage("数据库连接失败");
            e.printStackTrace();
        }
    }


    public void close() {
        if (druidDataSource != null) {
            druidDataSource.close();
            MessageUtils.consoleMessage("数据连接池已关闭");
        }
    }

    /**
     * 插入数据失败
     * @param tableName 报名
     * @param obj 对象
     * @return 结果
     */
    public <T> int insert(String tableName, T obj, List<String> columns) {
        StringBuilder sql = new StringBuilder("INSERT INTO ").append(tableName).append(" (");
        String fields = columns != null && !columns.isEmpty()
                ? String.join(", ", columns)
                : JdbiUtils.getFieldName(obj);

        String placeholders = columns != null && !columns.isEmpty()
                ? columns.stream()
                    .map(c->":" + c)
                    .collect(Collectors.joining(","))
                : JdbiUtils.getPlaceholders(obj);

        sql.append(fields).append(") VALUES (").append(placeholders).append(")");
        try {
            plugin.getLogger().log(Level.FINE,"执行插入SQL: [ " + sql + " ]");
            //MessageUtils.consoleMessage("执行插入SQL: [ " + sql + " ]");
            return jdbi.withHandle(handle ->
                    handle.createUpdate(sql.toString())
                            .bindBean(obj)
                            .execute()
            );
        } catch (Exception e) {
            MessageUtils.consoleMessage("插入数据失败");
            e.printStackTrace();
            return 0;
        }
    }



    /**
     * 插入数据并获取返回的主键ID
     * @param tableName 物品名
     * @param obj
     * @param columns
     * @return
     * @param <T>
     */
    public <T> long insertAndReturn(String tableName, T obj, List<String> columns) {
        StringBuilder sql = new StringBuilder("INSERT INTO ").append(tableName).append(" (");
        String fields = columns != null && !columns.isEmpty()
                ? String.join(", ", columns)
                : JdbiUtils.getFieldName(obj);

        String placeholders = columns != null && !columns.isEmpty()
                ? columns.stream()
                .map(c->":" + c)
                .collect(Collectors.joining(","))
                : JdbiUtils.getPlaceholders(obj);

        sql.append(fields).append(") VALUES (").append(placeholders).append(")");
        try {
            plugin.getLogger().log(Level.FINE,"执行插入SQL: [ " + sql + " ]");
            //MessageUtils.consoleMessage("执行插入SQL: [ " + sql + " ]");
            return jdbi.withHandle(handle ->
                    handle.createUpdate(sql.toString())
                            .bindBean(obj)
                            .executeAndReturnGeneratedKeys("id")
                            .mapTo(Long.class)
                            .one()
            );
        } catch (Exception e) {
            MessageUtils.consoleMessage("插入数据失败");
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 插入数据
     * @param tableName 表明
     * @param obj 对象
     * @return 结果
     */
    public <T> int insert(String tableName, T obj) {
        return insert(tableName, obj, null);
    }

    public  <T> int insertBatch(String tableName, List<T> objs, List<String> columns) {
        if (objs == null || objs.isEmpty()) return 0;

        List<String> cols = (columns != null && !columns.isEmpty())
                ? columns
                : JdbiUtils.getFieldNames(objs.get(0));
        String fieldList = String.join(", ", cols);
        
        // 构建正确的批量插入SQL - 使用命名参数
        String placeholders = cols.stream()
                .map(c -> ":" + c)
                .collect(Collectors.joining(", "));
        
        String sql = "INSERT INTO " + tableName 
                + " (" + fieldList + ") VALUES (" + placeholders + ")";

        System.out.println("执行的批量插入SQL: " + sql);

        try {
            // 使用JDBI的PreparedBatch功能进行真正的批量插入
            return jdbi.withHandle(handle -> {
                PreparedBatch batch = handle.prepareBatch(sql);
                
                // 为每个对象添加一批参数
                for (T obj : objs) {
                    PreparedBatch singleBatch = batch;
                    for (String col : cols) {
                        Object value = JdbiUtils.getFieldValue(obj, col);
                        singleBatch = singleBatch.bind(col, value);
                    }
                    singleBatch.add();
                }
                
                // 执行批量插入并返回总影响行数
                int[] results = batch.execute();
                return Arrays.stream(results).sum();
            });
        } catch (Exception e) {
            MessageUtils.consoleMessage("批量插入数据失败: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }


    /**
     * 更新数据
     * @param tableName 表明
     * @param obj 对象
     * @param condition 条件
     * @return 结果
     */
    public <T> int update(String tableName, T obj, List<String> columns, String condition) {
        StringBuilder sql = new StringBuilder("UPDATE ").append(tableName).append(" SET ");
        String setClause = columns != null && !columns.isEmpty()
                ? String.join(", ", columns.stream().map(c -> c + " = :" + c).toArray(String[]::new))
                : JdbiUtils.getUpdateSetClause(obj);
        sql.append(setClause);
        if (condition != null && !condition.isEmpty()) {
            sql.append(" WHERE ").append(condition);
        }
        try {
            plugin.getLogger().log(Level.FINE,"执行更新SQL: [ " + sql + " ]");
            //MessageUtils.consoleMessage("执行更新SQL: [ " + sql + " ]");
            return jdbi.withHandle(handle ->
                    handle.createUpdate(sql.toString())
                            .bindBean(obj)
                            .execute()
            );
        } catch (Exception e) {
            MessageUtils.consoleMessage("更新数据失败");
            e.printStackTrace();
            return 0;
        }
    }

    public <T> int update(String tableName, T obj) {
        return update(tableName, obj, null, null);
    }

    public <T> int update(String tableName, T obj, String condition) {
        return update(tableName, obj, null, condition);
    }

    /**
     * 删除数据
     * @param tableName 表名
     * @param condition 条件
     * @return 结果
     */
    public int delete(String tableName, String condition) {
        String sql = "DELETE FROM " + tableName + " WHERE " + condition;

        try {
            //plugin.getLogger().log(Level.FINE,"执行删除SQL: [ " + sql + " ]");
            return jdbi.withHandle(handle ->
                    handle.createUpdate(sql)
                            .execute()
            );
        } catch (Exception e) {
            MessageUtils.consoleMessage("更新数据失败");
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 查询数据条数
     * @param tableName 表名
     * @param condition 条件
     * @return 结果
     */
    public int selectCount(String tableName, String condition) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM ").append(tableName);
        if (condition != null && !condition.isEmpty()) {
            sql.append(" WHERE ").append(condition);
        }
        try {
            plugin.getLogger().log(Level.FINE,"执行查询SQL: [ " + sql + " ]");
            return jdbi.withHandle(handle ->
                    handle.createQuery(sql.toString())
                            .mapTo(int.class)
                            .findFirst()
                            .orElse(0)
            );
        } catch (Exception e) {
            MessageUtils.consoleMessage("查询数据失败");
            e.printStackTrace();
            return 0;
        }
    }

    public int selectCount(String tableName) {
        return selectCount(tableName, null);
    }


    /**
     * 查询数据
     * @param tableName 表格名
     * @param columns 列名
     * @param condition 条件
     * @param orderBy 排序
     * @param limit 限制条数
     * @param tClass 序列化对象
     * @return 结果
     * @param <T>
     */
    public <T> List<T> select(String tableName, String columns, String condition,
                              String orderBy, Integer limit, Class<T> tClass) {

        /*
        List<Map<String, Object>> columnDetails = jdbi.withHandle(handle ->
                handle.createQuery("SHOW FULL COLUMNS FROM mango_item")
                        .mapToMap()
                        .list()
        );
        columnDetails.forEach(System.out::println);

        String str = jdbi.withHandle(handle ->
                {
                    try {
                        return handle.getConnection().getMetaData().getURL();
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }

                }
        );
        System.out.println(str);
         */
        StringBuilder sql = new StringBuilder("SELECT ");
        sql.append((columns != null && !columns.isEmpty()) ? columns : "*");
        sql.append(" FROM ").append(tableName);
        if (condition != null && !condition.isEmpty()) {
            sql.append(" WHERE ").append(condition);
        }

        if (orderBy != null && !orderBy.isEmpty()) {
            sql.append(" ORDER BY ").append(orderBy);
        }

        if (limit != null) {
            sql.append(" LIMIT ").append(limit);
        }

        // 执行查询并映射结果
        try {
            plugin.getLogger().log(Level.FINE,"执行查询SQL: [ " + sql + " ]");
            //MessageUtils.consoleMessage("执行查询SQL: [ " + sql + " ]");
            return jdbi.withHandle(handle ->
                    handle.createQuery(sql.toString())
                            .mapToBean(tClass)
                            .list()
            );
        } catch (Exception e) {
            MessageUtils.consoleMessage("查询数据失败");
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 执行更新类SQL并返回影响行数
     * @param sql SQL语句
     * @return 影响行数
     */
    public int updateBySQL(String sql) {
        try {
            plugin.getLogger().log(Level.FINE, "执行更新SQL: [ " + sql + " ]");
            return jdbi.withHandle(handle ->
                    handle.createUpdate(sql)
                            .execute());
        } catch (Exception e) {
            MessageUtils.consoleMessage("更新数据失败");
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 执行SQL并返回查询结果
     * @param sql SQL语句
     * @param tClass 泛型对象
     * @return 泛型对象列表
     * @param <T> 泛型
     */
    public <T> List<T> selectBySQL(String sql, Class<T> tClass) {
        try {
            plugin.getLogger().log(Level.FINE, "执行查询SQL: [ " + sql + " ]");
            /**
            List<Map<String, Object>> columnDetails = jdbi.withHandle(handle ->
                    handle.createQuery("SHOW FULL COLUMNS FROM mango_item")
                            .mapToMap()
                            .list()
            );
            columnDetails.forEach(System.out::println);
            */
            return jdbi.withHandle(handle -> handle.createQuery(sql)
                    .mapToBean(tClass)
                    .list());
        } catch (Exception e) {
            MessageUtils.consoleMessage("查询数据失败");
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 执行SQL并返回数量
     * @param sql SQL语句
     * @return 结果数量
     */
    public int selectCountBySQL(String sql) {
        try {
            plugin.getLogger().log(Level.FINE, "执行查询SQL: [ " + sql + " ]");
            return jdbi.withHandle(handle ->
                    handle.createQuery(sql)
                            .mapTo(int.class)
                            .findFirst()
                            .orElse(0)
            );
        } catch (Exception e) {
            MessageUtils.consoleMessage("查询数据失败");
            e.printStackTrace();
            return 0;
        }
    }

    public <T> List<T> select(String tableName, Class<T> tClass) {
        return select(tableName, null, null, null, null, tClass);
    }

    public <T> List<T> select(String tableName, String condition, Class<T> tClass) {
        return select(tableName, null, condition, null, null, tClass);
    }

    public <T> List<T> select(String tableName, String columns, String condition, Class<T> tClass) {
        return select(tableName, columns, condition, null, null, tClass);
    }


    /**
     * 在事务中执行代码块
     * @param callback
     * @return
     * @param <R>
     */
    public <R> R executeInTransaction(HandleCallback<R, RuntimeException> callback) {
        return jdbi.inTransaction(callback);
    }

}
