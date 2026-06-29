# Basic Amazon Connect Spring Boot App

This example consumes the starter without defining any Amazon Connect beans.

Run after installing the starter locally:

```bash
mvn -q -DskipTests install
cd examples/basic-spring-boot-app
mvn spring-boot:run
```

Configure AWS credentials through the standard AWS SDK provider chain, then set:

```yaml
amazon:
  connect:
    region: us-east-1
    instance-id: your-connect-instance-id
```
