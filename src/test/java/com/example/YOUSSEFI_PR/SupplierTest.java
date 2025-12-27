package com.example.YOUSSEFI_PR;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.stream.binder.test.OutputDestination;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.cloud.function.definition=pageEventSupplier",
        "spring.cloud.stream.bindings.pageEventSupplier-out-0.destination=R2"
})
class SupplierTest {

    @Autowired
    OutputDestination output;

    @Test
    void supplierEmitsPageEvent() {
        byte[] payload = output.receive(2000, "pageEventSupplier-out-0").getPayload();
        assertThat(payload).isNotNull();
        String json = new String(payload);
        assertThat(json).contains("\"name\"");
    }
}

