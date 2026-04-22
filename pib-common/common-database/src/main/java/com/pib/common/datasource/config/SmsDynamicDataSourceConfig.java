package com.pib.common.datasource.config;

import com.alibaba.druid.pool.DruidDataSource;
import com.baomidou.dynamic.datasource.creator.DataSourceProperty;
import com.baomidou.dynamic.datasource.spring.boot.autoconfigure.DynamicDataSourceProperties;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.HashMap;
import java.util.Map;


/**
 * 配置多数据源
 */
@Configuration
public class SmsDynamicDataSourceConfig {

    @Resource
    DynamicDataSourceProperties customDynamicDataSourceProperties;

    @Bean
    public SmsDynamicDataSource dynamicDataSource() {
        SmsDynamicDataSource amsSmsDynamicDataSource = new SmsDynamicDataSource();
        amsSmsDynamicDataSource.setTargetDataSources(getDynamicDataSource());

        // 设置默认数据源
        DruidDataSource defaultDataSource = SmsDynamicDataSourceFactory.buildDruidDataSource(customDynamicDataSourceProperties.getDatasource().get("master"));
        amsSmsDynamicDataSource.setDefaultTargetDataSource(defaultDataSource);
        return amsSmsDynamicDataSource;
    }

    private Map<Object, Object> getDynamicDataSource() {
        // 从配置属性中获取所有数据源的配置信息
        Map<String, DataSourceProperty> dataSourcePropertiesMap = customDynamicDataSourceProperties.getDatasource();
        // 初始化目标数据源映射，容量与配置数据源数量一致
        Map<Object, Object> targetDataSources = new HashMap<>(dataSourcePropertiesMap.size());
        // 遍历每个数据源配置，构建对应的Druid数据源并存入映射中
        dataSourcePropertiesMap.forEach((k, v) -> {
            DruidDataSource druidDataSource = SmsDynamicDataSourceFactory.buildDruidDataSource(v);
            targetDataSources.put(k, druidDataSource);
        });

        return targetDataSources;
    }
}
