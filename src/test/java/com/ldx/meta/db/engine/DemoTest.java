package com.ldx.meta.db.engine;

import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.change.ColumnConfig;
import liquibase.change.core.CreateTableChange;
import liquibase.changelog.ChangeSet;
import liquibase.changelog.DatabaseChangeLog;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.exception.DatabaseException;
import liquibase.exception.LiquibaseException;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * demo
 *
 * @author ludangxin
 * @since 2025/11/6
 */
public class DemoTest {
    @Test
    public void test() throws SQLException, LiquibaseException {
        DatabaseChangeLog changeLog = new DatabaseChangeLog();
        changeLog.setLogicalFilePath("testPath");
        final CreateTableChange createTableChange = buildCreateTableChange();
        ChangeSet changeSet = new ChangeSet("123", "sysadmin", false, false, "system", null, null, changeLog);
        changeSet.addChange(createTableChange);
        changeLog.addChangeSet(changeSet);
        final Database database = buildDatabase("jdbc:mysql://localhost:3306/test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true", "root", "123456");
        Liquibase liquibase = new Liquibase(changeLog, new ClassLoaderResourceAccessor(), database);
        liquibase.update(new Contexts(), new LabelExpression());
    }

    public static CreateTableChange buildCreateTableChange() {
        CreateTableChange createTableChange = new CreateTableChange();
        createTableChange.setSchemaName("test");
        createTableChange.setTableName("test_table");
        createTableChange.setRemarks("测试表");
        final ColumnConfig columnConfig = new ColumnConfig();
        columnConfig.setName("name");
        columnConfig.setType("varchar(255)");
        columnConfig.setRemarks("姓名");
        createTableChange.addColumn(columnConfig);
        return createTableChange;
    }

    public static Database buildDatabase(String url, String username, String password) throws DatabaseException, SQLException {
        Connection connection = DriverManager.getConnection(url, username, password);
        return DatabaseFactory.getInstance()
                              .findCorrectDatabaseImplementation(new JdbcConnection(connection));
    }
}
