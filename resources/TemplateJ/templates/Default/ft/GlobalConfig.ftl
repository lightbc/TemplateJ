<#assign date=tools.getDate()>

<#assign baseExceptionAspectName="BaseExceptionAspect">
<#assign baseExceptionName="BaseException">
<#assign resultName="Result">

<#-- 首字母大写表名 -->
<#assign tableName = tools.toUpperCamelCase(table.name,"_")>

<#-- 文件名称 -->
<#assign serviceName="${tableName}Service">
<#assign mapperName="${tableName}Dao">
<#assign serviceImplName="${tableName}ServiceImpl">

<#-- 主键处理 -->
<#list table.dataMap as item>
    <#-- 主键 -->
    <#if item.columnKey?? && item.columnKey == "PRI">
        <#assign opk=item.columnName>
        <#assign pk=tools.toLowerCamelCase(opk,"_")>
        <#-- 主键类型 -->
        <#if javaType?keys?seq_contains(item.dataType)>
            <#assign typeVal=javaType[item.dataType]!"">
            <#assign pkType=tools.substring(typeVal,tools.lastIndexOf(typeVal,".")+1)>
        </#if>
    <#else>
        <#assign pk="id">
        <#assign pkType="String">
        <#assign opk="id">
    </#if>
</#list>

<#-- 引用包路径 -->
<#assign controllerPackagePath=tools.append("${packagePath}",".controller")>
<#assign daoPackagePath=tools.append("${packagePath}",".dao")>
<#assign entityPackagePath=tools.append("${packagePath}",".entity")>
<#assign servicePackagePath=tools.append("${packagePath}",".service")>
<#assign serviceImplPackagePath=tools.append("${packagePath}",".service.impl")>
<#assign resultPackagePath=tools.append("${packagePath}",".res")>
<#assign aspectPackagePath=tools.append("${packagePath}",".aspect")>
<#assign baseExceptionPackagePath=tools.append("${packagePath}",".exception")>
