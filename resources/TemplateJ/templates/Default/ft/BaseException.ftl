<#assign savePath=generator.setSavePath("/exception")>
${generator.setFileName("${baseExceptionName}")}
package ${baseExceptionPackagePath};

public class ${baseExceptionName} extends RuntimeException {
    public ${baseExceptionName}(String msg) {
        super(msg);
    }

    public ${baseExceptionName}(String msg, Object... args) {
        super(String.format(msg, args));
    }
}
