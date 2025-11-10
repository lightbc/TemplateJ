${generator.setFileName("${mapperName}")}
${generator.setSaveAsPath("${rootPath}/src/main/resources/mappers/")}


<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="${daoPackagePath}.${mapperName}">

    <!-- 查询结果集映射关系 -->
    <resultMap type="${entityPackagePath}.${tableName}" id="${tableName}ResultMap">
        <@resultMap/>
    </resultMap>

    <!-- 数据列 -->
    <sql id="base_cols">
<#list table.dataMap as column>
<#if table.dataMap?size-1=column_index>
        ${column.columnName}
<#else>
        ${column.columnName},
</#if>
</#list>
    </sql>

    <!-- 主键查询-->
    <sql id="base_where_id">
        <trim prefix="where" prefixOverrides="and | or">
<#if pk!="" && pkType=="String">
            <if test="${pk} != null and ${pk} != ''">
                and ${opk} = ${tools.append("#{","${pk}","}")}
            </if>
<#else>
            <if test="${pk} != null">
                and ${opk} = ${tools.append("#{","${pk}","}")}
            </if>
</#if>
        </trim>
    </sql>

    <!-- 查询条件 -->
    <sql id="base_where">
        <trim prefix="where" prefixOverrides="and | or">
<#list table.dataMap as column>
<#if  pk!="" && pkType=="String">
            <if test="${tools.toLowerCamelCase("${column.columnName}","_")} != null and ${tools.toLowerCamelCase("${column.columnName}","_")} != ''">
                and ${column.columnName} = ${tools.append("#{",tools.toLowerCamelCase("${column.columnName}","_"),"}")}
            </if>
<#else>
            <if test="${tools.toLowerCamelCase("${column.columnName}","_")} != null">
                and ${column.columnName} = ${tools.append("#{",tools.toLowerCamelCase("${column.columnName}","_"),"}")}
            </if>
</#if>
</#list>
        </trim>
    </sql>

    <!-- 插入批量数据 -->
    <insert id="insertBatch" parameterType="java.util.List">
        insert into ${table.schemaName}.${table.name}
        <#-- 压缩成一行，移除字符串两端空字符显示 -->
        (<@compress single_line=true>
        <#list table.dataMap as column>
            ${column.columnName}
            <#if column_has_next>,</#if>
        </#list>
        </@compress>) values
        <foreach collection="list" item="item" index="index" separator=",">
        <#-- 压缩成一行，移除字符串两端空字符显示 -->
        (<@compress single_line=true>
        <#list table.dataMap as column>
            ${tools.append("#{","item.",tools.toLowerCamelCase("${column.columnName}","_"),"}")}
            <#if column_has_next>,</#if>
        </#list>
        </@compress>)
        </foreach>
    </insert>

    <!-- 插入数据 -->
    <insert id="insert">
        insert into ${table.schemaName}.${table.name}
        <trim prefix="(" suffix=")" suffixOverrides=",">
<#list table.dataMap as column>
<#if  pk!="" && pkType=="String">
            <if test="${tools.toLowerCamelCase("${column.columnName}","_")} != null and ${tools.toLowerCamelCase("${column.columnName}","_")} != ''">
                ${column.columnName},
            </if>
<#else>
            <if test="${tools.toLowerCamelCase("${column.columnName}","_")} != null">
                ${column.columnName},
            </if>
</#if>
</#list>
        </trim>
        <trim prefix="values (" suffix=")" suffixOverrides=",">
<#list table.dataMap as column>
<#if  pk!="" && pkType=="String">
            <if test="${tools.toLowerCamelCase("${column.columnName}","_")} != null and ${tools.toLowerCamelCase("${column.columnName}","_")} != ''">
                ${tools.append("#{",tools.toLowerCamelCase("${column.columnName}","_"),"}")},
            </if>
<#else>
            <if test="${tools.toLowerCamelCase("${column.columnName}","_")} != null">
                ${tools.append("#{",tools.toLowerCamelCase("${column.columnName}","_"),"}")},
            </if>
</#if>
</#list>
        </trim>
    </insert>

    <!-- 删除数据 -->
    <delete id="delete">
        delete from ${table.schemaName}.${table.name}
        <include refid="base_where_id"/>
    </delete>

    <!-- 更新数据 -->
    <update id="update">
        update ${table.schemaName}.${table.name}
        <trim prefix="set" suffixOverrides=",">
<#list table.dataMap as column>
<#if  opk!=column.columnName>
            <if test="${tools.toLowerCamelCase("${column.columnName}","_")} != null">
                ${column.columnName}
                =${tools.append("#{",tools.toLowerCamelCase("${column.columnName}","_"),"}")},
            </if>
</#if>
</#list>
        </trim>
        <include refid="base_where_id"/>
    </update>

    <!-- 单条数据查询 -->
    <select id="queryById" resultMap="${tableName}ResultMap">
        select
        <include refid="base_cols"/>
        from ${table.schemaName}.${table.name}
        <include refid="base_where_id"/>
    </select>

    <!-- 多条件结果集查询 -->
    <select id="query" resultMap="${tableName}ResultMap">
        select
        <include refid="base_cols"/>
        from ${table.schemaName}.${table.name}
        <include refid="base_where"/>
    </select>

</mapper>


<#-- 处理MySQL Xml文件结果映射集 -->
<#macro resultMap>
    <#list table.dataMap as column>
        <result property="${tools.toLowerCamelCase(column.columnName,"_")}" column="${column.columnName}" jdbcType="<@type column.dataType/>"/>
    </#list>
</#macro>

<#macro type type>
<#-- 压缩成一行，移除字符串两端空字符显示 -->
    <@compress single_line=true>
        ${tools.toUpperCase(jdbcType[tools.toLowerCase(type)])}
    </@compress>
</#macro>

