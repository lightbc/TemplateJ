<#assign title="${table.getComment()!''}对接文档">
${generator.setFileName("${title}")}
<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>${title}</title>
<style>
body {
font-family: 'Segoe UI', 'Microsoft YaHei', sans-serif;
line-height: 1.6;
max-width: 1000px;
margin: 0 auto;
padding: 20px;
background-color: #f9f9f9;
color: #333;
}

.header {
text-align: center;
margin-bottom: 30px;
padding-bottom: 20px;
border-bottom: 2px solid #4285F4;
}

h1 {
color: #4285F4;
font-size: 2.2rem;
margin-bottom: 10px;
}

h2 {
color: #4285F4;
font-size: 1.6rem;
border-bottom: 1px solid #4285F4;
padding-bottom: 10px;
margin-top: 30px;
margin-bottom: 20px;
}

.api-info {
background-color: #4285F4;
color: white;
padding: 15px;
border-radius: 5px;
margin-bottom: 20px;
display: flex;
align-items: center;
justify-content: space-between;
}

.api-info h3 {
margin: 0;
font-size: 1.2rem;
}

.api-info .info-item {
flex: 1;
text-align: center;
margin: 0 10px;
}

.api-info .info-item span {
display: block;
font-size: 0.9rem;
color: #e0e0e0;
}

.table-container {
background-color: white;
border-radius: 5px;
overflow: hidden;
box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
margin-bottom: 20px;
}

.table-container h3 {
background-color: #4285F4;
color: white;
padding: 10px 15px;
margin: 0;
font-size: 1.2rem;
border-radius: 5px 5px 0 0;
}

h3 a {
text-decoration: none;
color: white;
}

table {
width: 100%;
border-collapse: collapse;
margin: 0;
background-color: white;
}

th,
td {
padding: 12px 15px;
text-align: left;
border-bottom: 1px solid #eee;
}

th {
background-color: #4285F4;
color: white;
font-weight: bold;
text-transform: uppercase;
font-size: 0.9rem;
}

tr:nth-child(even) {
background-color: #f9f9f9;
}

.required {
color: #4285F4;
font-weight: bold;
}

.example {
background-color: #4285F4;
color: white;
padding: 15px;
border-radius: 5px;
margin-bottom: 20px;
font-family: 'Courier New', monospace;
white-space: pre-wrap;
word-wrap: break-word;
}

.example-title {
font-size: 1.2rem;
margin-bottom: 10px;
color: #e0e0e0;
}

.error-table {
background-color: #ffeb3b;
color: #333;
border-radius: 5px;
padding: 15px;
margin-bottom: 20px;
}

.error-table h3 {
color: #333;
margin-bottom: 10px;
font-size: 1.2rem;
border-bottom: 1px solid #333;
padding-bottom: 5px;
}

.error-table table {
width: 100%;
border-collapse: collapse;
margin: 0;
background-color: #fff8e6;
}

.error-table th,
.error-table td {
padding: 8px 12px;
text-align: left;
border-bottom: 1px solid #ffeb3b;
}

.error-table th {
background-color: #ffeb3b;
color: #333;
font-weight: bold;
text-transform: uppercase;
font-size: 0.9rem;
}

.error-table tr:nth-child(even) {
background-color: #fff8e6;
}

.footer {
text-align: center;
margin-top: 30px;
padding: 20px;
background-color: #4285F4;
color: white;
border-radius: 5px;
font-size: 0.9rem;
}

.footer a {
color: white;
text-decoration: none;
font-weight: bold;
margin: 0 10px;
}

.footer a:hover {
text-decoration: underline;
}

#catolog a {
color: #4285F4;
text-decoration: none;
}
</style>
</head>
<body>
<div class="header">
<h1>${title}</h1>
<p>版本：${version} | 最后更新：${date}</p>
</div>

<div id="catolog">
<h3>
<a href="#first">1、新增批量数据</a>
</h3>
<h3>
<a href="#second">2、新增数据</a>
</h3>
<h3>
<a href="#three">3、删除数据</a>
</h3>
<h3>
<a href="#four">4、修改数据</a>
</h3>
<h3>
<a href="#five">5、主键查询</a>
</h3>
<h3>
<a href="#six">6、条件查询</a>
</h3>
</div>

<div id="first" class="api-single">
<div class="api-info">
<div class="info-item">
<h3>
<a href="#catolog">新增批量数据</a>
</h3>
<span>功能：批量新增数据</span>
</div>
<div class="info-item">
<h3>接口地址</h3>
<span>/${tableName}/add/batch</span>
</div>
<div class="info-item">
<h3>请求方式</h3>
<span>POST</span>
</div>
<div class="info-item">
<h3>请求格式</h3>
<span>application/json</span>
</div>
<div class="info-item">
<h3>响应格式</h3>
<span>application/json</span>
</div>
<div class="info-item">
<h3>编码格式</h3>
<span>UTF-8</span>
</div>
</div>

<div class="table-container">
<h3>请求参数</h3>
<table>
<thead>
<tr>
<th>参数名</th>
<th>类型</th>
<th>是否必填</th>
<th>说明</th>
<th>示例值</th>
</tr>
</thead>
<tbody>
<tr>
<td>batchData</td>
<td>String</td>
<td><span class="required">否</span></td>
<td>数据对象</td>
<td>
[
    <#list 0..3 as i>
    {
        <#list table.dataMap as item>
        <#if item.columnName?? && item_index == table.dataMap?size-1>
        "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}"
        <#else>
        "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}",
        </#if>
        </#list>
    }
    <#if i<3>
    ,
    </#if>
    </#list>
]
</td>
</tr>
</tbody>
</table>
</div>

<div class="table-container">
<h3>响应数据</h3>
<table>
<thead>
<tr>
<th>字段名</th>
<th>类型</th>
<th>说明</th>
<th>示例值</th>
</tr>
</thead>
<tbody>
<tr>
<td>code</td>
<td>Integer</td>
<td>响应码(200成功/900失败)</td>
<td>200</td>
</tr>
<tr>
<td>msg</td>
<td>String</td>
<td>提示信息</td>
<td>"成功"</td>
</tr>
<tr>
<td>data</td>
<td>Object</td>
<td>返回数据</td>
<td></td>
</tr>
</tbody>
</table>
</div>

<div class="example">
<div class="example-title">请求示例</div>
<pre>
[
    <#list 0..3 as i>
    {
        <#list table.dataMap as item>
        <#if item.columnName?? && item_index == table.dataMap?size-1>
        "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}"
        <#else>
        "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}",
        </#if>
        </#list>
    }
    <#if i<3>
    ,
    </#if>
    </#list>
]
</pre>
</div>

<div class="example">
<div class="example-title">响应示例</div>
<pre>
{
    "code": 200,
    "msg": "成功",
    "data": null
}
</pre>
</div>

<div class="error-table">
<h3>错误码说明</h3>
<table>
<thead>
<tr>
<th>错误码</th>
<th>说明</th>
<th>解决方案</th>
</tr>
</thead>
<tbody>
<tr>
<td>900</td>
<td>系统运行时自定义异常</td>
<td>根据异常返回描述检查</td>
</tr>
</tbody>
</table>
</div>
</div>

<div id="second" class="api-single">
<div class="api-info">
<div class="info-item">
<h3>
<a href="#catolog">新增数据</a>
</h3>
<span>功能：单条数据新增</span>
</div>
<div class="info-item">
<h3>接口地址</h3>
<span>/${tableName}/add</span>
</div>
<div class="info-item">
<h3>请求方式</h3>
<span>POST</span>
</div>
<div class="info-item">
<h3>请求格式</h3>
<span>application/json</span>
</div>
<div class="info-item">
<h3>响应格式</h3>
<span>application/json</span>
</div>
<div class="info-item">
<h3>编码格式</h3>
<span>UTF-8</span>
</div>
</div>

<div class="table-container">
<h3>请求参数</h3>
<table>
<thead>
<tr>
<th>参数名</th>
<th>类型</th>
<th>是否必填</th>
<th>说明</th>
<th>示例值</th>
</tr>
</thead>
<tbody>
<tr>
<td>add</td>
<td>String</td>
<td><span class="required">否</span></td>
<td>新增数据对象</td>
<td>
{
    <#list table.dataMap as item>
    <#if item.columnName?? && item_index == table.dataMap?size-1>
    "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}"
    <#else>
    "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}",
    </#if>
    </#list>
}
</td>
</tr>
</tbody>
</table>
</div>

<div class="table-container">
<h3>响应数据</h3>
<table>
<thead>
<tr>
<th>字段名</th>
<th>类型</th>
<th>说明</th>
<th>示例值</th>
</tr>
</thead>
<tbody>
<tr>
<td>code</td>
<td>Integer</td>
<td>响应码(200成功/900失败)</td>
<td>200</td>
</tr>
<tr>
<td>msg</td>
<td>String</td>
<td>提示信息</td>
<td>"成功"</td>
</tr>
<tr>
<td>data</td>
<td>Object</td>
<td>返回数据</td>
<td></td>
</tr>
</tbody>
</table>
</div>

<div class="example">
<div class="example-title">请求示例</div>
<pre>
{
    <#list table.dataMap as item>
    <#if item.columnName?? && item_index == table.dataMap?size-1>
    "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}"
    <#else>
    "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}",
    </#if>
    </#list>
}
</pre>
</div>

<div class="example">
<div class="example-title">响应示例</div>
<pre>
{
    "code": 200,
    "msg": "成功",
    "data": null
}
</pre>
</div>

<div class="error-table">
<h3>错误码说明</h3>
<table>
<thead>
<tr>
<th>错误码</th>
<th>说明</th>
<th>解决方案</th>
</tr>
</thead>
<tbody>
<tr>
<td>900</td>
<td>系统运行时自定义异常</td>
<td>根据异常返回描述检查</td>
</tr>
</tbody>
</table>
</div>
</div>

<div id="three" class="api-single">
<div class="api-info">
<div class="info-item">
<h3>
<a href="#catolog">删除数据</a>
</h3>
<span>功能：删除指定主键数据</span>
</div>
<div class="info-item">
<h3>接口地址</h3>
<span>/${tableName}/del/{${pk}}</span>
</div>
<div class="info-item">
<h3>请求方式</h3>
<span>POST</span>
</div>
<div class="info-item">
<h3>请求格式</h3>
<span></span>
</div>
<div class="info-item">
<h3>响应格式</h3>
<span>application/json</span>
</div>
<div class="info-item">
<h3>编码格式</h3>
<span>UTF-8</span>
</div>
</div>

<div class="table-container">
<h3>请求参数</h3>
<table>
<thead>
<tr>
<th>参数名</th>
<th>类型</th>
<th>是否必填</th>
<th>说明</th>
<th>示例值</th>
</tr>
</thead>
<tbody>
<tr>
<td>${pk}</td>
<td>${pkType}</td>
<td><span class="required">是</span></td>
<td>主键</td>
<td>1</td>
</tr>
</tbody>
</table>
</div>

<div class="table-container">
<h3>响应数据</h3>
<table>
<thead>
<tr>
<th>字段名</th>
<th>类型</th>
<th>说明</th>
<th>示例值</th>
</tr>
</thead>
<tbody>
<tr>
<td>code</td>
<td>Integer</td>
<td>响应码(200成功/900失败)</td>
<td>200</td>
</tr>
<tr>
<td>msg</td>
<td>String</td>
<td>提示信息</td>
<td>"成功"</td>
</tr>
<tr>
<td>data</td>
<td>Object</td>
<td>返回数据</td>
<td></td>
</tr>
</tbody>
</table>
</div>

<div class="example">
<div class="example-title">请求示例</div>
<pre>
[protocol]://[host]:[port]/${tableName}/del/{${pk}}
</pre>
</div>

<div class="example">
<div class="example-title">响应示例</div>
<pre>
{
    "code": 200,
    "msg": "成功",
    "data": null
}
</pre>
</div>

<div class="error-table">
<h3>错误码说明</h3>
<table>
<thead>
<tr>
<th>错误码</th>
<th>说明</th>
<th>解决方案</th>
</tr>
</thead>
<tbody>
<tr>
<td>900</td>
<td>系统运行时自定义异常</td>
<td>根据异常返回描述检查</td>
</tr>
</tbody>
</table>
</div>
</div>

<div id="four" class="api-single">
<div class="api-info">
<div class="info-item">
<h3>
<a href="#catolog">修改数据</a>
</h3>
<span>功能：对有误数据进行修正</span>
</div>
<div class="info-item">
<h3>接口地址</h3>
<span>/${tableName}/update</span>
</div>
<div class="info-item">
<h3>请求方式</h3>
<span>POST</span>
</div>
<div class="info-item">
<h3>请求格式</h3>
<span>application/json</span>
</div>
<div class="info-item">
<h3>响应格式</h3>
<span>application/json</span>
</div>
<div class="info-item">
<h3>编码格式</h3>
<span>UTF-8</span>
</div>
</div>

<div class="table-container">
<h3>请求参数</h3>
<table>
<thead>
<tr>
<th>参数名</th>
<th>类型</th>
<th>是否必填</th>
<th>说明</th>
<th>示例值</th>
</tr>
</thead>
<tbody>
<tr>
<td>update</td>
<td>String</td>
<td><span class="required">否</span></td>
<td>更新数据对象</td>
<td>
{
    <#list table.dataMap as item>
    <#if item.columnName?? && item_index == table.dataMap?size-1>
    "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}"
    <#else>
    "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}",
    </#if>
    </#list>
}
</td>
</tr>
</tbody>
</table>
</div>

<div class="table-container">
<h3>响应数据</h3>
<table>
<thead>
<tr>
<th>字段名</th>
<th>类型</th>
<th>说明</th>
<th>示例值</th>
</tr>
</thead>
<tbody>
<tr>
<td>code</td>
<td>Integer</td>
<td>响应码(200成功/900失败)</td>
<td>200</td>
</tr>
<tr>
<td>msg</td>
<td>String</td>
<td>提示信息</td>
<td>"成功"</td>
</tr>
<tr>
<td>data</td>
<td>Object</td>
<td>返回数据</td>
<td></td>
</tr>
</tbody>
</table>
</div>

<div class="example">
<div class="example-title">请求示例</div>
<pre>
{
    <#list table.dataMap as item>
    <#if item.columnName?? && item_index == table.dataMap?size-1>
    "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}"
    <#else>
    "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}",
    </#if>
    </#list>
}
</pre>
</div>

<div class="example">
<div class="example-title">响应示例</div>
<pre>
{
    "code": 200,
    "msg": "成功",
    "data": null
}
</pre>
</div>

<div class="error-table">
<h3>错误码说明</h3>
<table>
<thead>
<tr>
<th>错误码</th>
<th>说明</th>
<th>解决方案</th>
</tr>
</thead>
<tbody>
<tr>
<td>900</td>
<td>系统运行时自定义异常</td>
<td>根据异常返回描述检查</td>
</tr>
</tbody>
</table>
</div>
</div>

<div id="five" class="api-single">
<div class="api-info">
<div class="info-item">
<h3>
<a href="#catolog">主键查询</a>
</h3>
<span>功能：通过主键查询数据信息</span>
</div>
<div class="info-item">
<h3>接口地址</h3>
<span>/${tableName}/query/{${pk}}</span>
</div>
<div class="info-item">
<h3>请求方式</h3>
<span>GET</span>
</div>
<div class="info-item">
<h3>请求格式</h3>
<span></span>
</div>
<div class="info-item">
<h3>响应格式</h3>
<span>application/json</span>
</div>
<div class="info-item">
<h3>编码格式</h3>
<span>UTF-8</span>
</div>
</div>

<div class="table-container">
<h3>请求参数</h3>
<table>
<thead>
<tr>
<th>参数名</th>
<th>类型</th>
<th>是否必填</th>
<th>说明</th>
<th>示例值</th>
</tr>
</thead>
<tbody>
<tr>
<td>${pk}</td>
<td>${pkType}</td>
<td><span class="required">是</span></td>
<td>主键</td>
<td>1</td>
</tr>
</tbody>
</table>
</div>

<div class="table-container">
<h3>响应数据</h3>
<table>
<thead>
<tr>
<th>字段名</th>
<th>类型</th>
<th>说明</th>
<th>示例值</th>
</tr>
</thead>
<tbody>
<tr>
<td>code</td>
<td>Integer</td>
<td>响应码(200成功/900失败)</td>
<td>200</td>
</tr>
<tr>
<td>msg</td>
<td>String</td>
<td>提示信息</td>
<td>"成功"</td>
</tr>
<tr>
<td>data</td>
<td>Object</td>
<td>返回数据</td>
<td></td>
</tr>
</tbody>
</table>
</div>

<div class="example">
<div class="example-title">请求示例</div>
<pre>
[protocol]://[host]:[port]/${tableName}/query/{${pk}}
</pre>
</div>

<div class="example">
<div class="example-title">响应示例</div>
<pre>
{
    "code": 200,
    "msg": "成功",
    "data": {
        <#list table.dataMap as item>
        <#if item.columnName?? && item_index == table.dataMap?size-1>
        "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}"
        <#else>
        "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}",
        </#if>
        </#list>
    }
}
</pre>
</div>

<div class="error-table">
<h3>错误码说明</h3>
<table>
<thead>
<tr>
<th>错误码</th>
<th>说明</th>
<th>解决方案</th>
</tr>
</thead>
<tbody>
<tr>
<td>900</td>
<td>系统运行时自定义异常</td>
<td>根据异常返回描述检查</td>
</tr>
</tbody>
</table>
</div>
</div>

<div id="six" class="api-single">
<div class="api-info">
<div class="info-item">
<h3>
<a href="#catolog">条件查询</a>
</h3>
<span>功能：根据条件查询多条数据</span>
</div>
<div class="info-item">
<h3>接口地址</h3>
<span>/${tableName}/query</span>
</div>
<div class="info-item">
<h3>请求方式</h3>
<span>POST</span>
</div>
<div class="info-item">
<h3>请求格式</h3>
<span>application/json</span>
</div>
<div class="info-item">
<h3>响应格式</h3>
<span>application/json</span>
</div>
<div class="info-item">
<h3>编码格式</h3>
<span>UTF-8</span>
</div>
</div>

<div class="table-container">
<h3>请求参数</h3>
<table>
<thead>
<tr>
<th>参数名</th>
<th>类型</th>
<th>是否必填</th>
<th>说明</th>
<th>示例值</th>
</tr>
</thead>
<tbody>
<tr>
<td>query</td>
<td>String</td>
<td><span class="required">否</span></td>
<td>查询条件</td>
<td>
{
    <#list table.dataMap as item>
    <#if item.columnName?? && item_index == table.dataMap?size-1>
    "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}"
    <#else>
    "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}",
    </#if>
    </#list>
}
</td>
</tr>
</tbody>
</table>
</div>

<div class="table-container">
<h3>响应数据</h3>
<table>
<thead>
<tr>
<th>字段名</th>
<th>类型</th>
<th>说明</th>
<th>示例值</th>
</tr>
</thead>
<tbody>
<tr>
<td>code</td>
<td>Integer</td>
<td>响应码(200成功/900失败)</td>
<td>200</td>
</tr>
<tr>
<td>msg</td>
<td>String</td>
<td>提示信息</td>
<td>"成功"</td>
</tr>
<tr>
<td>data</td>
<td>Object</td>
<td>返回数据</td>
<td>
[
    <#list 0..3 as i>
    {
        <#list table.dataMap as item>
        <#if item.columnName?? && item_index == table.dataMap?size-1>
        "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}"
        <#else>
        "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}",
        </#if>
        </#list>
    }
    <#if i<3>
    ,
    </#if>
    </#list>
]
</td>
</tr>
</tbody>
</table>
</div>

<div class="example">
<div class="example-title">请求示例</div>
<pre>
{
    <#list table.dataMap as item>
    <#if item.columnName?? && item_index == table.dataMap?size-1>
    "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}"
    <#else>
    "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}",
    </#if>
    </#list>
}
</pre>
</div>

<div class="example">
<div class="example-title">响应示例</div>
<pre>
{
    "code": 200,
    "msg": "成功",
    "data": [
        <#list 0..3 as i>
            {
                <#list table.dataMap as item>
                <#if item.columnName?? && item_index == table.dataMap?size-1>
                "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}"
                <#else>
                "${tools.toLowerCamelCase("${item.columnName}","_")}": "${item.columnComment}",
                </#if>
                </#list>
            }
            <#if i<3>
            ,
            </#if>
        </#list>
    ]
}
</pre>
</div>

<div class="error-table">
<h3>错误码说明</h3>
<table>
<thead>
<tr>
<th>错误码</th>
<th>说明</th>
<th>解决方案</th>
</tr>
</thead>
<tbody>
<tr>
<td>900</td>
<td>系统运行时自定义异常</td>
<td>根据异常返回描述检查</td>
</tr>
</tbody>
</table>
</div>
</div>

</body>
</html>