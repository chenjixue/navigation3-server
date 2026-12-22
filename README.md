# navigation3-admin 环境与 Swagger 使用说明

## 友情提示

### 项目来源与致谢

本项目基于优秀开源项目 [mall](https://github.com/macrozheng/mall) 进行二次开发。

感谢原作者 macrozheng 提供的优秀项目及其开源贡献。本项目在原项目的基础上，根据实际需求进行了大幅度精简、重构与功能调整，保留并改造了部分原有实现，以降低重复开发成本。

原项目采用 Apache License 2.0 许可证。本项目涉及原项目的代码及衍生部分，遵循其原有许可证要求。

- 原项目地址：[macrozheng/mall](https://github.com/macrozheng/mall)
- 原项目许可证：[Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0)


## 1. 说明

本文档用于指导本项目的本地运行准备，主要包含以下内容：

1. 安装 MySQL 5.7
2. 导入项目数据库 SQL 文件
3. 启动 `navigation3-admin`
4. 使用 Swagger 文档调试接口

## 2. 环境要求

- JDK 17
- Maven 或项目自带 Maven Wrapper
- MySQL 5.7
- 推荐使用 IntelliJ IDEA 启动项目


## 3. 安装 MySQL 5.7

可以使用官方安装包或 ZIP 免安装版，版本建议使用 `MySQL 5.7.x`。

安装完成后请确认：

- MySQL 服务已启动
- 能正常使用 `root` 账号登录
- 已知数据库端口

当前项目配置的数据库连接信息位于：

- [navigation3-admin/src/main/resources/application.yml](file:///c:/serverProject/navigation3-server/navigation3-admin/src/main/resources/application.yml)

默认配置如下：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3308/navigation?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&useSSL=false
    username: root
    password: root
```

也就是说，项目默认使用：

- 主机：`localhost`
- 端口：`3308`
- 数据库名：`navigation`
- 用户名：`root`
- 密码：`root`

如果你的 MySQL 不是 `3308`，比如使用默认的 `3306`，请把 `application.yml` 中的数据库连接地址改成对应端口。


## 4. 创建数据库

登录 MySQL 后执行：

```sql
CREATE DATABASE navigation DEFAULT CHARACTER SET utf8;
```


## 5. 导入 SQL 文件

项目根目录已经提供数据库脚本：

- [navigation.sql](file:///c:/serverProject/navigation3-server/navigation.sql)

该文件头部信息显示：

- Source Server Version: `5.7.44`
- Source Schema: `navigation`
- Source Host: `localhost:3308`

### 5.1 命令行导入

在 PowerShell 中执行：

```powershell
mysql -h 127.0.0.1 -P 3308 -u root -p navigation < "c:\serverProject\navigation3-server\navigation.sql"
```

输入密码后等待导入完成即可。

如果你的 MySQL 端口是 `3306`，请把 `-P 3308` 改成 `-P 3306`。

### 5.2 使用 Navicat / DataGrip 导入

1. 连接 MySQL 5.7
2. 新建数据库 `navigation`
3. 打开 SQL 文件 [navigation.sql](file:///c:/serverProject/navigation3-server/navigation.sql)
4. 选择 `navigation` 数据库执行整份脚本


## 6. 初始账号

SQL 文件中已包含后台管理员账号数据，默认可使用以下账号登录：

- 用户名：`admin`
- 密码：`macro123`

这个账号也已经配置为 Swagger 登录调试默认值。


## 7. 启动项目

启动类位置：

- [Navigation3AdminApplication.java](file:///c:/serverProject/navigation3-server/navigation3-admin/src/main/java/com/example/navigation3/admin/Navigation3AdminApplication.java)

服务端口配置：

```yaml
server:
  port: 9080
```

启动成功后，服务地址为：

```text
http://localhost:9080
```


## 8. Swagger 文档访问

当前项目已经接入 SpringDoc / Swagger UI。

可访问地址：

- Swagger UI: `http://localhost:9080/swagger-ui/`
- 备用地址：`http://localhost:9080/swagger-ui/index.html`
- OpenAPI JSON：`http://localhost:9080/v3/api-docs`

如果打开 Swagger 页面时出现 `403`：

1. 先确认项目是否已经重启到最新代码
2. 再确认访问地址是否为 `/swagger-ui/` 或 `/swagger-ui/index.html`
3. 确认 `navigation3-admin` 已正常启动且端口为 `9080`


## 9. 使用 Swagger 调试接口

### 9.1 登录接口

登录接口：

- `POST /admin/login`

Swagger 中已经预置默认参数：

- `username = admin`
- `password = macro123`

点击 `Try it out` 后直接执行即可。

### 9.2 获取 Token

登录成功后，返回结果中会包含：

- `token`
- `tokenHead`

通常会得到类似结果：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "xxx",
    "tokenHead": "Bearer "
  }
}
```

### 9.3 调用其他接口

除登录接口外，其余接口在 Swagger 中已预置请求头参数：

```text
Authorization: Bearer 
```

你只需要把登录返回的 `token` 拼接到后面即可，例如：

```text
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
```

然后就可以继续访问例如：

- `GET /admin/info`


## 10. 常见问题

### 10.1 数据库连接失败

请重点检查：

- MySQL 是否启动
- 端口是否与 `application.yml` 一致
- 用户名密码是否正确
- `navigation` 数据库是否已创建并导入 SQL

### 10.2 Swagger 打开 403

请重点检查：

- 是否使用了正确地址：`/swagger-ui/`
- 是否重启了项目
- 当前运行的是否是最新编译结果

### 10.3 登录失败

请重点检查：

- 数据库是否导入成功
- `ums_admin` 表是否有 `admin` 用户
- 密码是否使用 `macro123`


## 11. 相关文件

- 配置文件：[navigation3-admin/src/main/resources/application.yml](file:///c:/serverProject/navigation3-server/navigation3-admin/src/main/resources/application.yml)
- 数据库脚本：[navigation.sql](file:///c:/serverProject/navigation3-server/navigation.sql)
- 启动类：[Navigation3AdminApplication.java](file:///c:/serverProject/navigation3-server/navigation3-admin/src/main/java/com/example/navigation3/admin/Navigation3AdminApplication.java)
- Swagger 配置：[OpenApiConfig.java](file:///c:/serverProject/navigation3-server/navigation3-admin/src/main/java/com/example/navigation3/admin/config/OpenApiConfig.java)
