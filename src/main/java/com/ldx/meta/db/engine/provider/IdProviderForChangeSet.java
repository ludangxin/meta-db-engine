package com.ldx.meta.db.engine.provider;

import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.RandomUtils;

import java.util.Random;
import java.util.UUID;

/**
 * id 生成器
 *
 * @author ludangxin
 * @since 2025/11/18
 */
@FunctionalInterface
public interface IdProviderForChangeSet {
    String getNextId();

    static IdProviderForChangeSet UUID() {
        return () -> UUID.randomUUID().toString();
    }

    static IdProviderForChangeSet TIMESTAMP() {
        return () -> System.currentTimeMillis() + RandomUtils.insecure().randomLong()+ "";
    }

}
