package com.pib.common.datasource.interceptor;

import com.baomidou.mybatisplus.core.toolkit.PluginUtils;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import com.pib.common.datasource.entity.SmsDataScope;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.StringValue;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import java.util.Map;

/**
 * 数据过滤
 * InnerInterceptor是MyBatis-Plus提供的一个拦截器接口，用于实现SQL处理逻辑
 */
public class SpmDataFilterInterceptor implements InnerInterceptor {

    /**
     * 在查询操作执行前调用，可用于设置数据范围、修改SQL等
     * @param executor MyBatis的执行器，负责执行SQL语句
     * @param ms 映射语句对象，包含了SQL语句的详细信息，如ID、SQL类型、参数映射等
     * @param parameter 查询操作的参数对象，可以是单个参数或多个参数的Map
     * @param rowBounds 分页信息，用于处理查询结果的分页
     * @param resultHandler 结果处理器，用于处理查询返回的结果集
     * @param boundSql 绑定SQL对象，包含了经过参数替换后的完整SQL语句和参数信息
     */
    @Override
    public void beforeQuery(Executor executor, MappedStatement ms, Object parameter, RowBounds rowBounds, ResultHandler resultHandler, BoundSql boundSql) {
        SmsDataScope scope = getDataScope(parameter);
        if(scope == null || StringUtils.isBlank(scope.getSqlFilter())){ // 不进行数据过滤
            return;
        }
        String buildSql = getSelect(boundSql.getSql(), scope); // 拼接新SQL
        PluginUtils.mpBoundSql(boundSql).sql(buildSql);  // 重写SQL
    }

    private SmsDataScope getDataScope(Object parameter){
        if (parameter == null){
            return null;
        }

        if (parameter instanceof Map) {
            Map<?, ?> parameterMap = (Map<?, ?>) parameter;
            for (Map.Entry entry : parameterMap.entrySet()) {
                if (entry.getValue() != null && entry.getValue() instanceof SmsDataScope) {
                    return (SmsDataScope) entry.getValue();
                }
            }
        } else if (parameter instanceof SmsDataScope) {
            return (SmsDataScope) parameter;
        }
        return null;
    }

    private String getSelect(String buildSql, SmsDataScope scope){
        try {
            Select select = (Select) CCJSqlParserUtil.parse(buildSql);
            PlainSelect plainSelect = (PlainSelect) select.getSelectBody();

            Expression expression = plainSelect.getWhere();
            if(expression == null){
                plainSelect.setWhere(new StringValue(scope.getSqlFilter()));
            }else{
                AndExpression andExpression =  new AndExpression(expression, new StringValue(scope.getSqlFilter()));
                plainSelect.setWhere(andExpression);
            }

            return select.toString().replaceAll("'", "");
        }catch (JSQLParserException e){
            return buildSql;
        }
    }
}
