package krainet.trainee.server.logger;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.netflix.eureka.server.event.EurekaInstanceCanceledEvent;
import org.springframework.cloud.netflix.eureka.server.event.EurekaInstanceRegisteredEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EurekaEventLogger {

    @EventListener
    public void handleEurekaInstanceRegistered(EurekaInstanceRegisteredEvent event) {
        log.info("Новый сервис зарегистрирован: {}:{}",
                event.getInstanceInfo().getAppName(),
                event.getInstanceInfo().getIPAddr());
    }

    @EventListener
    public void handleEurekaInstanceCanceled(EurekaInstanceCanceledEvent event) {
        log.info("Сервис отключился: {}:{}",
                event.getAppName(),
                event.getServerId());
    }
}
