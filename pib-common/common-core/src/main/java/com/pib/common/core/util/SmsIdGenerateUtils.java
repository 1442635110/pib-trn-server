package com.pib.common.core.util;

import com.pib.common.core.generator.SmsSnowIdGenerator;

public class SmsIdGenerateUtils {

    /**
     * 生成id
     * @return id
     */
    public static long nextId(){
        return SmsSnowIdGenerator.getInstance().nextId();
    }
}
