package com.autofixpro.infraestructura.configuracion;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;

/** Decora los puertos de entrada: la transacción vive fuera del núcleo de negocio. */
public final class CasosDeUsoTransaccionales {
    private CasosDeUsoTransaccionales() {}
    public static <T> T envolver(Class<T> contrato, T servicio, PlatformTransactionManager manager) {
        TransactionTemplate transaction = new TransactionTemplate(manager);
        return contrato.cast(Proxy.newProxyInstance(contrato.getClassLoader(), new Class<?>[]{contrato},
                (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) return method.invoke(servicio, args);
                    java.util.function.Supplier<Object> llamada = () -> {
                        try { return method.invoke(servicio, args); }
                        catch (InvocationTargetException ex) {
                            if (ex.getCause() instanceof RuntimeException runtime) throw runtime;
                            throw new IllegalStateException(ex.getCause());
                        } catch (IllegalAccessException ex) { throw new IllegalStateException(ex); }
                    };
                    return org.springframework.transaction.support.TransactionSynchronizationManager.isActualTransactionActive()
                            ? llamada.get() : transaction.execute(status -> llamada.get());
                }));
    }
}
