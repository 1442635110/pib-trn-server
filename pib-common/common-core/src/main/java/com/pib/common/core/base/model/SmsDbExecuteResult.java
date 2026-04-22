package com.pib.common.core.base.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * db更新结果封装对象
 * @author sun peishuo
 * @date 2025.06.09
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@Schema(description = "db更新结果")
public class SmsDbExecuteResult<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = -1955796790431159779L;

    private boolean executeResult = false;

    private int executeTbNums = 0;

    private int updateTbNums = 0;

    private int insertTbNums = 0;

    private int deleteNums = 0;

    private int skipNums = 0;

    private List<T> data;

    public SmsDbExecuteResult(boolean executeResult) {
        this.executeResult = executeResult;
    }
}
