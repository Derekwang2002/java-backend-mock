# Spring Mock

[中文版](README.zh-CN.md)

This project is a small, dependency-free Java implementation of the core ideas
behind Spring. It is intentionally compact so that you can read the framework
code before using the real Spring Framework.

It demonstrates:

- component scanning
- IoC container and bean creation
- dependency injection with `@Autowired`
- stereotype annotations such as `@Service` and `@RestController`
- AOP-style logging with JDK dynamic proxies
- request mapping and controller dispatch

## Run

```bash
./run.sh
```

The script compiles the project with Java 17, runs the automated checks, and
then starts the demo request flow.

## Read In This Order

1. `src/main/java/example/DemoApplication.java`
2. `src/main/java/minispring/context/ApplicationContext.java`
3. `src/main/java/minispring/aop/LoggingProxyFactory.java`
4. `src/main/java/minispring/web/MiniDispatcher.java`
5. `src/main/java/example/web/GreetingController.java`
6. `src/main/java/example/service/GreetingServiceImpl.java`

## Mapping To Real Spring

| Mini Spring | Real Spring |
| --- | --- |
| `ApplicationContext.scan()` | classpath scanning |
| `createBeans()` | bean instantiation |
| `injectDependencies()` | dependency injection |
| `LoggingProxyFactory` | AOP proxy creation |
| `MiniDispatcher` | Spring MVC `DispatcherServlet` |
| `@GetMapping` | Spring MVC request mapping |

## Next Steps

1. Create a real Spring Boot example beside this Mini Spring project. Implement
   the same `/hello` endpoint with `@SpringBootApplication`, `@RestController`,
   `@Service`, and constructor injection.
2. Compare the Spring Boot startup logs with the Mini Spring lifecycle:
   component scanning, bean creation, dependency injection, proxy creation,
   and request mapping.
3. Replace field injection with constructor injection in this project and in
   the Spring Boot example.
4. Add a repository layer and connect the Spring Boot example to an H2
   in-memory database with Spring Data JPA.
5. Add validation, exception handling, and tests with `MockMvc`.
6. Explore configuration with `application.yml`, profiles, and environment
   variables.
7. Learn transaction management with `@Transactional`, then compare it with
   the proxy mechanism in `LoggingProxyFactory`.
8. Read the real Spring interfaces behind the concepts:
   `ApplicationContext`, `BeanPostProcessor`, and `DispatcherServlet`.

## Infrastructure Mock Learning Path

After the Spring Boot comparison project is working, extend the workspace with
small mock implementations. Keep each module focused on one mechanism before
connecting a real service.

1. **MySQL mock**: implement an in-memory table, primary-key lookup, insert,
   update, delete, and a simple transaction boundary. Then connect the Spring
   Boot example to a real MySQL instance.
2. **MyBatis mock**: map Java interface methods to SQL-like statements, bind
   parameters, execute against the MySQL mock, and map rows back to Java
   objects. Then replace it with MyBatis Starter.
3. **Redis mock**: implement key-value storage, TTL expiration, cache miss,
   and a simple distributed-lock exercise. Then connect a real Redis instance.
4. **Caffeine mock**: implement a local cache with maximum size, expiration,
   and eviction. Compare local caching with Redis remote caching.
5. **Kafka mock**: implement topics, partitions, producers, consumers,
   offsets, and consumer groups with in-memory queues. Then run the same flow
   against a real Kafka broker.
6. **Nginx mock**: implement a small reverse proxy or request router with
   round-robin load balancing and basic rate limiting. Then configure Nginx
   in front of two Spring Boot instances.

Recommended order:

```text
Mini Spring
  -> Spring Boot
  -> MySQL mock
  -> MyBatis mock
  -> Redis mock
  -> Caffeine mock
  -> Kafka mock
  -> Nginx mock
```

For each module, first write a dependency-free mock, then connect the real
component, and finally document the differences between the teaching model and
production behavior.
