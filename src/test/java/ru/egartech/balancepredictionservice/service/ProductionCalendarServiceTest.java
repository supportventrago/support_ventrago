package ru.egartech.balancepredictionservice.service;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import ru.egartech.balancepredictionservice.client.ProductionCalendarClient;
import ru.egartech.balancepredictionservice.entity.ProductionCalendarEntity;
import ru.egartech.balancepredictionservice.exception.BusinessException;
import ru.egartech.balancepredictionservice.repository.ProductionCalendarRepository;
import ru.egartech.balancepredictionservice.service.impl.ProductionCalendarServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
public class ProductionCalendarServiceTest {

    @Mock
    private ProductionCalendarClient productionCalendarClient;
    @Mock
    private ProductionCalendarRepository productionCalendarRepository;

    @InjectMocks
    private ProductionCalendarServiceImpl productionCalendarService;

    private List<Integer> responseProductionCalendarClient =
            List.of(1,1,1,1,1,1,1,1,0,0,1,1,0,0,0,0,0,1,1,0,0,0,0,0,1,1,0,0,0,0,0,1,1,0,0);

    @BeforeEach
    void setUp() {
        final Logger logger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        logger.setLevel(Level.DEBUG);
    }

    @Test
    void fillCalendarFromNextYear_happyPath(CapturedOutput output) {
        when(productionCalendarClient.getCalendarFromYear(anyInt())).thenReturn(responseProductionCalendarClient);

        productionCalendarService.fillCalendarFromNextYear();

        verify(productionCalendarClient, times(1)).getCalendarFromYear(anyInt());
        verify(productionCalendarRepository, times(1)).saveAll(any());

        List<String> logs = List.of(
                "Начало работы метода fillCalendarFromNextYear() сервиса ProductionCalendarServiceImpl",
                "Начало работы метода fillCalendarFromYear() сервиса ProductionCalendarServiceImpl",
                String.format("Производственный календарь заполняется на %s год", LocalDate.now().plusYears(1).getYear()),
                "Окончание работы метода fillCalendarFromYear() сервиса ProductionCalendarServiceImpl",
                "Окончание работы метода fillCalendarFromNextYear() сервиса ProductionCalendarServiceImpl"
        );
        assertThat(output).contains(logs);
    }

    @Test
    void fillCalendarFromNextYear_whenResponseFromProductionCalendarClientNotMapping(CapturedOutput output) {
        responseProductionCalendarClient = List.of(1,1,1,1,1,1,1,1,0,0,1,1,0,0,0,0,0,1,1,0,0,0,0,0,1,1,0,0,0,0,0,1,1,0,2);
        when(productionCalendarClient.getCalendarFromYear(anyInt())).thenReturn(responseProductionCalendarClient);


        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> productionCalendarService.fillCalendarFromNextYear()
        );

        verify(productionCalendarClient, times(1)).getCalendarFromYear(anyInt());

        List<String> logs = List.of(
                "Начало работы метода fillCalendarFromNextYear() сервиса ProductionCalendarServiceImpl",
                "Начало работы метода fillCalendarFromYear() сервиса ProductionCalendarServiceImpl",
                String.format("Производственный календарь заполняется на %s год", LocalDate.now().plusYears(1).getYear())
        );
        assertThat(output).contains(logs);
        assertEquals("Значение типа рабочего дня 2 не замаплено", exception.getMessage());
    }

    @Test
    void fillCalendarFromCurrentYear_happyPath(CapturedOutput output) {
        when(productionCalendarRepository.findAllByDateIsBetween(any(), any())).thenReturn(List.of());
        when(productionCalendarClient.getCalendarFromYear(anyInt())).thenReturn(responseProductionCalendarClient);

        productionCalendarService.fillCalendarFromCurrentYear();

        verify(productionCalendarRepository, times(1)).findAllByDateIsBetween(any(), any());
        verify(productionCalendarClient, times(1)).getCalendarFromYear(anyInt());
        verify(productionCalendarRepository, times(1)).saveAll(any());

        List<String> logs = List.of(
                "Начало работы метода fillCalendarFromCurrentYear() сервиса ProductionCalendarServiceImpl",
                "Начало работы метода fillCalendarFromYear() сервиса ProductionCalendarServiceImpl",
                String.format("Производственный календарь заполняется на %s год", LocalDate.now().getYear()),
                "Окончание работы метода fillCalendarFromYear() сервиса ProductionCalendarServiceImpl",
                "Окончание работы метода fillCalendarFromCurrentYear() сервиса ProductionCalendarServiceImpl"
        );
        assertThat(output).contains(logs);
    }

    @Test
    void fillCalendarFromCurrentYear_whenCalendarForCurrentYearIsFill(CapturedOutput output) {
        when(productionCalendarRepository.findAllByDateIsBetween(any(), any())).thenReturn(List.of(new ProductionCalendarEntity()));

        productionCalendarService.fillCalendarFromCurrentYear();

        verify(productionCalendarRepository, times(1)).findAllByDateIsBetween(any(), any());

        List<String> logs = List.of(
                "Начало работы метода fillCalendarFromCurrentYear() сервиса ProductionCalendarServiceImpl",
                "На текущий год производственный календарь уже заполнен",
                "Окончание работы метода fillCalendarFromCurrentYear() сервиса ProductionCalendarServiceImpl"
        );
        assertThat(output).contains(logs);
    }

    @Test
    void getCountHoursToWorkDay_happyPath(CapturedOutput output) {
        ProductionCalendarEntity nextWorkday = new ProductionCalendarEntity();
        nextWorkday.setDate(LocalDate.now().plusDays(5));

        when(productionCalendarRepository.findByDateAfterAndType(any(), any(), any())).thenReturn(Optional.of(nextWorkday));

        productionCalendarService.getCountHoursToWorkDay();

        verify(productionCalendarRepository, times(1)).findByDateAfterAndType(any(), any(), any());

        List<String> logs = List.of(
                "Начало работы метода getCountHoursToWorkDay() сервиса ProductionCalendarServiceImpl",
                "До следующего рабочего дня примерно 120 часа(ов)",
                "Окончание работы метода getCountHoursToWorkDay() сервиса ProductionCalendarServiceImpl"
        );
        assertThat(output).contains(logs);
    }

    @Test
    void getCountHoursToWorkDay_whenNextWorkdayNotFound(CapturedOutput output) {
        when(productionCalendarRepository.findByDateAfterAndType(any(), any(), any())).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> productionCalendarService.getCountHoursToWorkDay()
        );

        verify(productionCalendarRepository, times(1)).findByDateAfterAndType(any(), any(), any());

        List<String> logs = List.of(
                "Начало работы метода getCountHoursToWorkDay() сервиса ProductionCalendarServiceImpl"
        );
        assertThat(output).contains(logs);
        assertEquals("Не найден следующий рабочий день по производственному календарю", exception.getMessage());
    }
}
