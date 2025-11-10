<#assign fileName="${tableName}Controller">
${generator.setFileName("${fileName}")}

<#assign savePath=generator.setSavePath("/controller")>
<#assign serviceBean=tools.toLowerCamelCase("${serviceName}")>

package ${controllerPackagePath};

import java.util.List;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import ${entityPackagePath}.${tableName};
import ${servicePackagePath}.${serviceName};
import ${resultPackagePath}.${resultName};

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
     * @param batchData 批量数据
     */
    @RequestMapping(value = "/add/batch", method = RequestMethod.POST)
    public ${resultName} insertBatch(@RequestBody String batchData) {
        List<${tableName}> batch = JSONArray.parseArray(batchData, ${tableName}.class);
        ${serviceBean}.insertBatch(batch);
        return new ${resultName}();
    }

    /**
     * 单条数据插入
     *
     * @param add 单条数据
     */
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public ${resultName} insert(@RequestBody String add) {
        ${tableName} data = JSONObject.parseObject(add, ${tableName}.class);
        ${serviceBean}.insert(data);
        return new ${resultName}();
    }

    /**
     * 根据主键删除数据
     *
     * @param ${pk} 主键
     */
    @RequestMapping(value = "/del/{${pk}}", method = RequestMethod.POST)
    public ${resultName} delete(@PathVariable("${pk}")${pkType} ${pk}) {
        ${serviceBean}.delete(${pk});
        return new ${resultName}();
    }

    /**
     * 根据主键更新数据
     *
     * @param update 主键
     */
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public ${resultName} update(@RequestBody String update) {
        ${tableName} data = JSONObject.parseObject(update, ${tableName}.class);
        ${serviceBean}.update(data);
        return new ${resultName}();
    }

    /**
     * 根据主键查询数据
     *
     * @param ${pk} 主键
     * @return ${tableName} 数据对象
     */
    @RequestMapping(value = "/query/{${pk}}", method = RequestMethod.GET)
    public ${resultName}<${tableName}> queryById(@PathVariable("${pk}")${pkType} ${pk}) {
        return new ${resultName}<>(${serviceBean}.queryById(${pk}));
    }

    /**
     * 查询多条记录
     *
     * @param query 查询条件
     * @return List<${tableName}> 查询记录集
     */
    @RequestMapping(value = "/query", method = RequestMethod.POST)
    public ${resultName}<List<${tableName}>> query(@RequestBody String query) {
        ${tableName} data = JSONObject.parseObject(query, ${tableName}.class);
        return new ${resultName}<>(${serviceBean}.query(data));
    }
}
