package com.pib.common.datasource.interceptor;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.injector.DefaultSqlInjector;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.extension.injector.methods.InsertBatchSomeColumn;

import java.util.List;

/**
 * 自定义sql注入器
 * @author sunpeishuo
 * @date 2026/4/13
 */
public class SmsMysqlInjector extends DefaultSqlInjector {

    /**
     * 批量插入,除自动填充策略为 UPDATE 的字段（如 updateTime），避免批量插入时设置这些字段
     * @param mapperClass
     * @param tableInfo
     * @return
     */
    @Override
    public List<AbstractMethod> getMethodList(Class<?> mapperClass, TableInfo tableInfo) {
        List<AbstractMethod> methodList = super.getMethodList(mapperClass, tableInfo);
        methodList.add(new InsertBatchSomeColumn(i -> i.getFieldFill()!= FieldFill.UPDATE));
        return methodList;
    }
}
