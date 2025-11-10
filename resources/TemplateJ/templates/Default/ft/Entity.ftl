<#assign savePath=generator.setSavePath("/entity")>
${generator.setFileName("${tableName}")}

package ${entityPackagePath};

import lombok.Data;
import java.util.Date;

/**
* @Description ${tableName} table entity
* @Author ${author}
* @Date ${date}
* @Since ${version}
*/
@Data
public class ${tableName}{

<#list table.dataMap as item>
    <#if item.columnName?? && item.columnComment?has_content>
    /** ${item.columnComment} */
    </#if>
    <#assign typeVal=javaType[tools.toLowerCase(item.dataType)]!"">
    <#assign type=tools.substring(typeVal,tools.lastIndexOf(typeVal,".")+1)>
    private ${type} ${tools.toLowerCamelCase(item.columnName,"_")};
</#list>

}


