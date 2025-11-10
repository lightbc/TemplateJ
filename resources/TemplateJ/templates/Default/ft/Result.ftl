<#assign savePath=generator.setSavePath("/res")>
<#assign fileName="${resultName}">
${generator.setFileName("${fileName}")}
package ${resultPackagePath};

import lombok.Data;

/**
* @Description response entity
* @Author ${author}
* @Date ${date}
* @Since ${version}
*/
@Data
public class ${fileName}<T> {
    private Integer code;
    private String msg;
    private T data;

    public Result() {
        this(200, "成功", null);
    }

    public Result(T data) {
        this(200, "成功", data);
    }

    public Result(Integer code, String msg) {
        this(code, msg, null);
    }

    public Result(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

}
