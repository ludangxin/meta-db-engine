package com.ldx.meta.db.engine;

import com.ldx.meta.db.engine.builder.ChangeSetBuilder;
import com.ldx.meta.db.engine.builder.CreateTableIndexChangeBuilder;
import com.ldx.meta.db.engine.builder.DropTableIndexChangeBuilder;
import com.ldx.meta.db.engine.builder.DropViewChangeBuilder;
import com.ldx.meta.db.engine.configuration.MetaDbDataSource;
import com.ldx.meta.db.engine.configuration.MetaDbProperties;
import com.ldx.meta.db.engine.entity.Column;
import com.ldx.meta.db.engine.entity.Table;
import com.ldx.meta.db.engine.builder.CreateTableChangeBuilder;
import com.ldx.meta.db.engine.builder.CreateViewChangeBuilder;
import com.ldx.meta.db.engine.builder.DropTableChangeBuilder;
import com.ldx.meta.db.engine.builder.SqlBuilder;
import com.ldx.meta.db.engine.entity.TableIndex;
import com.ldx.meta.db.engine.enums.IdProviderType;
import liquibase.change.core.CreateIndexChange;
import liquibase.change.core.CreateTableChange;
import liquibase.change.core.CreateViewChange;
import liquibase.change.core.DropTableChange;
import liquibase.change.core.DropViewChange;
import liquibase.change.core.RawSQLChange;
import liquibase.changelog.ChangeSet;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.Arrays;
import java.util.Collections;

/**
 * test
 *
 * @author ludangxin
 * @since 2025/11/6
 */
@Slf4j
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class MetaDbEnginesTest {
    private static MetaDbEngineService META_DB_ENGINE_SERVICE;

    @BeforeAll
    public static void init() {
        final MetaDbDataSource metaDbDataSource = MetaDbDataSource.fromJdbc("jdbc:mysql://localhost:3306/test?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true", "root", "123456");
        final MetaDbProperties metaDbProperties = new MetaDbProperties();
        metaDbProperties.setIdProvider(IdProviderType.TIMESTAMP);
        metaDbProperties.setAuthor("zhang-tie-niu");
        META_DB_ENGINE_SERVICE = new MetaDbEngineService(metaDbDataSource, metaDbProperties);
    }

    @Test
    @Order(1)
    public void given_table_info_when_create_table_then_complete() {
        final Column idColumn = Column.builder()
                                      .name("id")
                                      .type("varchar(32)")
                                      .comment("主键")
                                      .build();
        final Table table = Table.builder()
                                 .name("test123")
                                 .columns(Collections.singletonList(idColumn))
                                 .build();
        final CreateTableChange createTableChange = CreateTableChangeBuilder.getInstance()
                                                                            .table(table)
                                                                            .build();

        META_DB_ENGINE_SERVICE.execute(createTableChange);
    }

    @Test
    @Order(2)
    public void given_view_info_when_create_view_then_complete() {
        final CreateViewChange createView = CreateViewChangeBuilder.getInstance()
                                                                   .viewName("v_test123")
                                                                   .sql("select * from test123")
                                                                   .replaceIfExists(true)
                                                                   .build();
        META_DB_ENGINE_SERVICE.lambda()
                              .printSql(true)
                              .change(createView)
                              .execute();
    }

    @Test
    @Order(3)
    public void given_sql_info_when_update_table_then_complete() {
        final RawSQLChange build = SqlBuilder.build("insert into test123 (id) values (1)");
        META_DB_ENGINE_SERVICE.lambda()
                              .printSql(true)
                              .change(build)
                              .execute();
    }

    @Test
    @Order(4)
    public void given_view_name_when_drop_view_then_complete() {
        final DropViewChange dropView = DropViewChangeBuilder.getInstance()
                                                             .viewName("v_test123")
                                                             .build();
        META_DB_ENGINE_SERVICE.lambda()
                              .printSql(true)
                              .change(dropView)
                              .execute();
    }

    @Test
    @Order(5)
    public void given_table_name_when_drop_table_then_complete() {
        final DropTableChange dropTable = DropTableChangeBuilder.getInstance()
                                                                .tableName("test123")
                                                                .build();
        META_DB_ENGINE_SERVICE.lambda()
                              .printSql(true)
                              .change(dropTable)
                              .execute();
    }

    @Test
    public void given_ddl_info_when_execute_then_complete() {
        final Column idColumn = Column.builder()
                                      .name("id")
                                      .type("varchar(32)")
                                      .primaryKey(true)
                                      .comment("主键")
                                      .build();
        final Column nameColumn = Column.builder()
                                        .name("name")
                                        .type("varchar(32)")
                                        .comment("姓名")
                                        .build();
        final Column idCardColumn = Column.builder()
                                          .name("id_card")
                                          .type("varchar(32)")
                                          .comment("身份证")
                                          .build();
        final Table table = Table.builder()
                                 .name("test666")
                                 .columns(Arrays.asList(idColumn, nameColumn, idCardColumn))
                                 .build();
        final CreateTableChange createTableChange = CreateTableChangeBuilder.getInstance()
                                                                            .table(table)
                                                                            .build();
        final TableIndex tableIdCardIndex = TableIndex.builder()
                                                      .indexName("id_card_unique_index")
                                                      .tableName("test666")
                                                      .columnNames(Collections.singletonList("id_card"))
                                                      .unique(true)
                                                      .build();
        final CreateIndexChange createIndexChange = CreateTableIndexChangeBuilder.getInstance()
                                                                                 .tableIndex(tableIdCardIndex)
                                                                                 .build();
        final ChangeSet changeSet = ChangeSetBuilder.getInstance()
                                                    .change(createTableChange)
                                                    .change(createIndexChange)
                                                    .build();
        META_DB_ENGINE_SERVICE.execute(changeSet);
    }

}
