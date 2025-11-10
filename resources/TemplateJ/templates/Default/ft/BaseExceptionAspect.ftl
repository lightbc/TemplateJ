<#assign savePath=generator.setSavePath("/aspect")>
<#assign fileName="${baseExceptionAspectName}">
${generator.setFileName("${fileName}")}
package ${aspectPackagePath};

import ${resultPackagePath}.${resultName};
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ${fileName} {

    @Around("execution(* ${controllerPackagePath}.*.*(..))")
    public Object around(ProceedingJoinPoint point) {
        Object object;
        try {
            object = point.proceed();
        } catch (Throwable throwable) {
            object = new Result<>(900, throwable.getMessage());
        }
        return object;
    }

}
