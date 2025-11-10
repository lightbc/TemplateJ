<#assign savePath=generator.setSavePath("/service")>
<#assign fileName="${tableName}Service">
${generator.setFileName("${fileName}")}

package ${servicePackagePath};

import java.util.List;

import ${entityPackagePath}.${tableName};

/**
 * @Description ${tableName} table service
 * @Author ${author}
 * @Date ${date}
 * @Since ${version}
 */
public interface ${fileName} {

    /**
     * 插入批量数据
     *
     * @param batch 批量数据
     */
    void insertBatch(List<${tableName}> batch);

    /**
     * 单条数据插入
     *
     * @param add 单条数据
     */
    void insert(${tableName} add);

    /**
     * 根据主键删除数据
     *
     * @param ${pk} 主键
     */
    void delete(${pkType} ${pk});

    /**
     * 根据主键更新数据
     *
     * @param update 主键
     */
    void update(${tableName} update);

    /**
     * 根据主键查询数据
     *
     * @param ${pk} 主键
     * @return ${tableName} 数据对象
     */
    ${tableName} queryById(${pkType} ${pk});

    /**
     * 查询多条记录
     *
     * @param query 查询条件
     * @return List<${tableName}> 查询记录集
     */
    List<${tableName}> query(${tableName} query);
}


