<#assign fileName="${tableName}ServiceImpl">
<#assign savePath=generate.setSavePath("/service/impl")>
${generate.setFileName("${fileName}")}
<#assign mapperBean=tools.toLowerCamelCase("${mapperName}")>

package ${serviceImplPackagePath};

import java.util.List;

import ${servicePackagePath}.${serviceName};
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ${daoPackagePath}.${mapperName};
import ${entityPackagePath}.${tableName};

/**
 * @Description ${tableName} table service implement
 * @Author ${author}
 * @Date ${date}
 * @Since ${version}
 */
@Service("${serviceName}")
public class ${fileName} implements ${serviceName} {
    @Autowired
    private ${mapperName} ${mapperBean};

    /**
     * 插入批量数据
     *
     * @param batch 批量数据
     */
    public int insertBatch(List<${tableName}> batch) {
        return ${mapperBean}.insertBatch(batch);
    }

    /**
     * 单条数据插入
     *
     * @param add 单条数据
     */
    public int insert(${tableName} add) {
        return ${mapperBean}.insert(add);
    }

    /**
     * 根据主键删除数据
     *
     * @param ${pk} 主键
     */
    public int delete(${pkType} ${pk}) {
        return ${mapperBean}.delete(${pk});
    }

    /**
     * 根据主键更新数据
     *
     * @param update 主键
     */
    public int update(${tableName} update) {
        return ${mapperBean}.update(update);
    }

    /**
     * 根据主键查询数据
     *
     * @param ${pk} 主键
     * @return ${tableName} 数据对象
     */
    public ${tableName} queryById(${pkType} ${pk}) {
        return ${mapperBean}.queryById(${pk});
    }

    /**
     * 查询多条记录
     *
     * @param query 查询条件
     * @return List<${tableName}> 查询记录集
     */
    public List<${tableName}> query(${tableName} query) {
        return ${mapperBean}.query(query);
    }
}


