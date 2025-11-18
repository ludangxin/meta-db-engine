package com.ldx.meta.db.engine.enums;

import com.ldx.meta.db.engine.provider.IdProviderForChangeSet;
import lombok.Getter;

import java.util.Arrays;

/**
 * id生成器类型
 *
 * @author ludangxin
 * @since 2025/11/6
 */
@Getter
public enum IdProviderType {
    UUID(IdProviderForChangeSet.UUID()),
    TIMESTAMP(IdProviderForChangeSet.TIMESTAMP());

    /**
     * 枚举关联对应的生成器实现
     */
    private final IdProviderForChangeSet generator;

    IdProviderType(IdProviderForChangeSet generator) {
        this.generator = generator;
    }

    /**
     * 根据配置字符串获取枚举
     *
     * @param type -
     * @return -
     */
    public static IdProviderType from(String type) {
        if (type == null || type.isEmpty()) {
            throw new IllegalArgumentException("ID生成器类型不能为空");
        }
        try {
            return IdProviderType.valueOf(type.trim()
                                              .toUpperCase());
        }
        catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("不支持的ID生成器类型：" + type + "，支持的类型：" + String.join(",", Arrays.stream(values())
                                                                                                                        .map(Enum::name)
                                                                                                                        .toArray(String[]::new)));
        }
    }
}