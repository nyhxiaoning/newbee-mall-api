## 1.项目配置部署文件相关
### 1.1.项目初始化前的mysql,redis环境
- mysql: mysql8,账号: root,密码root,自定义: henry,密码nyh123
- redis: 密码123456

### 1.2.项目当前的sql默认初始化数据,在resources文件夹: 

这里有多个文件
- 默认使用: newbee_mall_db_v2_schema.sql, 这个数据库文件初始化使用
- 另外一个: 自己写的业务模块,新增的: literary_editor_schema.sql




### 1.3.如何指定当前java启动的时候,使用哪一个配置文件dev,prod

如果没有特别的说明和指定,那么默认就是application.properties配置文件
第一种方式: 查看: spring.config.location=

第二种:
如果启动的时候,没有特别指定,那么默认就是: application.properties


### 1.4.默认启动之后,这里的内容访问:swagger地址: /swagger-ui/index.html`
项目启动后，在浏览器打开：

Swagger UI：
http://localhost:28099/swagger-ui/index.html

OpenAPI JSON：
http://localhost:28099/v3/api-docs

依据：

• 服务端口是 28099：application.properties (src/main/resources/application.properties:15)
• 项目使用 Springfox Swagger 3.0：pom.xml (pom.xml:59)
• Swagger 扫描 ltd.newbee.mall.api 包：Swagger3Config.java (src/main/java/ltd/newbee/mall/config/Swagger3Config.java:32)

如果是从局域网其他设备访问，把 localhost 换成运行项目的电脑 IP，例如：

http://192.168.1.100:28099/swagger-ui/index.html

### 1.5.启动接口报错: org.apache.ibatis.exceptions.PersistenceExce



## 2.项目中每一个文件夹作用,每一个文件作用相关

## 3.mybits作用相关


## 4.并发实现与你和测试相关


## 5.部署相关
### 提前部署当前的docker-compose配置环境相关
v2的版本



## 问题1 
私有属性的访问：
命名下面的内容，在单独javac编译的时候报错，
但是在IDEA中不报错：
不知道为什么？？？？
（可能是装了什么插件）

```java
public class Main {
    public static void main(String[] args) {
        Test2 t2 = new Test2();
        t2.test1();
    }
}

class Test11 {
    public int a = 10;
    private int b = 111;
    protected int c;

    // 提供 getter/setter 方法访问 b
    // public int getB() {
    //     return b;
    // }

    // public void setB(int b) {
    //     this.b = b;
    // }
}

class Test2 {
    public void test1() {
        Test11 newTest1Instance = new Test11();
        int a = newTest1Instance.a;

        // ✅ 正确访问 private 字段 b
        // newTest1Instance.setB(11113);
        // int b = newTest1Instance.getB();

        // 不正确的方式
        int b = newTest1Instance.b;


        // ✅ 正确访问 protected 字段 c（同包）
        newTest1Instance.c = 3;
        int c = newTest1Instance.c;

        System.out.println("a: " + a);
        System.out.println("b: " + b);
        System.out.println("c: " + c);
    }
}


```

## 6.后端技术栈梳理

### 6.1.核心技术
- **语言**：Java 8。
- **框架**：Spring Boot 2.7.5，使用 Spring MVC 提供 REST API；参数校验使用 Spring Boot Validation。
- **构建与打包**：Maven，项目打包为 JAR。
- **数据访问**：MyBatis Spring Boot Starter 2.2.2，Mapper 接口配合 XML 映射 SQL。
- **关系型数据库**：MySQL，使用 MySQL Connector/J；连接池为 HikariCP。
- **缓存**：Redis，通过 Spring Data Redis Starter 接入。

### 6.2.配套组件与运行环境
- **接口文档**：Springfox 3.0.0（Swagger）。
- **代码辅助**：Lombok。
- **验证码**：EasyCaptcha 1.6.2。
- **本地基础设施**：Docker Compose 配置 MySQL 和 Redis。
- **文件上传**：Spring Boot Multipart，单文件和请求总大小配置为 10MB。

### 6.3.请求处理流程
HTTP 请求进入 Spring MVC Controller，完成参数绑定与校验后交给 Service 处理业务逻辑，再由 MyBatis Mapper/XML 访问 MySQL，最后通过统一 Result 对象返回。管理员和商城用户 Token 通过项目自定义注解及 MVC 参数解析器处理。

### 6.4.关键配置
- 服务端口：28099。
- 默认配置的 MySQL 地址使用本机 33060 端口；Redis 使用本机 63790 端口。
- HikariCP 连接池配置在 application.properties。
- MyBatis XML 路径：classpath:mapper/*Mapper.xml。

### 6.5.一句话总结
Java 8 + Spring Boot 2.7 + Spring MVC + MyBatis + MySQL + Redis，配套 Maven、HikariCP、Swagger、Lombok 和 Docker Compose。

依据：pom.xml、src/main/resources/application.properties、src/main/resources/application-dev.properties、docker-mysql/docker-compose.yml、docker-mysql/docker-compose-redis.yml。
