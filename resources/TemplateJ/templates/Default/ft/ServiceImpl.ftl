<#assign savePath=generator.setSavePath("/service/impl")>
<#assign fileName="${tableName}ServiceImpl">
${generator.setFileName("${fileName}")}
<#assign mapperBean=tools.toLowerCamelCase("${mapperName}")>

package ${serviceImplPackagePath};

import java.util.List;

import ${baseExceptionPackagePath}.${baseExceptionName};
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
    public void insertBatch(List<${tableName}> batch) {
        ${mapperBean}.insertBatch(batch);
    }

    /**
     * 单条数据插入
     *
     * @param add 单条数据
     */
    public void insert(${tableName} add) {
        ${mapperBean}.insert(add);
    }

    /**
     * 根据主键删除数据
     *
     * @param ${pk} 主键
     */
    public void delete(${pkType} ${pk}) {
        int count = ${mapperBean}.delete(${pk});
        if (count == 0) {
            throw new ${baseExceptionName}("数据[%s]不存在", ${pk});
        }
    }

    /**
     * 根据主键更新数据
     *
     * @param update 主键
     */
    public void update(${tableName} update) {
        ${mapperBean}.update(update);
    }

    /**
     * 根据主键查询数据
     *
     * @param ${pk} 主键
     * @return ${tableName} 数据对象
     */
    public ${tableName} queryById(${pkType} ${pk}) {
        ${tableName} data = ${mapperBean}.queryById(${pk});
        if (data == null) {
            throw new ${baseExceptionName}("未查询到${pk}[%s]数据", ${pk});
        }
        return data;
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


