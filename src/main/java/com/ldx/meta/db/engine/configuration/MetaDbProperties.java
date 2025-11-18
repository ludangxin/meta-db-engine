package com.ldx.meta.db.engine.configuration;

import com.ldx.meta.db.engine.enums.IdProviderType;
import com.ldx.meta.db.engine.provider.IdProviderForChangeSet;
import lombok.Data;

/**
 * properties
 *
 * @author ludangxin
 * @since 2025/11/6
 */
@Data
public class MetaDbProperties {
    private String defaultSchemaName;

    private IdProviderForChangeSet idProvider = IdProviderForChangeSet.UUID();

    private String author = "sysadmin";

    private String databaseChangeLogTableName = "databasechangelog";

    private String databaseChangeLogLockTableName = "databasechangeloglock";

    public static MetaDbProperties DEFAULT() {
        return new MetaDbProperties();
    }

    public void setIdProvider(String idProviderType) {
         this.setIdProvider(IdProviderType.from(idProviderType));
    }

    public void setIdProvider(IdProviderType idProviderType) {
        this.setIdProvider(idProviderType.getGenerator());
    }

    public void setIdProvider(IdProviderForChangeSet idProvider) {
        this.idProvider = idProvider;
    }

    public void setIdProviderClass(String idProviderClass) {
        try {
            this.idProvider = (IdProviderForChangeSet) Class.forName(idProviderClass).newInstance();
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
