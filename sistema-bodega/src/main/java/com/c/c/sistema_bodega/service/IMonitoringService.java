package com.c.c.sistema_bodega.service;

public interface IMonitoringService {
    void logCustomParameter(String name, Object value);
    void recordException(Throwable throwable);
}
