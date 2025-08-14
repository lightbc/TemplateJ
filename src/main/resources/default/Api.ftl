<#assign description="初版">
<#assign editData=tools.getDate("yyyy-MM-dd")>
<#assign columns=table.getColumns()>
<#assign pdfTitle="${table.getComment()!''}对接文档${version}">
${generate.setFileName(pdfTitle)}
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <style>
        html,
        body {
            margin: 0;
            padding: 0;
        }

        body {
            padding: 15px;
            color: #3C4B4B;
        }

        table {
            margin-left: 30px;
            width: 85%;
        }

        table th {
            background-color: #F8F8F8;
        }

        table th,
        td {
            padding: 10px;
            border: 1px solid lightgray;
            text-align: center;
        }

        #doc-title {
            text-align: center;
        }

        #doc-catalog {
            margin: 140px 0;
        }

        #doc-content p,
        h4 {
            text-indent: 2em;
        }

        a {
            color: #1E5A69;
            text-decoration: none;
        }
    </style>
</head>
<body>
<div id="doc-title">
    <h1>
        ${pdfTitle}
    </h1>
</div>
<div id="doc-catalog">
    <h2>1.版本</h2>
    <h2>2.编码格式</h2>
    <h2>3.接口地址</h2>
    <div>
        <h2>4.新增</h2>
        <h4><a href="#4.1">4.1 路径地址：/${tableName}/add</a></h4>
        <h4><a href="#4.2">4.2 请求方式：POST</a></h4>
        <h4><a href="#4.3">4.3 Content-Type：application/x-www-form-urlencoded</a></h4>
        <h4><a href="#4.4">4.4 请求参数</a></h4>
        <h4><a href="#4.5">4.5 响应结果</a></h4>
    </div>
    <div>
        <h2>5.删除</h2>
        <h4><a href="#5.1">5.1 路径地址：/${tableName}/del</a></h4>
        <h4><a href="#5.2">5.2 请求方式：GET</a></h4>
        <h4><a href="#5.3">5.3 Content-Type：无</a></h4>
        <h4><a href="#5.4">5.4 请求参数</a></h4>
        <h4><a href="#5.5">5.5 响应结果</a></h4>
    </div>
    <div>
        <h2>6.修改</h2>
        <h4><a href="#6.1">6.1 路径地址：/${tableName}/update</a></h4>
        <h4><a href="#6.2">6.2 请求方式：POST</a></h4>
        <h4><a href="#6.3">6.3 Content-Type：application/x-www-form-urlencoded</a></h4>
        <h4><a href="#6.4">6.4 请求参数</a></h4>
        <h4><a href="#6.5">6.5 响应结果</a></h4>
    </div>
    <div>
        <h2>7.单条查询</h2>
        <h4><a href="#7.1">7.1 路径地址：/${tableName}/query/u</a></h4>
        <h4><a href="#7.2">7.2 请求方式：GET</a></h4>
        <h4><a href="#7.3">7.3 Content-Type：无</a></h4>
        <h4><a href="#7.4">7.4 请求参数</a></h4>
        <h4><a href="#7.5">7.5 响应结果</a></h4>
    </div>
    <div>
        <h2>8.多条查询</h2>
        <h4><a href="#8.1">8.1 路径地址：/${tableName}/query</a></h4>
        <h4><a href="#8.2">8.2 请求方式：GET</a></h4>
        <h4><a href="#8.3">8.3 Content-Type：无</a></h4>
        <h4><a href="#8.4">8.4 请求参数</a></h4>
        <h4><a href="#8.5">8.5 响应结果</a></h4>
    </div>
</div>
<div id="doc-content">
    <div>
        <h2>1. 版本</h2>
        <table cellpadding="0" cellspacing="0">
            <thead>
            <tr>
                <th>版本</th>
                <th>版本描述</th>
                <th>修订人</th>
                <th>修订时间</th>
            </tr>
            </thead>
            <tbody>
            <tr>
                <td>${version}</td>
                <td>${description}</td>
                <td>${author}</td>
                <td>${editData}</td>
            </tr>
            </tbody>
        </table>
    </div>
    <div>
        <h2>2. 编码格式</h2>
        <p>UTF-8</p>
    </div>
    <div>
        <h2>3. 接口地址</h2>
        <p>
            测试接口地址:https://ip:port
        </p>
        <p>
            正式接口地址:https://ip:port
        </p>
    </div>
    <div>
        <h2>4. 新增</h2>
        <div>
            <h4 id="4.1">4.1 路径地址：/${tableName}/add</h4>
            <h4 id="4.2">4.2 请求方式：POST</h4>
            <h4 id="4.3">4.3 Content-Type：application/x-www-form-urlencoded</h4>
            <h4 id="4.4">4.4 请求参数</h4>
            <table cellpadding="0" cellspacing="0">
                <thead>
                <tr>
                    <th>参数</th>
                    <th>类型</th>
                    <th>长度</th>
                    <th>说明</th>
                </tr>
                </thead>
                <tbody>
                <#list columns as column>
                    <tr>
                        <td>${column.columnName!''}</td>
                        <td>${column.dataType!''}</td>
                        <td>${column.size!''}</td>
                        <td>${column.columnComment!''}</td>
                    </tr>
                </#list>
                </tbody>

            </table>
            <h4 id="4.5">4.5 响应结果</h4>
            <table cellpadding="0" cellspacing="0">
                <thead>
                <tr>
                    <th>参数</th>
                    <th>类型</th>
                    <th>说明</th>
                </tr>
                </thead>
                <tbody>
                <tr>
                    <td>无</td>
                    <td>无</td>
                    <td>无</td>
                </tr>
                </tbody>

            </table>
        </div>
    </div>
    <div>
        <h2>5. 删除</h2>
        <div>
            <h4 id="5.1">5.1 路径地址：/${tableName}/del</h4>
            <h4 id="5.2">5.2 请求方式：GET</h4>
            <h4 id="5.3">5.3 Content-Type：无</h4>
            <h4 id="5.4">5.4 请求参数</h4>
            <table cellpadding="0" cellspacing="0">
                <thead>
                <tr>
                    <th>参数</th>
                    <th>类型</th>
                    <th>长度</th>
                    <th>说明</th>
                </tr>
                </thead>
                <tbody>
                <tr>
                    <td>id</td>
                    <td>varchar</td>
                    <td>32</td>
                    <td>业务主键</td>
                </tr>
                </tbody>

            </table>
            <h4 id="5.5">5.5 响应结果</h4>
            <table cellpadding="0" cellspacing="0">
                <thead>
                <tr>
                    <th>参数</th>
                    <th>类型</th>
                    <th>说明</th>
                </tr>
                </thead>
                <tbody>
                <tr>
                    <td>无</td>
                    <td>无</td>
                    <td>无</td>
                </tr>
                </tbody>

            </table>
        </div>
    </div>
    <div>
        <h2>6. 修改</h2>
        <div>
            <h4 id="6.1">6.1 路径地址：/${tableName}/update</h4>
            <h4 id="6.2">6.2 请求方式：POST</h4>
            <h4 id="6.3">6.3 Content-Type：application/x-www-form-urlencoded</h4>
            <h4 id="6.4">6.4 请求参数</h4>
            <table cellpadding="0" cellspacing="0">
                <thead>
                <tr>
                    <th>参数</th>
                    <th>类型</th>
                    <th>长度</th>
                    <th>说明</th>
                </tr>
                </thead>
                <tbody>
                <#list columns as column>
                    <tr>
                        <td>${column.columnName!''}</td>
                        <td>${column.dataType!''}</td>
                        <td>${column.size!''}</td>
                        <td>${column.columnComment!''}</td>
                    </tr>
                </#list>
                </tbody>

            </table>
            <h4 id="6.5">6.5 响应结果</h4>
            <table cellpadding="0" cellspacing="0">
                <thead>
                <tr>
                    <th>参数</th>
                    <th>类型</th>
                    <th>说明</th>
                </tr>
                </thead>
                <tbody>
                <tr>
                    <td>无</td>
                    <td>无</td>
                    <td>无</td>
                </tr>
                </tbody>

            </table>
        </div>
    </div>
    <div>
        <h2>7. 单条查询</h2>
        <div>
            <h4 id="7.1">7.1 路径地址：/${tableName}/query/u</h4>
            <h4 id="7.2">7.2 请求方式：GET</h4>
            <h4 id="7.3">7.3 Content-Type：无</h4>
            <h4 id="7.4">7.4 请求参数</h4>
            <table cellpadding="0" cellspacing="0">
                <thead>
                <tr>
                    <th>参数</th>
                    <th>类型</th>
                    <th>长度</th>
                    <th>说明</th>
                </tr>
                </thead>
                <tbody>
                <#list columns as column>
                    <tr>
                        <td>${column.columnName!''}</td>
                        <td>${column.dataType!''}</td>
                        <td>${column.size!''}</td>
                        <td>${column.columnComment!''}</td>
                    </tr>
                </#list>
                </tbody>

            </table>
            <h4 id="7.5">7.5 响应结果</h4>
            <table cellpadding="0" cellspacing="0">
                <thead>
                <tr>
                    <th>参数</th>
                    <th>类型</th>
                    <th>说明</th>
                </tr>
                </thead>
                <tbody>
                <#list columns as column>
                    <tr>
                        <td>${column.columnName!''}</td>
                        <td>${column.javaType!''}</td>
                        <td>${column.columnComment!''}</td>
                    </tr>
                </#list>
                </tbody>

            </table>
        </div>
    </div>
    <div>
        <h2>8. 多条查询</h2>
        <div>
            <h4 id="8.1">8.1 路径地址：/${tableName}/query</h4>
            <h4 id="8.2">8.2 请求方式：GET</h4>
            <h4 id="8.3">8.3 Content-Type：无</h4>
            <h4 id="8.4">8.4 请求参数</h4>
            <table cellpadding="0" cellspacing="0">
                <thead>
                <tr>
                    <th>参数</th>
                    <th>类型</th>
                    <th>长度</th>
                    <th>说明</th>
                </tr>
                </thead>
                <tbody>
                <#list columns as column>
                    <tr>
                        <td>${column.columnName!''}</td>
                        <td>${column.dataType!''}</td>
                        <td>${column.size!''}</td>
                        <td>${column.columnComment!''}</td>
                    </tr>
                </#list>
                </tbody>

            </table>
            <h4 id="8.5">8.5 响应结果</h4>
            <table cellpadding="0" cellspacing="0">
                <thead>
                <tr>
                    <th>参数</th>
                    <th>类型</th>
                    <th>说明</th>
                </tr>
                </thead>
                <tbody>
                <#list columns as column>
                    <tr>
                        <td>${column.columnName!''}</td>
                        <td>${column.javaType!''}</td>
                        <td>${column.columnComment!''}</td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>