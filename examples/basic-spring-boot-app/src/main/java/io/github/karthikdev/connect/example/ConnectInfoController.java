package io.github.karthikdev.connect.example;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.karthikdev.connect.AmazonConnectProperties;
import io.github.karthikdev.connect.ConnectContactService;

@RestController
public class ConnectInfoController {

    private final AmazonConnectProperties properties;

    @SuppressWarnings("unused")
    private final ConnectContactService connectContactService;

    public ConnectInfoController(AmazonConnectProperties properties, ConnectContactService connectContactService) {
        this.properties = properties;
        this.connectContactService = connectContactService;
    }

    @GetMapping("/connect")
    public Map<String, Object> connect() {
        return Map.of(
                "configured", properties.getInstanceId() != null && !properties.getInstanceId().isBlank(),
                "region", properties.getRegion() == null ? "default-provider-chain" : properties.getRegion());
    }
}
