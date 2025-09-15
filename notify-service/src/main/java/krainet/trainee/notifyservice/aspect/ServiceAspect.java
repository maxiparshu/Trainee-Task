package krainet.trainee.notifyservice.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class ServiceAspect {

    private static final Logger log = LoggerFactory.getLogger(ServiceAspect.class);

    @Pointcut("within(@org.springframework.stereotype.Service *)")
    public void service() {}

    @Before("service()")
    public void logBefore(JoinPoint joinPoint) {
        log.info("Вход в Сервис: {}.{} с аргументами: {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                Arrays.toString(joinPoint.getArgs()));
    }

    @AfterReturning(pointcut = "service()", returning = "result")
    public void logAfter(JoinPoint joinPoint, Object result) {
        log.info("Сервис {}.{} завершил выполнение. Возврат: {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                result);
    }

    @AfterThrowing(pointcut = "service()", throwing = "ex")
    public void logException(JoinPoint joinPoint, Exception ex) {
        log.error("Сервис {}.{} выбросил исключение: {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                ex.getMessage(), ex);
    }
}