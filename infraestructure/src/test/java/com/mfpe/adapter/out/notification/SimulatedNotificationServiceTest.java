package com.mfpe.adapter.out.notification;

import com.mfpe.model.enums.OrderStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class SimulatedNotificationServiceTest {

    @Test
    void logsOrderIdAndStatusWhenNotified(CapturedOutput output) {
        SimulatedNotificationService service = new SimulatedNotificationService();

        service.notificate("order-123", OrderStatus.PAID);

        assertThat(output.getAll()).contains(
                "[NOTIFICATION-SIMULATED] Change statuson OrderId order-123: as been Paid");
    }
}
