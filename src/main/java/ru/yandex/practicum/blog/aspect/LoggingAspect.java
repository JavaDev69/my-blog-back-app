package ru.yandex.practicum.blog.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author Andrew Vilkov
 * @created 05.12.2026 - 14:10
 * @project my-blog-back-app
 */
@SuppressWarnings("SpringAopPointcutExpressionInspection")
@Slf4j
@Aspect
public class LoggingAspect {

    @Pointcut("!within(@org.aspectj.lang.annotation.Aspect *) && !cflowbelow(adviceexecution())")
    public void notAspect() {
    }

    @Pointcut("!within(@org.springframework.context.annotation.Configuration *)")
    public void notConfiguration() {
    }

    @Pointcut("!within(jakarta.servlet.Filter+)")
    public void notFilter() {
    }

    @Pointcut("execution(* ru.yandex.practicum.blog..*(..))")
    public void inProject() {
    }

    @Pointcut("!execution(* java.lang.Object.*(..))")
    public void notObjectMethods() {
    }

    @Pointcut("inProject() && notAspect() && notConfiguration() && notFilter() && notObjectMethods()")
    public void methodCallFromController() {
    }

    @Before("methodCallFromController()")
    public void lodMethodCall(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        log.info("Вызов метода: {}", signature.toShortString());

        String[] parameterNames = signature.getParameterNames();
        if (parameterNames.length > 0) {
            Object[] args = joinPoint.getArgs();
            StringBuilder nameToArg = new StringBuilder();

            for (int i = 0; i < args.length; i++) {
                nameToArg.append(parameterNames[i]);
                nameToArg.append(" = ");
                nameToArg.append(formatValue(args[i]));
                if (i + 1 < args.length) {
                    nameToArg.append(", ");
                }
            }

            log.debug("Параметры вызова: [{}]", nameToArg);
        }
    }

    @AfterReturning(pointcut = "methodCallFromController()", returning = "result")
    public void logMethodComplete(JoinPoint joinPoint, Object result) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        log.info("Метод '{}' успешно завершился.", signature.toShortString());

        Class<?> returnType = signature.getReturnType();
        if (returnType.equals(Void.class) || returnType.equals(Void.TYPE)) {
            return;
        }

        log.debug("Метод {} вернул: {}", signature.toShortString(), formatValue(result));
    }

    @AfterThrowing(pointcut = "methodCallFromController()", throwing = "exception")
    public void afterThrowing(JoinPoint joinPoint, Exception exception) {
        log.error("Ошибка во время выполнения метода '{}'", joinPoint.getSignature().toShortString(), exception);
    }

    private String formatValue(Object value) {
        return switch (value) {
            case null -> "null";
            case MultipartFile file -> String.format("MultipartFile(name='%s', size=%d bytes)",
                    file.getOriginalFilename(), file.getSize());
            case Resource resource -> String.format("Resource(name='%s')", resource.getFilename());
            case byte[] bytes -> String.format("byte[%d]", bytes.length);
            default -> value.toString();
        };
    }
}
