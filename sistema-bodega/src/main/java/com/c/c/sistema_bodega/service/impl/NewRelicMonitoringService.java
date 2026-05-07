package com.c.c.sistema_bodega.service.impl;

import com.c.c.sistema_bodega.service.IMonitoringService;
import com.newrelic.api.agent.NewRelic;
import org.springframework.stereotype.Service;

@Service
public class NewRelicMonitoringService implements IMonitoringService {

    @Override
    public void logCustomParameter(String name, Object value) {
        if (value instanceof Number) {
            NewRelic.addCustomParameter(name, (Number) value);
        } else if (value instanceof String) {
            NewRelic.addCustomParameter(name, (String) value);
        } else {
            NewRelic.addCustomParameter(name, String.valueOf(value));
        }
    }

    @Override
    public void recordException(Throwable throwable) {
        NewRelic.noticeError(throwable);
    }
}
