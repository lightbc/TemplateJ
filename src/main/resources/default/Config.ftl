<#assign date=tools.getDate("yyyy-MM-dd HH:mm:ss")>

<#assign serviceName="${tableName}Service">
<#assign mapperName="${tableName}Mapper">
<#assign serviceImplName="${tableName}ServiceImpl">

<#-- 主键处理 -->
<#assign opk=table.getOriginPrimaryKey()!"">
<#assign pk=tools.toLowerCamelCase(table.getPrimaryKey()!"")>
<#assign pkType=table.getColumnType()["${tools.toUpperCamelCase(pk)}"]>

<#-- 引用包路径 -->
<#assign controllerPackagePath=tools.append("${packageName}",".controller")>
<#assign daoPackagePath=tools.append("${packageName}",".dao")>
<#assign entityPackagePath=tools.append("${packageName}",".entity")>
<#assign servicePackagePath=tools.append("${packageName}",".service")>
<#assign serviceImplPackagePath=tools.append("${packageName}",".service.impl")>