# Rainio Mall - 分布式微服务电商平台

## 项目概述

**Rainio Mall** 是一个基于 Spring Cloud + Spring Boot 3 的现代化分布式微服务电商平台技术项目学习。

## 关键特性

### 1. 微服务架构设计
**技术特点**：采用 Spring Cloud Alibaba 生态，支持服务注册发现（Nacos）、配置中心、熔断器等，使用 OpenFeign 进行服务间通信。

### 2. 分布式事务支持
**技术特点**：集成 Seata 分布式事务框架，实现跨服务的数据一致性保证，使用 `@GlobalTransactional` 注解简化事务管理。

### 3. 多级缓存策略
**技术特点**：基于 JetCache + Redis + Caffeine 实现本地与远程两级缓存，支持缓存预热、过期策略、广播刷新等高级特性。

### 4. 统一身份认证
**技术特点**：集成 Sa-Token 轻量级权限认证框架，实现登录认证、权限控制、会话管理等功能，支持 Gateway 全局过滤器鉴权。

### 5. 分布式锁机制
**技术特点**：基于 Redisson 实现分布式锁，提供注解式分布式锁（`@DistributedLock`），支持可重入、公平锁、自动续期等特性。

## 安装说明

### 环境要求

| 组件 | 版本要求 | 说明 |
|------|------|------|
| JDK | 17+  | 项目使用 Java 17 编译运行 |
| Maven | 3.8+ | 项目构建工具 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 7.0+ | 缓存与分布式锁 |
| Nacos | 3.x  | 服务注册发现与配置中心 |

### 前置依赖

#### 1. 安装 MySQL
```bash
# Windows (使用 Chocolatey)
choco install mysql

# 或使用官方安装包
# 下载地址: https://dev.mysql.com/downloads/mysql/
```

#### 2. 安装 Redis
```bash
# Windows (使用 Chocolatey)
choco install redis

# 或使用 Memurai (Windows 替代方案)
# 下载地址: https://www.memurai.com/get-memurai
```

#### 3. 安装 Nacos
```bash
# 下载 Nacos
wget https://github.com/alibaba/nacos/releases/download/2.3.0/nacos-server-2.3.0.zip

# 解压并启动
unzip nacos-server-2.3.0.zip
cd nacos/bin
./startup.cmd -m standalone
```

### 分步安装步骤

#### 步骤 1：克隆项目
```bash
git clone <repository-url>
cd rainio-mall
```

#### 步骤 2：配置数据库
创建以下数据库：
```sql
CREATE DATABASE rainio_mall_user_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE rainio_mall_ad_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE rainio_mall_product_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

#### 步骤 3：修改配置文件
修改 `nacos-config-data/` 目录下的配置文件，更新数据库连接信息、Redis 地址、Nacos 地址等。

#### 步骤 4：将配置导入 Nacos
登录 Nacos 控制台（默认：http://localhost:8848/nacos，账号密码：nacos/nacos），依次导入 `nacos-config-data/` 目录下的所有配置文件。

#### 步骤 5：编译项目
```bash
mvn clean install -DskipTests
```

#### 步骤 6：启动服务
按以下顺序启动各个服务：
1. rainio-mall-gateway
2. rainio-mall-user-service
3. rainio-mall-ad-service
4. rainio-mall-product-service
5. rainio-mall-verify-server
6. rainio-mall-middleware-modules

## 配置指南

### 核心配置参数

#### 1. Nacos 配置
```yaml
spring:
  cloud:
    nacos:
      discovery:
        server-addr: 127.0.0.1:8848  # Nacos 服务器地址
        namespace: public              # 命名空间
        group: DEFAULT_GROUP          # 配置分组
      config:
        server-addr: 127.0.0.1:8848
        file-extension: yaml
```

#### 2. 数据库配置
```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/db_name?useUnicode=true&characterEncoding=utf-8&serverTimezone=UTC
    username: root
    password: root
```

#### 3. Redis 配置
```yaml
spring:
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      password: 123
      database: 0
      timeout: 10s
```

#### 4. Sa-Token 认证配置
```yaml
sa-token:
  token-name: satoken          # Token 名称
  timeout: 2592000             # Token 有效期（秒），默认30天
  active-timeout: -1            # Token 活跃超时，-1表示不限制
  is-concurrent: true           # 是否允许同一账号多地同时登录
  token-style: uuid             # Token 风格
```

#### 5. JetCache 缓存配置
```yaml
jetcache:
  statIntervalMinutes: 0         # 统计间隔，0表示不统计
  areaInCacheName: false         # 是否把 cacheName 作为远程缓存 key 前缀
  local:
    default:
      limit: 100                 # 本地缓存数量限制
      type: caffeine             # 本地缓存类型
      expireAfterWrite: 1800s    # 本地缓存过期时间
  remote:
    default:
      type: redis.lettuce        # 远程缓存类型
      valueEncoder: kryo5        # 值序列化方式
      valueDecoder: kryo5
```

### 使用场景
- **开发环境**：使用本地 MySQL、Redis、Nacos
- **测试环境**：使用测试环境专用数据库和缓存
- **生产环境**：配置高可用集群，启用安全策略

## 使用示例

### 示例 1：用户注册与登录

#### 注册接口
```bash
curl -X POST http://localhost:8989/api/v1/user/register \
  -H "Content-Type: application/json" \
  -d '{"userName":"testuser","password":"123456","email":"test@example.com"}'
```

#### 登录接口
```bash
curl -X POST "http://localhost:8989/api/v1/user/login?userName=testuser&password=123456"
```

#### 响应示例
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "timestamp": 1738426052000
}
```

### 示例 2：获取轮播图列表

#### 获取所有轮播图
```bash
curl -X GET http://localhost:8989/api/v1/carousel/listAll \
  -H "satoken: your_token_here"
```

#### 分页查询
```bash
curl -X GET "http://localhost:8989/api/v1/carousel/listByPage?pageIndex=1&pageSize=10" \
  -H "satoken: your_token_here"
```

### 示例 3：商品库存扣减

#### 查询商品库存
```bash
curl -X GET http://localhost:8989/api/v1/product-stock/get/1 \
  -H "satoken: your_token_here"
```

#### 扣减库存
```bash
curl -X POST "http://localhost:8989/api/v1/product-stock/deductStock?productId=1&num=5" \
  -H "satoken: your_token_here"
```

## API 文档

### 全局返回格式

所有 API 统一返回以下格式：

| 字段 | 类型 | 说明 |
|------|------|------|
| code | Integer | 状态码，200 表示成功 |
| msg | String | 提示信息 |
| data | T | 业务数据，泛型类型 |
| timestamp | Long | 时间戳 |

### 用户服务 API

#### 1. 用户注册
- **接口**：`POST /api/v1/user/register`
- **参数**：
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | userName | String | 是 | 用户名 |
  | password | String | 是 | 密码 |
  | email | String | 否 | 邮箱 |
- **返回值**：`Result<String>`
- **错误码**：
  - 400：参数错误
  - 500：注册失败

#### 2. 用户登录
- **接口**：`POST /api/v1/user/login`
- **参数**：
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | userName | String | 是 | 用户名 |
  | password | String | 是 | 密码 |
- **返回值**：`Result<String>`（Token）
- **错误码**：
  - 401：用户名或密码错误

#### 3. 退出登录
- **接口**：`POST /api/v1/user/logout`
- **参数**：无
- **返回值**：`Result<String>`

#### 4. 获取用户信息
- **接口**：`GET /api/v1/user/get/{id}`
- **参数**：
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | id | Long | 是 | 用户ID |
- **返回值**：`Result<UserDTO>`

### 广告服务 API

#### 1. 获取单个轮播图
- **接口**：`GET /api/v1/carousel/get/{id}`
- **参数**：
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | id | Integer | 是 | 轮播图ID |
- **返回值**：`Result<BmgCarouselDTO>`

#### 2. 分页查询轮播图
- **接口**：`GET /api/v1/carousel/listByPage`
- **参数**：
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | pageIndex | Long | 是 | 页码 |
  | pageSize | Long | 是 | 每页大小 |
- **返回值**：`Result<List<BmgCarouselDTO>>`

#### 3. 获取所有轮播图
- **接口**：`GET /api/v1/carousel/listAll`
- **参数**：无
- **返回值**：`Result<List<BmgCarouselDTO>>`

#### 4. 保存或更新轮播图
- **接口**：`POST /api/v1/carousel/saveOrUpdate`
- **参数**：`BmgCarouselDTO` 对象
- **返回值**：`Result<String>`

#### 5. 删除轮播图
- **接口**：`POST /api/v1/carousel/deleteById`
- **参数**：
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | id | Integer | 是 | 轮播图ID |
- **返回值**：`Result<String>`

### 商品库存服务 API

#### 1. 获取商品库存
- **接口**：`GET /api/v1/product-stock/get/{productId}`
- **参数**：
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | productId | Long | 是 | 商品ID |
- **返回值**：`Result<ProductStock>`

#### 2. 扣减库存
- **接口**：`POST /api/v1/product-stock/deductStock`
- **参数**：
  | 参数 | 类型 | 必填 | 说明 |
  |------|------|------|------|
  | productId | Long | 是 | 商品ID |
  | num | Integer | 是 | 扣减数量 |
- **返回值**：`Result<String>`

### Swagger 文档
各服务启动后，可通过以下地址访问 Swagger UI：
- Gateway：http://localhost:8989/swagger-ui.html
- 用户服务：http://localhost:9876/swagger-ui.html
- 广告服务：http://localhost:8080/swagger-ui.html

## 许可证信息

本项目采用 **MIT 许可证**。

### MIT 许可证条款

Copyright (c) 2026 Rainio

特此免费授予任何获得本软件副本和相关文档文件（下称"软件"）的人不受限制地处置该软件的权利，包括不受限制地使用、复制、修改、合并、发布、分发、再许可和/或出售该软件副本，以及允许获得该软件的人被这样做，须符合下列条件：

上述版权声明和本许可声明应包含在该软件的所有副本或实质部分中。

本软件按"原样"提供，不提供任何形式的明示或暗示保证，包括但不限于对适销性、特定用途适用性和非侵权性的保证。在任何情况下，作者或版权持有人均不对因软件或软件使用或其他交易引起的、与之相关的任何索赔、损害或其他责任承担责任，无论是合同诉讼、侵权诉讼还是其他形式的诉讼。

---

**Rainio Mall 团队**
