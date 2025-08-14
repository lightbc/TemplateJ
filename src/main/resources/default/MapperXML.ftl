<#assign columns=table.getColumns()>
<#assign xmlSavePath=tools.append("${rootPath}","/src/main/resources/mappers")>
${generate.setXmlSavePath("${xmlSavePath}")}
${generate.setFileName("${mapperName}")}

<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="${daoPackagePath}.${mapperName}">

    <!-- 查询结果集映射关系 -->
    <resultMap type="${entityPackagePath}.${tableName}" id="${tableName}ResultMap">
        <@resultMap/>
    </resultMap>

    <!-- 数据列 -->
    <sql id="base_cols">
        <#list columns as column>
        <#if columns?size-1=column_index>
        ${column.originColumnName}
        <#else>
        ${tools.append("${column.originColumnName}",",")}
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
        <#list columns as column>
        <#if  pk!="" && pkType=="String">
            <if test="${tools.toLowerCamelCase("${column.columnName}")} != null and ${tools.toLowerCamelCase("${column.columnName}")} != ''">
                and ${column.originColumnName} = ${tools.append("#{",tools.toLowerCamelCase("${column.columnName}"),"}")}
            </if>
        <#else>
            <if test="${tools.toLowerCamelCase("${column.columnName}")} != null">
                and ${column.originColumnName} = ${tools.append("#{",tools.toLowerCamelCase("${column.columnName}"),"}")}
            </if>
        </#if>
        </#list>
        </trim>
    </sql>

    <!-- 插入批量数据 -->
    <insert id="insertBatch" parameterType="java.util.List">
        insert into ${table.getSchemaName()}.${table.getOriginName()}
        <#-- 压缩成一行，移除字符串两端空字符显示 -->
        (<@compress single_line=true>
            <#list columns as column>
                ${column.originColumnName}
                    <#if column_has_next>,</#if>
            </#list>
        </@compress>) values
        <foreach collection="list" item="item" index="index" separator=",">
            <#-- 压缩成一行，移除字符串两端空字符显示 -->
            (<@compress single_line=true>
            <#list columns as column>
                ${tools.append("#{","item.",tools.toLowerCamelCase("${column.columnName}"),"}")}
                <#if column_has_next>,</#if>
            </#list>
            </@compress>)
        </foreach>
    </insert>

    <!-- 插入数据 -->
    <insert id="insert">
        insert into ${table.getSchemaName()}.${table.getOriginName()}
        <trim prefix="(" suffix=")" suffixOverrides=",">
        <#list columns as column>
        <#if  pk!="" && pkType=="String">
            <if test="${tools.toLowerCamelCase("${column.columnName}")} != null and ${tools.toLowerCamelCase("${column.columnName}")} != ''">
                ${column.originColumnName},
            </if>
        <#else>
            <if test="${tools.toLowerCamelCase("${column.columnName}")} != null">
                ${column.originColumnName},
            </if>
        </#if>
        </#list>
        </trim>
        <trim prefix="values (" suffix=")" suffixOverrides=",">
        <#list columns as column>
        <#if  pk!="" && pkType=="String">
            <if test="${tools.toLowerCamelCase("${column.columnName}")} != null and ${tools.toLowerCamelCase("${column.columnName}")} != ''">
                ${tools.append("#{",tools.toLowerCamelCase("${column.columnName}"),"}")},
            </if>
        <#else>
            <if test="${tools.toLowerCamelCase("${column.columnName}")} != null">
                ${tools.append("#{",tools.toLowerCamelCase("${column.columnName}"),"}")},
            </if>
        </#if>
        </#list>
        </trim>
    </insert>

    <!-- 删除数据 -->
    <delete id="delete">
        delete from ${table.getSchemaName()}.${table.getOriginName()}
        <include refid="base_where_id"/>
    </delete>

    <!-- 更新数据 -->
    <update id="update">
        update ${table.getSchemaName()}.${table.getOriginName()}
        <trim prefix="set" suffixOverrides=",">
        <#list columns as column>
        <#if  opk!=column.originColumnName>
            <if test="${tools.toLowerCamelCase("${column.columnName}")} != null">
                ${column.originColumnName}=${tools.append("#{",tools.toLowerCamelCase("${column.columnName}"),"}")},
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
        from ${table.getSchemaName()}.${table.getOriginName()}
        <include refid="base_where_id"/>
    </select>

    <!-- 多条件结果集查询 -->
    <select id="query" resultMap="${tableName}ResultMap">
        select
        <include refid="base_cols"/>
        from ${table.getSchemaName()}.${table.getOriginName()}
        <include refid="base_where"/>
    </select>

</mapper>






<#-- 处理MySQL Xml文件结果映射集 -->
<#macro resultMap>
    <#list table.getColumns() as column>
        <result property="${tools.toLowerCamelCase("${column.columnName}")}" column="${column.originColumnName}" jdbcType="<@jdbcType column.jdbcType/>"/>
    </#list>
</#macro>

<#macro jdbcType jdbcType>
<#-- 压缩成一行，移除字符串两端空字符显示 -->
<@compress single_line=true>
    ${tools.toUpperCase(jdbcType)}
</@compress>
</#macro>

