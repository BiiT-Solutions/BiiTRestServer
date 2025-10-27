# HowTo use this library on your project

This library is intended for sharing the basic actions for using DTOs, Converters, and  Requests.

Add the dependency on the maven pom.xml

```
        <dependency>
            <groupId>com.biit-solutions</groupId>
            <artifactId>rest-server-dto</artifactId>
            <version>${rest-server.version}</version>
        </dependency>
```


Finally, remember to include `com.biit.server.logger.DtoControllerLogger` to the logback configuration file.
