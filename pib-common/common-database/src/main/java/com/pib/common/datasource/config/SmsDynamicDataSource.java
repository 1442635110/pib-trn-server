package com.pib.common.datasource.config;

import com.pib.common.datasource.holder.SmsDataSourceContextHolder;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

public class SmsDynamicDataSource extends AbstractRoutingDataSource {
    @Override
    protected Object determineCurrentLookupKey() {
        return SmsDataSourceContextHolder.peek();
    }

}