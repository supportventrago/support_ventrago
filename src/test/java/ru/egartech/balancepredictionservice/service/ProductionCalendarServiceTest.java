package ru.egartech.balancepredictionservice.service;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import ru.egartech.balancepredictionservice.client.ProductionCalendarClient;
import ru.egartech.balancepredictionservice.config.properties.RiskCoefficientProperties;
import ru.egartech.balancepredictionservice.dto.enumeration.ProductionCalendarDayType;
import ru.egartech.balancepredictionservice.entity.ProductionCalendarEntity;
import ru.egartech.balancepredictionservice.exception.BusinessException;
import ru.egartech.balancepredictionservice.mapper.ProductionCalendarMapper;
import ru.egartech.balancepredictionservice.repository.ProductionCalendarRepository;
import ru.egartech.balancepredictionservice.service.impl.ProductionCalendarServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
public class ProductionCalendarServiceTest {

    @Mock
    private ProductionCalendarMapper productionCalendarMapper;
    @Mock
    private RiskCoefficientProperties riskCoefficientProperties;
    @Mock
    private ProductionCalendarClient productionCalendarClient;
    @Mock
    private ProductionCalendarRepository productionCalendarRepository;

    @Spy
    @InjectMocks
    private ProductionCalendarServiceImpl productionCalendarService;

    private List<Integer> responseProductionCalendarClient =
            List.of(1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0);

    @BeforeEach
    void setUp() {
        final Logger logger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        logger.setLevel(Level.DEBUG);
    }

    @Test
    void getCalendarBetweenDate_happyPath(CapturedOutput output) {
        when(productionCalendarRepository.findAllByDateIsBetween(any(), any())).thenReturn(List.of());
        when(productionCalendarMapper.mapListEntityToListDto(any())).thenReturn(List.of());

        productionCalendarService.getCalendarBetweenDate(any(), any());

        verify(productionCalendarRepository, times(1)).findAllByDateIsBetween(any(), any());
        verify(productionCalendarMapper, times(1)).mapListEntityToListDto(any());

        List<String> logs = List.of(
                "Начало работы метода getCalendarBetweenDate() сервиса ProductionCalendarServiceImpl",
                "Окончание работы метода getCalendarBetweenDate() сервиса ProductionCalendarServiceImpl"
        );
        assertThat(output).contains(logs);
    }

    @Test
    void getCalendarBetweenStartAndNextWorkday_happyPath(CapturedOutput output) {
        List<ProductionCalendarEntity> productionCalendarEntities = List.of(new ProductionCalendarEntity());

        when(productionCalendarRepository.findAllBetweenNowAndNextWorkday(any())).thenReturn(productionCalendarEntities);
        when(productionCalendarMapper.mapListEntityToListDto(any())).thenReturn(List.of());

        productionCalendarService.getCalendarBetweenStartAndNextWorkday(any());

        verify(productionCalendarRepository, times(1)).findAllBetweenNowAndNextWorkday(any());
        verify(productionCalendarMapper, times(1)).mapListEntityToListDto(any());

        List<String> logs = List.of(
                "Начало работы метода getCalendarBetweenStartAndNextWorkday() сервиса ProductionCalendarServiceImpl",
                "Найдено " + productionCalendarEntities.size() + " дней до следующего рабочего дня",
                "Окончание работы метода getCalendarBetweenStartAndNextWorkday() сервиса ProductionCalendarServiceImpl"
        );
        assertThat(output).contains(logs);
    }

    @Test
    void fillCalendarFromNextYear_happyPath(CapturedOutput output) {
        doNothing().when(productionCalendarService).fillCalendarFromYear(anyInt());

        productionCalendarService.fillCalendarFromNextYear();

        verify(productionCalendarService, times(1)).fillCalendarFromYear(anyInt());

        List<String> logs = List.of(
                "Начало работы метода fillCalendarFromNextYear() сервиса ProductionCalendarServiceImpl",
                "Окончание работы метода fillCalendarFromNextYear() сервиса ProductionCalendarServiceImpl"
        );
        assertThat(output).contains(logs);
    }

    @Test
    void fillCalendarFromCurrentYear_happyPath(CapturedOutput output) {
        when(productionCalendarRepository.findAllByDateIsBetween(any(), any())).thenReturn(List.of());
        doNothing().when(productionCalendarService).fillCalendarFromYear(anyInt());

        productionCalendarService.fillCalendarFromCurrentYear();

        verify(productionCalendarRepository, times(1)).findAllByDateIsBetween(any(), any());
        verify(productionCalendarService, times(1)).fillCalendarFromYear(anyInt());

        List<String> logs = List.of(
                "Начало работы метода fillCalendarFromCurrentYear() сервиса ProductionCalendarServiceImpl",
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

    @Test
    void fillCalendarFromYear_happyPath(CapturedOutput output) {
        int year = LocalDate.now().getYear();

        when(productionCalendarClient.getCalendarFromYear(anyInt())).thenReturn(responseProductionCalendarClient);
        doNothing().when(productionCalendarService).setRiskCoefficient(any());

        productionCalendarService.fillCalendarFromYear(year);

        verify(productionCalendarClient, times(1)).getCalendarFromYear(anyInt());
        verify(productionCalendarService, times(1)).setRiskCoefficient(any());
        verify(productionCalendarRepository, times(1)).saveAll(any());

        List<String> logs = List.of(
                "Начало работы метода fillCalendarFromYear() сервиса ProductionCalendarServiceImpl",
                String.format("Производственный календарь заполняется на %s год", year),
                "Окончание работы метода fillCalendarFromYear() сервиса ProductionCalendarServiceImpl"
        );
        assertThat(output).contains(logs);
    }

    @Test
    void fillCalendarFromYear_whenResponseFromProductionCalendarClientNotMapping(CapturedOutput output) {
        int year = LocalDate.now().getYear();
        responseProductionCalendarClient = List.of(1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 1, 1, 0, 2);
        when(productionCalendarClient.getCalendarFromYear(anyInt())).thenReturn(responseProductionCalendarClient);


        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> productionCalendarService.fillCalendarFromYear(year)
        );

        verify(productionCalendarClient, times(1)).getCalendarFromYear(anyInt());

        List<String> logs = List.of(
                "Начало работы метода fillCalendarFromYear() сервиса ProductionCalendarServiceImpl",
                String.format("Производственный календарь заполняется на %s год", year)
        );
        assertThat(output).contains(logs);
        assertEquals("Значение типа рабочего дня 2 не замаплено", exception.getMessage());
    }

    @Test
    void setRiskCoefficient_happyPath(CapturedOutput output) {
        List<ProductionCalendarEntity> productionCalendarEntities =
                List.of(new ProductionCalendarEntity(null, LocalDate.parse("2025-04-30"), ProductionCalendarDayType.WORKDAY, null),
                        new ProductionCalendarEntity(null, LocalDate.parse("2025-05-01"), ProductionCalendarDayType.NON_WORKDAY, null),
                        new ProductionCalendarEntity(null, LocalDate.parse("2025-05-02"), ProductionCalendarDayType.NON_WORKDAY, null),
                        new ProductionCalendarEntity(null, LocalDate.parse("2025-05-03"), ProductionCalendarDayType.NON_WORKDAY, null),
                        new ProductionCalendarEntity(null, LocalDate.parse("2025-05-04"), ProductionCalendarDayType.NON_WORKDAY, null),
                        new ProductionCalendarEntity(null, LocalDate.parse("2025-05-05"), ProductionCalendarDayType.WORKDAY, null),
                        new ProductionCalendarEntity(null, LocalDate.parse("2025-05-06"), ProductionCalendarDayType.WORKDAY, null),
                        new ProductionCalendarEntity(null, LocalDate.parse("2025-05-07"), ProductionCalendarDayType.WORKDAY, null),
                        new ProductionCalendarEntity(null, LocalDate.parse("2025-05-08"), ProductionCalendarDayType.NON_WORKDAY, null),
                        new ProductionCalendarEntity(null, LocalDate.parse("2025-05-09"), ProductionCalendarDayType.NON_WORKDAY, null),
                        new ProductionCalendarEntity(null, LocalDate.parse("2025-05-10"), ProductionCalendarDayType.NON_WORKDAY, null),
                        new ProductionCalendarEntity(null, LocalDate.parse("2025-05-11"), ProductionCalendarDayType.NON_WORKDAY, null),
                        new ProductionCalendarEntity(null, LocalDate.parse("2025-05-12"), ProductionCalendarDayType.WORKDAY, null),
                        new ProductionCalendarEntity(null, LocalDate.parse("2025-05-13"), ProductionCalendarDayType.WORKDAY, null),
                        new ProductionCalendarEntity(null, LocalDate.parse("2025-05-14"), ProductionCalendarDayType.WORKDAY, null),
                        new ProductionCalendarEntity(null, LocalDate.parse("2025-05-15"), ProductionCalendarDayType.WORKDAY, null));

        List<BigDecimal> expectedRiskCoef = List.of(
                BigDecimal.valueOf(1.15),
                BigDecimal.valueOf(2.0),
                BigDecimal.valueOf(2.5),
                BigDecimal.valueOf(1.3),
                BigDecimal.valueOf(1.3),
                BigDecimal.valueOf(1.15),
                BigDecimal.valueOf(1.05),
                BigDecimal.valueOf(1.15),
                BigDecimal.valueOf(1.3),
                BigDecimal.valueOf(1.5),
                BigDecimal.valueOf(1.3),
                BigDecimal.valueOf(1.3),
                BigDecimal.valueOf(1.15),
                BigDecimal.valueOf(1.05),
                BigDecimal.valueOf(1.0),
                BigDecimal.valueOf(1.0));

        lenient().when(riskCoefficientProperties.getManualRiskMap()).thenReturn(Map.of(
                "05-01", BigDecimal.valueOf(2.0),
                "05-02", BigDecimal.valueOf(2.5),
                "05-09", BigDecimal.valueOf(1.5)));
        lenient().when(riskCoefficientProperties.getWorkdayRisk()).thenReturn(BigDecimal.valueOf(1.0));
        lenient().when(riskCoefficientProperties.getNonWorkdayRisk()).thenReturn(BigDecimal.valueOf(1.3));
        lenient().when(riskCoefficientProperties.getNearNonWorkdayRisk()).thenReturn(BigDecimal.valueOf(1.15));
        lenient().when(riskCoefficientProperties.getTwoDaysBeforeAndLaterNonWorkdayRisk()).thenReturn(BigDecimal.valueOf(1.05));

        productionCalendarService.setRiskCoefficient(productionCalendarEntities);

        verify(riskCoefficientProperties, times(18)).getManualRiskMap();
        verify(riskCoefficientProperties, times(8)).getWorkdayRisk();
        verify(riskCoefficientProperties, times(8)).getNonWorkdayRisk();
        verify(riskCoefficientProperties, times(4)).getNearNonWorkdayRisk();
        verify(riskCoefficientProperties, times(3)).getTwoDaysBeforeAndLaterNonWorkdayRisk();
        assertEquals(expectedRiskCoef, productionCalendarEntities.stream().map(ProductionCalendarEntity::getRiskCoefficient).toList());
        List<String> logs = List.of(
                "Установка основных коэффициентов риска",
                "Установка коэффициентов риска для дней, окружающих выходные, а так же установка ручных значений коэффициентов"
        );
        assertThat(output).contains(logs);
    }
}
