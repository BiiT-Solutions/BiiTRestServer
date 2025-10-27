# HowTo use this library on your project

This library is intended for implementing the common rest api used in all BiiT servers, and also include Swagger
specifications.

Add the dependency on the maven pom.xml

```
        <dependency>
            <groupId>com.biit-solutions</groupId>
            <artifactId>rest-server-defaults</artifactId>
            <version>${rest-server.version}</version>
        </dependency>
```

Now, create a SwaggerConfiguration class, and remember to include the packages:

```
private static final String[] PACKAGES_TO_SCAN = new String[]{"com.biit.yourproject", "com.biit.server.rest", "com.biit.server.security.rest"};
```

An example of the Swagger Configuration class file is:

```
package com.biit.rest;

@Configuration
public class SwaggerConfiguration extends DefaultSwaggerConfiguration {
    private static final String SWAGGER_GROUP = "your-project";
    private static final String SWAGGER_TITLE = "Your Project";
    private static final String SWAGGER_DESCRIPTION = "Your Project";
    private static final String[] PACKAGES_TO_SCAN = new String[]{"com.biit.yourproject", "com.biit.server.rest", "com.biit.server.security.rest"};

    @Override
    public String getSwaggerTitle() {
        return SWAGGER_TITLE;
    }

    @Override
    public String getSwaggerDescription() {
        return SWAGGER_TITLE;
    }

    @Override
    public String getSwaggerGroup() {
        return SWAGGER_GROUP;
    }

    @Override
    public String[] getPackagesToScan() {
        return PACKAGES_TO_SCAN;
    }
    
    @Override
    protected String getVersion() {
        return this.getClass().getPackage().getImplementationVersion();
    }
}
```

Access to your Swagger page at `http://localhost:8080/` and some default endpoints
will already appear:

```
/api/public/register
/api/public/login
/api/public/login/2fa/{userguard}

/info/health-check
...
```