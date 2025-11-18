package com.ldx.meta.db.engine.entity;

import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.ObjectUtils;

/**
 * 字段信息
 *
 * @author ludangxin
 * @since  2025/11/6
 */
@Data
@Builder
public class Column {
    private String name;

    private String type;

    private String comment;

    private Boolean primaryKey;

    private Boolean notNull;

    private String defaultValue;

    public void setPrimaryKey(Boolean primaryKey) {
        if (isPrimaryKey(primaryKey)) {
            this.notNull = true;
        }

        this.primaryKey = primaryKey;
    }

    public boolean isNotNull() {
        return ObjectUtils.isNotEmpty(notNull) && notNull;
    }

    public boolean isPrimaryKey() {
        return isPrimaryKey(primaryKey);
    }

    public static boolean isPrimaryKey(Boolean primaryKey) {
        return ObjectUtils.isNotEmpty(primaryKey) && primaryKey;
    }
}
