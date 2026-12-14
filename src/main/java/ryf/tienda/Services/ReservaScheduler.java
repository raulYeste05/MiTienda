package ryf.tienda.Services;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReservaScheduler {

    private final ReservaService reservaService;

    public ReservaScheduler(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    // Ejecutar la comprobación cada 60 segundos
    @Scheduled(fixedDelay = 60000)
    public void comprobarReservas() {
        reservaService.liberarReservasCaducadas();
    }
}