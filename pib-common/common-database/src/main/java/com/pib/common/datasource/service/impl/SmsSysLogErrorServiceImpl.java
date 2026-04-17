package com.pib.common.datasource.service.impl;

import com.pib.common.datasource.annotation.DynamicDS;
import com.pib.common.datasource.entity.SmsSysLogError;
import com.pib.common.datasource.mapper.SmsSysLogErrorMapper;
import com.pib.common.datasource.service.SmsSysLogErrorService;
import org.springframework.stereotype.Service;

@Service
@DynamicDS("sys")
public class SmsSysLogErrorServiceImpl extends SmsBaseServiceImpl<SmsSysLogErrorMapper, SmsSysLogError> implements SmsSysLogErrorService {

    @Override
    public boolean save(SmsSysLogError entity) {
        return super.insert(entity);
    }
}
