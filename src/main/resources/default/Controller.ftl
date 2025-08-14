<#assign savePath=generate.setSavePath("/controller")>
<#assign fileName="${tableName}Controller">
${generate.setFileName("${fileName}")}
<#assign serviceBean=tools.toLowerCamelCase("${serviceName}")>

package ${controllerPackagePath};

import java.util.List;

import com.alibaba.fastjson.JSONArray;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMethod;
import ${entityPackagePath}.${tableName};
import ${servicePackagePath}.${serviceName};

/**
 * @Description ${tableName} table controller
 * @Author ${author}
 * @Date ${date}
 * @Since ${version}
 */
@RestController
@RequestMapping("${tableName}")
public class ${fileName} {
    @Autowired
    private ${serviceName} ${serviceBean};

    /**
     * 插入批量数据
     *
     * @param json 批量数据
     */
    @RequestMapping(value = "/add/batch", method = RequestMethod.POST)
    public void insertBatch(@RequestBody String json) {
        List<${tableName}> batch = JSONArray.parseArray(json, ${tableName}.class);
        ${serviceBean}.insertBatch(batch);
    }

    /**
     * 单条数据插入
     *
     * @param add 单条数据
     */
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public void insert(${tableName} add) {
        ${serviceBean}.insert(add);
    }

    /**
     * 根据主键删除数据
     *
     * @param ${pk} 主键
     */
    @RequestMapping(value = "/del", method = RequestMethod.POST)
    public void delete(${pkType} ${pk}) {
        ${serviceBean}.delete(${pk});
    }

    /**
     * 根据主键更新数据
     *
     * @param update 主键
     */
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public void update(${tableName} update) {
        ${serviceBean}.update(update);
    }

    /**
     * 根据主键查询数据
     *
     * @param ${pk} 主键
     * @return ${tableName} 数据对象
     */
    @RequestMapping(value = "/query/u", method = RequestMethod.GET)
    public ${tableName} queryById(${pkType} ${pk}) {
        return ${serviceBean}.queryById(${pk});
    }

    /**
     * 查询多条记录
     *
     * @param query 查询条件
     * @return List<${tableName}> 查询记录集
     */
    @RequestMapping(value = "/query", method = RequestMethod.GET)
    public List<${tableName}> query(${tableName} query) {
        return ${serviceBean}.query(query);
    }
}



