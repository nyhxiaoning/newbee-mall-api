# 后端系统化开发能力盘点与实现指导

> 分析日期：2026-12-11（Asia/Shanghai）  
> 范围：当前工作树中的 Spring Boot API、配置、MyBatis XML、SQL schema、Redis/Docker 配置及 README/部署说明。  
> 状态含义：**已实现**表示关键路径有代码证据；**部分实现**表示已有机制但有缺口或边界未证明；**未发现证据**表示本次检查范围未找到对应实现，不代表项目之外没有设施。没有运行测试或生产环境验证。

## 结论摘要

项目已经有 Spring MVC 路由、DTO 参数绑定和部分 Bean Validation、统一 `Result` 响应、全局异常处理、MyBatis + HikariCP、Redis 验证码、数据库 Token 登录态、订单事务和分页查询等基础。

尚未形成完整的系统化能力：没有证据显示已接入 Spring Security/RBAC、密码安全哈希、通用限流、面向业务数据的缓存、消息队列/异步 Worker、定时调度、数据库迁移框架、Prometheus/链路追踪/健康端点或优雅停机配置。当前测试目录未发现项目测试用例；本次没有运行测试。

## 五部分现状

### 一、请求入口层

| 能力 | 状态 | 当前实现与证据 | 风险/缺口与实现指导 |
| --- | --- | --- | --- |
| 路由与请求分发 | 已实现（基础） | `api/mall`、`api/admin` Controller 使用 `@RequestMapping`、`@GetMapping`、`@PostMapping` 等；商城和管理端分别有 `/api/v1`、`/manage-api/v1` 前缀；路径变量、查询参数和请求体由 Spring MVC 绑定。 | 不需要自行实现 Trie，Spring MVC 已负责路由表和路径匹配。后续将路径前缀、HTTP 动词、公开/需登录接口整理成 API 约定；补充冲突路由、404/405 与路径参数集成测试。 |
| 中间件/拦截器链 | 部分实现 | `NeeBeeMallWebMvcConfigurer` 注册用户/管理员参数解析器，并配置全局 CORS 和静态资源；用户身份注解解析器在 Controller 方法参数解析阶段触发。 | 未发现统一请求日志、request ID、通用鉴权过滤器、限流组件。认证只在声明对应注解的 Controller 方法生效。将日志/请求 ID 放在 Servlet Filter 或 Spring HandlerInterceptor；把鉴权和角色策略集中到 Spring Security filter chain 或明确的 HandlerInterceptor，避免每个 Controller 漏标。不要把 Koa `next()` 洋葱模型直接搬到 Servlet MVC。 |
| 参数解析与校验 | 部分实现 | `spring-boot-starter-validation` 已依赖；多个 `param` DTO 使用 `@NotNull`、`@Min`、`@Max`、`@NotEmpty`，Controller 部分使用 `@Valid`；上传使用 `MultipartFile`，配置了 10MB 单文件/请求上限。 | 覆盖不均：例如部分管理端更新参数无 `@Valid`，文学编辑相关入参以及查询/批量参数要逐项核对；不能据 DTO 上有注解推定所有接口已执行校验。补齐 DTO 约束与 Controller `@Valid`，嵌套对象加 `@Valid`；文件增加空值、后缀白名单、MIME/文件签名、文件名安全与失败清理。异常响应要返回可读字段错误列表。 |
| 统一响应与错误处理 | 部分实现 | `util/Result` 与 `ResultGenerator` 统一 `resultCode/message/data`；`NewBeeMallExceptionHandler` 捕获绑定、JSON、参数缺失/类型错误、上传超限、数据库与通用异常。 | 自定义业务码和 HTTP status 混用（如 Result 中的 400/413 不必然是 HTTP status）；异常处理器对校验错误只取第一个字段错误；使用 `printStackTrace()`，没有结构化日志和 request ID。定义稳定错误码表，映射恰当 HTTP status，统一错误 DTO；日志用 SLF4J 并记录异常堆栈与 trace/request ID，响应不暴露内部错误。 |

### 二、安全与身份

| 能力 | 状态 | 当前实现与证据 | 风险/缺口与实现指导 |
| --- | --- | --- | --- |
| 认证与授权 | 部分实现 | 管理员和商城用户分别使用数据库 Token 表；`TokenToAdminUserMethodArgumentResolver`、`TokenToMallUserMethodArgumentResolver` 从 `token` Header 查询 Token、校验过期，并对用户检查锁定状态；登录、登出及个人/订单资源归属检查存在。管理员/用户 Token 的过期时间在登录服务中写入。 | 这是数据库 Token 会话，不是 JWT/OAuth2；解析器仅提供身份，未发现角色/权限模型和基于权限的 RBAC 判定。部分接口可能未标注身份参数，例如单文件上传认证注释掉。集中定义公开、登录、管理员角色权限规则；加资源归属验证；补充 Token 随机性、撤销、过期和并发登录策略。若迁移 JWT，需明确刷新/吊销方案，不能只替换令牌格式。 |
| 基础安全防护 | 部分实现 | MyBatis XML 大量使用 `#{}` 参数绑定；CORS 已配置；上传大小受限；接口存在少量购物车数量和业务状态校验。 | 密码采用 MD5 工具/MD5 字段，非 bcrypt/Argon2 等适合密码的慢哈希；未发现 CSRF 策略、XSS 输出编码策略或请求限流。CORS 使用通配 Origin Pattern 且允许 credentials，需确认实际浏览器策略和业务允许来源。上传单文件接口缺认证，文件类型校验不足。改用 BCrypt/Argon2 并设计旧 hash 渐进升级；严格 CORS allowlist；按认证方式决定 CSRF 防护；输出按上下文编码；敏感写接口增加用户/IP/接口级令牌桶或滑动窗口，响应 HTTP 429。 |

### 三、数据层

| 能力 | 状态 | 当前实现与证据 | 风险/缺口与实现指导 |
| --- | --- | --- | --- |
| 数据库访问与 ORM | 部分实现 | MyBatis Mapper 接口/XML 负责 CRUD 和分页 SQL；Spring Boot 默认 DataSource/HikariCP，配置了连接池参数；schema SQL 提供建库结构；订单创建/取消等 Service 方法有 `@Transactional`。 | 当前是 SQL Mapper，不是 ORM；连接池有配置，但没有容量与超时实测证据。未发现 Flyway/Liquibase 迁移目录/依赖，schema 初始化 SQL 不能替代版本迁移。订单库存校验与扣减需要审查 SQL 是否原子条件更新；`saveOrder` 中先读库存再改存在并发售卖风险的可能。为变更引入按版本管理的 Flyway/Liquibase migration；给库存使用 `UPDATE ... SET stock=stock-? WHERE stock>=?` 并检查受影响行；对事务做失败回滚和并发测试；动态排序字段采用白名单。 |
| 缓存 | 部分实现 | 已依赖 Spring Data Redis；`CaptchaServiceImpl` 以带过期时间的 Redis key 保存验证码，校验后删除；有 RedisTemplate 配置和 Docker Redis 配置。 | 当前证据只证明验证码临时存储，并非业务热点缓存；未发现缓存穿透/击穿/雪崩治理、业务 key 规范或 Redis 故障降级。先挑首页分类/商品详情等读多写少数据建立 cache-aside：定义 key、TTL 抖动、空值短缓存、更新后失效；热点重建用互斥/逻辑过期；设置 Redis 超时与降级，并验证 Redis 故障时数据库保护。不要把 Redis 作为唯一事实来源。 |

### 四、并发与异步

| 能力 | 状态 | 当前实现与证据 | 风险/缺口与实现指导 |
| --- | --- | --- | --- |
| 并发模型与异步任务 | 未发现证据 | 本次检查的业务包未发现 `@Async`、Executor/Worker、消息队列客户端或任务消费代码。普通 Spring MVC 请求由 Servlet 容器线程处理。 | 发邮件、导出、通知等非核心耗时工作若出现，先定义任务状态与失败语义；短任务可使用有界 `ThreadPoolTaskExecutor`，需配置队列容量、拒绝策略、关闭等待和指标。跨进程可靠任务再引入 RabbitMQ/Kafka 等；生产事务与发消息采用 Outbox，消费者幂等、有限重试、死信和积压告警。同步关键结果不得先返回成功。 |
| 定时任务与调度 | 未发现证据 | 未发现 `@Scheduled`、Quartz/ShedLock 等任务配置或调度代码。 | 先用 Spring `@Scheduled` 实现单实例任务并记录开始/结束/耗时；多实例部署时引入 ShedLock/数据库租约或 Quartz 集群，明确锁租期、超时、故障接管与任务幂等。延迟任务优先持久化任务记录或使用队列，不以 JVM 内存计时器承载必须执行的任务。 |

### 五、工程化与可运维

| 能力 | 状态 | 当前实现与证据 | 风险/缺口与实现指导 |
| --- | --- | --- | --- |
| 配置管理与依赖注入 | 部分实现 | Spring IoC 注入 Mapper/Service/Config；存在默认 properties、dev/prod properties、`application.yml` 和 Docker Compose 环境变量配置；Hikari、Redis 地址等可配置。 | 配置文件重复、属性源优先级与当前实际激活 profile 需核对；存在仓库配置中硬编码凭据的风险。生产配置改为环境变量/密钥服务注入，提交仅保留占位符；统一 `application-{profile}.yml` 与 `@ConfigurationProperties` 做类型化校验；启动失败时拒绝缺失或默认生产密钥。通常无需自建 IoC 容器。 |
| 日志、监控与链路追踪 | 部分实现 | `NewBeeAdminUploadAPI` 用 SLF4J logger；全局异常处理与少量 `printStackTrace` 并存；项目配置里有 DAO 日志注释。 | 未发现 request ID/traceId MDC、Prometheus/Actuator 健康检查、分布式追踪与告警配置。统一 SLF4J 结构化日志，Filter 生成/透传 request ID，并写入响应头及 MDC；接入 Actuator readiness/liveness；再按运维需要加 Micrometer/Prometheus 和 OpenTelemetry。指标避免使用 userId/orderId 等高基数标签。 |
| 优雅停机 | 未发现证据 | 未发现 `server.shutdown=graceful`、生命周期钩子或容器停止宽限配置。 | Spring Boot 开启 graceful shutdown，设置合理 shutdown phase timeout，并在 Docker/systemd 配置停止宽限期；验证停止期间新请求拒绝、在途订单请求完成、线程池任务有界收尾。 |

## 真实请求链路示例：商城下单

1. `NewBeeMallOrderAPI` 在 `/api/v1` 提供下单入口，Spring MVC 绑定 JSON/查询参数，并通过 `@TokenToMallUser` 解析商城用户。
2. API 读取用户购物车、地址等数据后调用 `NewBeeMallOrderServiceImpl.saveOrder`。
3. Service 检查商品是否上架及购物车商品数量是否超过查询到的库存；删除购物车记录、扣库存、创建订单、订单项和收货地址快照在 `@Transactional` 方法中完成。
4. Mapper XML 执行数据库读写，成功后返回订单号，Controller 用 `ResultGenerator` 生成统一业务响应。
5. 证据能证明有认证入口、业务检查、事务和多表写入；尚不能证明并发下库存原子性、重复下单幂等、事务配置在运行环境中的回滚行为以及可观测性。建议对同一用户并发下单、库存为 1 的竞争、事务中途故障和重复请求做集成验证。

## 推荐开发与测试顺序

### P0：先降低正确性和安全风险

- 盘点每个 API 是否需要登录/管理员权限，优先封闭未认证写接口；针对跨用户订单/地址做越权测试。
- 将密码存储升级为 BCrypt/Argon2，设计旧密码校验成功后重新哈希的渐进迁移。
- 将库存扣减改为数据库原子条件更新；给下单增加幂等键或可验证的业务唯一约束；为取消订单和恢复库存增加状态条件与重复调用保护。
- 将配置凭据移出仓库，统一生产环境外部注入，并检查历史提交是否曾包含真实密钥（需要时轮换）。

**测试建议：**未登录访问受保护接口返回明确拒绝；用户 A 不能读取/修改用户 B 的资源；同一幂等键顺序与并发重复下单只产生一个订单；库存为 1 并发请求时最多一个成功且库存不小于 0；人为在多表写入中途抛异常后所有数据库写入回滚。

### P1：补齐入口规范和运行安全

- 补齐 DTO/查询参数/批量参数校验，统一 HTTP status、业务错误码和字段错误格式；移除 `printStackTrace`。
- 统一 CORS 来源策略、上传鉴权与文件内容校验；按容量基线设计登录、验证码、上传等接口限流。
- 建立 Flyway/Liquibase 迁移与回滚/前向修复流程；核对列表 SQL 索引、分页深度和批量查询计划。
- 增加 request ID、结构化访问日志、Actuator 健康检查和优雅停机。

**测试建议：**每个写 DTO 的缺失值/边界值/类型错误；HTTP status 与 Result body 一致；限流阈值前后响应正确；文件伪装 MIME、双扩展名、超大文件被拒绝且无残留；健康检查区分应用存活和依赖就绪；滚动停机等待在途请求。

### P2：按业务需要增强容量与后台任务

- 对首页和商品详情增加带 TTL 的 Redis cache-aside，并先建立缓存命中率、数据库负载基线。
- 只有出现耗时且可异步的业务，再引入有界线程池/消息队列、任务状态和补偿；按多实例部署需求决定分布式定时调度。
- 需要容量和故障定位时接入 Prometheus/Micrometer 与 OpenTelemetry，设置线程池、连接池、Redis、接口延迟和业务失败告警。

**测试建议：**缓存失效后数据更新正确；大量不存在 key 不造成数据库洪峰；Redis 故障时业务可降级且数据库有保护；消费者重复/失败/乱序可幂等恢复；定时任务在多实例只执行一次或按设计可重复执行；依赖超时在预算内结束。

## 本次边界

- 只读取项目代码、配置、schema 和文档，新增本分析文档；未修改应用代码、测试或配置。
- 未运行测试、构建、压测或连接 MySQL/Redis 验证运行时行为。
- 工作树原本存在多处未提交改动；本报告按检查时工作树描述，未对这些改动做重置或改写。
- 配置项只指出风险，不在报告中复制凭据内容。
