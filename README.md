Rest Server common classes.

# HowTo use this library on your custom Rest Server

Add the dependency on the maven pom.xml

```
        <dependency>
            <groupId>com.biit-solutions</groupId>
            <artifactId>rest-server-security</artifactId>
            <version>${rest-server.version}</version>
        </dependency>
```

And include the packet `com.biit.server` on the `@ComponentScan` annotation

```
@ComponentScan({"com.biit.project", "com.biit.server"})
```

Finally, remember to include `com.biit.server.logger.RestServerLogger` to the logback configuration file.

## Using ExceptionControllerAdvice for managing exceptions.

This library has a default ExceptionControllerAdvice defined, with no annotation on it to avoid conflicts with other
projects. If you want to use it, extend the class in your project:

```
@ControllerAdvice
public class ExceptionControllerAdvice extends com.biit.server.exceptions.ServerExceptionControllerAdvice {
}
```

## Include JWT Security

Include the packet `com.biit.server.security`  on the `@ComponentScan` annotation

Set on the `application.properties` the fields:

```
jwt.secret=<your_password>
jwt.expiration=<token_duration_in_millis>
jwt.ip.check=<true|false>
bcrypt.salt=4567
```

Implement the interfaces `IAuthenticatedUser` and `IAuthenticatedUserProvider`. These classes help the security system
to check for authenticated users (on a database, ldap, etc).

Property `jwt.ip.check` enables the check on the JWT Token to be used only from one IP. If the IP is changed a new JWT
must be generated.

Later, the clients can send the received JWT token when logged using the API including a header as:

```
key: 'Authorization'   value: 'Bearer eyJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiIsIng1dCI6Im5PbzNaRHJPRFhFSzFqS1doWHNsSFJfS1hFZyIsImtpZCI6Im5PbzNaRHJ...'
```

Note that Bcrypt has included a salt for extra security. This salt must be shared between all servers that uses the same
authentication system.

#### Renewing JWT token

An endpoint exists for already logged users to generate a new JWT Token. Please, connect to `GET /auth/jwt/renew` and a
new token will be provided on the headers.

### Cors domain configuration

If you have any cors domain issue, you can whitelist the desired domain with this property.

```
#Comma separated list of domains
server.cors.domains=http://localhost:4200
```

## User permissions revocation using events.

If you want to allow user revocation, the information is shared from the UserManagerSystem by using kafka events. That
means that you need to configure to listen to these events as:

```
spring.kafka.enabled=true
encryption.key=
spring.kafka.usermanager.topic=userManager
spring.kafka.client.id=
spring.kafka.group.id=TestGroup
spring.kafka.bootstrap-servers=PLAINTEXT://server.com:29092
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=com.biit.kafka.events.EventSerializer
spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=com.biit.kafka.events.EventDeserializer
```

## Enabling 2fa authentication for login.

If you want to enable the 2fa for securing the web services, then, enable the properties:

```
userguard.enabled=true
userguard.expiration=300000
userguard.message=%s is your security code for log in.
```

### Enabling 2fa through an SMS provider.

Next, include the packet `com.biit.messagebird.client` on the `@ComponentScan` annotation

```
@ComponentScan({"com.biit.project", "com.biit.messagebird.client"})
@EntityScan({"com.biit.project", "com.biit.server.security.userguard"})
``` 

For configuring, please set the next properties in the application.properties from your project:

```
sms.messagebird.url=https://rest.messagebird.com
sms.messagebird.send.service=messages
sms.messagebird.balance.service=balance
sms.messagebird.key=test_EESJdMjRumKsip82T1Ggv1MeK
sms.sender=BiiT
sms.default.country.prefix=+31
sms.minimum.balance=5
```

More information can be found [here](https://git.biit-solutions.com/BiiT/MessageBirdClient)

### Final remarks

Use your custom database connector for your current application. For this purpose, create a
Java Configuration Class with:

```
@Configuration
@EnableJpaRepositories(entityManagerFactoryRef = "yourManagerFactory", transactionManagerRef = "yourTransactionManager", basePackages = {
        DatabaseConfiguration.PACKAGE})
@EntityScan({"com.biit.server.security.userguard", DatabaseConfiguration.PACKAGE})
public class DatabaseConfiguration {
    public static final String PACKAGE = "com.biit.your.persistence";

    @Autowired
    private Environment environment;

    @Bean
    @Primary
    @ConfigurationProperties(prefix = "spring.your.datasource")
    public DataSource yourDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean
    @Primary
    public LocalContainerEntityManagerFactoryBean yourManagerFactory(EntityManagerFactoryBuilder builder,
                                                                        @Qualifier("yourDataSource") DataSource dataSource) {
        final HashMap<String, Object> properties = new HashMap<>();
        properties.put("hibernate.hbm2ddl.auto", environment.getProperty("spring.your.datasource.hibernate.ddl-auto"));
        return builder.dataSource(dataSource).properties(properties).packages(PACKAGE).build();
    }

    @Bean
    @Primary
    public PlatformTransactionManager yourTransactionManager(
            @Qualifier("yourManagerFactory") EntityManagerFactory yourEntityManagerFactory) {
        return new JpaTransactionManager(yourEntityManagerFactory);
    }

}

```

As a prefix has been defined on this data source, adapt your connection settings with the prefix. For the main database
connection, remember to put a `@Primary` on each bean to act as a default configuration.

```
#Database Access
spring.jpa.database=h2
spring.jpa.open-in-view=false
spring.your.datasource.jpa.hibernate.ddl-auto=update
spring.your.datasource.driver-class-name=org.h2.Driver
spring.your.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.your.datasource.hibernate.dialect=org.hibernate.dialect.H2Dialect
spring.your.datasource.platform=h2
spring.your.datasource.jdbc-url=jdbc:h2:mem:testdb;DB_CLOSE_ON_EXIT=FALSE;DATABASE_TO_UPPER=false
spring.your.datasource.username=sa
spring.your.datasource.password=
spring.your.datasource.initialize=true
spring.your.datasource.initialization-mode=always
```

# Using generic Swagger information and default endpoints.

All information about howto use swagger and how to enable default
endpoints [can be found here](./rest-server-defaults/README.md).

# Using Security Client library

The scope of this library is to provide easy access to any endpoint protected by JWT technology. Please, include in your
project:

```
        <dependency>
            <groupId>com.biit-solutions</groupId>
            <artifactId>rest-server-security</artifactId>
            <version>${rest-server-security-client}</version>
        </dependency>
```

For JWT authentication, read the user and password from the next settings. Include them on your project

```
jwt.user=admin
jwt.password=my-password
bcrypt.salt=4567
```

Remember to set `SecurityClient` bean in your project to access to any endpoint protected by JWT. It will handle the
connection for you. For this purpose, include it on your spring boot application:

```
@ComponentScan({"com.biit.server.client"})
``` 

If you want to include its logs, add `com.biit.server.client.logger.RestServerClientLogger` to the logback configuration
file.

# Customizing the access roles

If you want to change the roles used on the API for granting permission, create a bean as this one:

```
@Primary
@Service("securityService")
public class CustomSecurityService extends SecurityService {

    public String getViewerPrivilege(){
        return "ROLE_VIEWER";
    }

    public String getAdminPrivilege(){
        return "ROLE_ADMIN";
    }

    public String getEditorPrivilege(){
        return "ROLE_EDITOR";
    }
}
```

And change the roles according.

# Websockets

For using websockets, include the module:

```
        <dependency>
            <groupId>com.biit-solutions</groupId>
            <artifactId>rest-server-websockets</artifactId>
            <version>${rest-server-websockets}</version>
        </dependency>
```

And define the websockets context on your `application.properties` to be skipped on the spring security filter, as
sockets has its own security implementation:

```
#Websockets
server.websockets.context-path=/websockets
```

After this, implement your custom Controller to handle your websockets. You can use `EchoWebSocketController` on tests
as an example.

Note that you can use STOMP over `ws://` protocol or SockJs over `http://` protocol.

## Websockets security

Websockets cannot follow the standard Spring Boot security mechanism. That means that a custom one has been implemented.
The custom one is expecting to have the `JWT` token in a specific header `JWT-Token` defined on
the `WebSocketConfiguration` class. Your Angular application must inject this header. An example of an Angular STOMP
configuration is:

```
import {RxStompConfig} from '@stomp/rx-stomp';
import {environment} from '../../environments/environment';

export const frontendRxStompConfig: RxStompConfig = {
  brokerURL: environment.websocketsUrl,

  // How often to heartbeat?
  // Interval in milliseconds, set to 0 to disable
  heartbeatIncoming: 0, // Typical value 0 - disabled
  heartbeatOutgoing: 20000, // Typical value 20000 - every 20 seconds

  // Wait in milliseconds before attempting auto reconnect
  // Set to 0 to disable
  // Typical value 500 (500 milliseconds)
  reconnectDelay: 500,

  // Will log diagnostics on console
  // It can be quite verbose, not recommended in production
  // Skip this key to stop logging to console
  debug: (msg: string): void => {
   // console.log(new Date(), msg);
  },

  beforeConnect: (stompClient: any): Promise<void> => {
    return new Promise<void>((resolve, reject): void => {
      const token: string | null = localStorage.getItem('jwt');
      stompClient._stompClient.connectHeaders = {
        "JWT-Token" : token
      };
      resolve();
    });
  }
};
```

On the `beforeConnect` we are injecting the JWT that is on the localStorage. Please adapt it to your needs.

# User Access Email Alert

The system will advise you if somebody uses your account. If it is the case, an email will be sent with a message
containing the ip from where your account has been accessed.

```
mail.smtp.server.url=
mail.smtp.server.port=
mail.smtp.server.username=
mail.smtp.server.password=
mail.sender=
mail.copy.address=
mail.access.account.enabled=true
```

Set also the property:

```
spring.messages.basename=language/language
```

As the emails are using localization.

If you want to disable this feature, but enable other emails features, ensure that the
property `mail.access.account.subject` it is not present in your `application.properties`.

And for checking any email log, add to `logback.xml`

```
    <logger name="com.biit.server.logger.EmailServiceLogger" additivity="false" level="INFO">
        <appender-ref ref="CONSOLE"/>
    </logger>
```

# Basic Auth Endpoints

You can define endpoints to use basic-auth authentication rather than JWT.

The endpoints must match the path `/*/basic-auth/**` to be used as basic authentication. By default, the user is
`guest`, the password is `password` and the assigned roles for this user are `VIEWER`. But you can configure them if the
next properties are set:

```
spring.api.basic-auth.username=admin
spring.api.basic-auth.password=my-password
spring.api.basic-auth.roles=EDITOR,ADMIN,VIEWER
```