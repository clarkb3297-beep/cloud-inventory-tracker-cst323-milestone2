
package com.gcu.inventory;

import java.util.concurrent.TimeUnit;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Provides centralized operation logging for the Cloud
 * Inventory Tracker application.
 *
 * Uses aspect-oriented programming to monitor public methods
 * in the controller, business service, and repository layers.
 * Records operation entry, completion, failures, and execution
 * duration without logging sensitive method arguments.
 */
@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 100)
public class OperationLoggingAspect {

    /** Logger used to record application operation events. */
    private static final Logger LOG =
            LoggerFactory.getLogger(OperationLoggingAspect.class);

    /**
     * Intercepts application operations and records their
     * execution status and duration.
     *
     * @param operation the intercepted method execution
     * @return the result of the intercepted operation
     * @throws Throwable if the intercepted operation fails
     */
    @Around("execution(public * *(..)) && ("
            + "within(com.gcu.inventory.ItemController)"
            + " || within(com.gcu.inventory.ItemService)"
            + " || this(com.gcu.inventory.ItemRepository))")
    public Object logOperation(ProceedingJoinPoint operation) throws Throwable {
        String component = operation.getThis() instanceof ItemRepository
                ? ItemRepository.class.getSimpleName()
                : operation.getSignature().getDeclaringType().getSimpleName();
        String method = operation.getSignature().getName();
        long started = System.nanoTime();
        LOG.info("event=operation.start component={} method={}", component, method);

        try {
            Object result = operation.proceed();
            LOG.info("event=operation.finish component={} method={} outcome=success elapsed_ms={}",
                    component, method, elapsedMillis(started));
            return result;
        } catch (Exception failure) {
            LOG.warn("event=operation.finish component={} method={} outcome=failure error_type={} elapsed_ms={}",
                    component, method, failure.getClass().getSimpleName(), elapsedMillis(started));
            throw failure;
        }
    }

    /**
     * Calculates the elapsed execution time in milliseconds.
     *
     * @param started the operation start time in nanoseconds
     * @return the elapsed execution time in milliseconds
     */
    private static long elapsedMillis(long started) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
    }
}
