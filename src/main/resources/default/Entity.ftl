<#assign fileName="${tableName}">
<#assign columns=table.getColumns()>
<#assign savePath=generate.setSavePath("/entity")>
${generate.setFileName("${fileName}")}

package ${entityPackagePath};

import lombok.Data;

import java.io.Serializable;

/**
 * @Description ${tableName} table entity
 * @Author ${author}
 * @Date ${date}
 * @Since ${version}
 */
@Data
public class ${fileName} implements Serializable {
    private static final long serialVersionUID = ${tools.serial()};

    <#list columns as column>
    <#if column.columnComment??>
    // ${column.columnComment!}
    </#if>
    private ${column.javaType} ${tools.toLowerCamelCase("${column.columnName}")};
    </#list>
    
}


