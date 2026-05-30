# Spring Mock

[English](README.md)

这是一个不依赖第三方库的 Mini Spring 教学项目。它用少量 Java 代码复现
Spring 的核心工作方式，适合先建立清晰的心智模型，再学习真实 Spring
Framework 源码。

## 实现内容

- 组件扫描
- IoC 容器与 Bean 创建
- 使用 `@Autowired` 完成依赖注入
- 使用 `@Service` 和 `@RestController` 声明组件
- 使用 JDK 动态代理实现 AOP 风格日志
- 使用请求映射实现简化版 Controller 分发

## 运行项目

```bash
./run.sh
```

脚本会使用 Java 17 编译项目，运行自动化检查，然后执行一次模拟请求。

## 推荐阅读顺序

1. `src/main/java/example/DemoApplication.java`
2. `src/main/java/minispring/context/ApplicationContext.java`
3. `src/main/java/minispring/aop/LoggingProxyFactory.java`
4. `src/main/java/minispring/web/MiniDispatcher.java`
5. `src/main/java/example/web/GreetingController.java`
6. `src/main/java/example/service/GreetingServiceImpl.java`

## 与真实 Spring 的对应关系

| Mini Spring | 真实 Spring |
| --- | --- |
| `ApplicationContext.scan()` | Classpath 扫描 |
| `createBeans()` | Bean 实例化 |
| `injectDependencies()` | 依赖注入 |
| `LoggingProxyFactory` | AOP 代理创建 |
| `MiniDispatcher` | Spring MVC `DispatcherServlet` |
| `@GetMapping` | Spring MVC 请求映射 |

## 一次请求的执行链路

模拟请求：

```text
GET /hello?name=Derek
```

执行过程：

1. `MiniDispatcher` 找到 `/hello` 对应的 Controller 方法。
2. Controller 调用注入的 `GreetingService`。
3. 实际调用先进入 JDK 动态代理。
4. 代理输出 AOP `before` 日志。
5. 代理调用真实的 `GreetingServiceImpl.greet()`。
6. Service 使用注入的 `ClockService` 生成响应。
7. 代理输出 AOP `after` 日志并返回结果。

## 建议练习

- 新增 `@Repository` 注解，并让组件扫描识别它。
- 新增第二个 Controller 和新的 `@GetMapping`。
- 给 `GreetingService` 增加第二个方法，观察 AOP 日志。
- 新增第二个 `ClockService` 实现，观察 Bean 不唯一错误。
- 实现构造器注入，对比字段注入的差异。

## 项目边界

这个项目用于理解原理，不是生产框架。真实 Spring 还需要处理
`BeanDefinition`、Scope、懒加载、循环依赖、事务、参数绑定、异常解析和
Spring Boot 自动配置等大量能力。

## 下一步

1. 在当前项目旁边创建一个真实 Spring Boot 示例。使用
   `@SpringBootApplication`、`@RestController`、`@Service` 和构造器注入，
   实现相同的 `/hello` 接口。
2. 对比 Spring Boot 启动日志与 Mini Spring 生命周期：组件扫描、Bean 创建、
   依赖注入、代理创建和请求映射。
3. 在当前项目和 Spring Boot 示例中都改用构造器注入，对比字段注入的差异。
4. 增加 Repository 层，并在 Spring Boot 示例中使用 Spring Data JPA 连接
   H2 内存数据库。
5. 增加参数校验、统一异常处理，以及基于 `MockMvc` 的测试。
6. 学习 `application.yml`、Profile 和环境变量配置。
7. 使用 `@Transactional` 学习事务管理，并与
   `LoggingProxyFactory` 的代理机制进行对比。
8. 阅读真实 Spring 中的 `ApplicationContext`、`BeanPostProcessor` 和
   `DispatcherServlet` 接口与实现。

## 基础设施 Mock 学习路线

完成 Spring Boot 对照项目后，可以继续在当前工作区增加小型 Mock 模块。
每个模块先聚焦一个核心机制，再接入真实组件进行对照。

1. **MySQL Mock**：实现内存表、主键查询、插入、更新、删除和简单事务边界。
   完成后，将 Spring Boot 示例连接到真实 MySQL。
2. **MyBatis Mock**：将 Java 接口方法映射为类 SQL 语句，完成参数绑定、调用
   MySQL Mock、结果集到 Java 对象的映射。完成后，替换为 MyBatis Starter。
3. **Redis Mock**：实现键值存储、TTL 过期、缓存未命中和简单的分布式锁练习。
   完成后，连接真实 Redis。
4. **Caffeine Mock**：实现本地缓存容量限制、过期策略和淘汰策略。重点对比
   本地缓存与 Redis 远程缓存的适用边界。
5. **Kafka Mock**：使用内存队列实现 Topic、Partition、Producer、Consumer、
   Offset 和 Consumer Group。完成后，使用真实 Kafka Broker 运行相同流程。
6. **Nginx Mock**：实现一个简化反向代理或请求路由器，支持轮询负载均衡和
   基础限流。完成后，在两个 Spring Boot 实例前配置真实 Nginx。

推荐顺序：

```text
Mini Spring
  -> Spring Boot
  -> MySQL Mock
  -> MyBatis Mock
  -> Redis Mock
  -> Caffeine Mock
  -> Kafka Mock
  -> Nginx Mock
```

每个模块都建议遵循相同学习闭环：

1. 先编写不依赖第三方库的 Mock。
2. 再接入真实组件。
3. 最后记录教学模型与生产实现之间的差异。
