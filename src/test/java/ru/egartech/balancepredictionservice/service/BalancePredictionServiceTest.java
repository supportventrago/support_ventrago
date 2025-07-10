package ru.egartech.balancepredictionservice.service;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.PredictDto;
import ru.egartech.balancepredictionservice.dto.ProductionCalendarDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.dto.enumeration.PredictionStatus;
import ru.egartech.balancepredictionservice.exception.BusinessException;
import ru.egartech.balancepredictionservice.service.impl.BalancePredictionServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
public class BalancePredictionServiceTest {

    @Mock
    private BalanceService balanceService;
    @Mock
    private ProductionCalendarService productionCalendarService;
    @Mock
    private PredictionService predictionService;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private BalancePredictionServiceImpl balancePredictionService;

    @BeforeEach
    void setUp() {
        final Logger logger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        logger.setLevel(Level.DEBUG);

        int step = 3600;
        ReflectionTestUtils.setField(balancePredictionService, "step", step);
    }

    @Test
    @Disabled
    void balancePrediction_isUpBalance(CapturedOutput output) {
        BalanceProvider balanceProvider = BalanceProvider.ALFA_BANK;
        BalanceMetricDto minBalanceMetricDto = new BalanceMetricDto();
        minBalanceMetricDto.setTime(LocalDateTime.now().minusDays(2));
        BalanceMetricDto maxBalanceMetricDto = new BalanceMetricDto();
        maxBalanceMetricDto.setValue(1000000L);
        maxBalanceMetricDto.setTime(LocalDateTime.now().minusDays(1));
        List<BalanceMetricDto> balanceMetricDtoList = List.of(minBalanceMetricDto, maxBalanceMetricDto);
        List<ProductionCalendarDto> productionCalendarDtoList = List.of();
        List<ProductionCalendarDto> predictionProductionCalendarDtoList = List.of();
        PredictDto predict = new PredictDto();
        predict.setLastMetricValue(10000000L);
        predict.setLastPredictionValue(-1000000L);
        BalanceDto balance = new BalanceDto();
        balance.setPredictionStatus(PredictionStatus.UP_BALANCE);

        when(balanceService.getBalanceMetricsFromExternalService(any())).thenReturn(balanceMetricDtoList);
        when(productionCalendarService.getCalendarBetweenDate(any(), any())).thenReturn(productionCalendarDtoList);
        when(productionCalendarService.getCalendarBetweenStartAndNextWorkday(any())).thenReturn(predictionProductionCalendarDtoList);
        when(predictionService.createPrediction(anyList(), anyList(), any())).thenReturn(predict);
        when(balanceService.calculateBalance(any(), anyLong(), any())).thenReturn(balance);
        when(balanceService.isBalanceReplenishedOrIsNewBalance(any(), anyList())).thenReturn(true);

        balancePredictionService.balancePrediction(balanceProvider);

        verify(balanceService, times(1)).getBalanceMetricsFromExternalService(any());
        verify(productionCalendarService, times(1)).getCalendarBetweenDate(any(), any());
        verify(productionCalendarService, times(1)).getCalendarBetweenStartAndNextWorkday(any());
        verify(predictionService, times(1)).createPrediction(anyList(), anyList(), any());
        verify(balanceService, times(1)).calculateBalance(any(), anyLong(), any());
        verify(balanceService, times(1)).isBalanceReplenishedOrIsNewBalance(any(), anyList());
        verify(notificationService, times(1)).sendNotification(any());
        verify(balanceService, times(1)).saveBalance(any());

        List<String> logs = List.of(
                "Начало работы метода balancePrediction() сервиса BalancePredictionService для счета в " + balanceProvider,
                "Получение баланса из BalanceService",
                "Обогащение баланса коэффициентами риска из производственного календаря",
                "Анализ производственного календаря для получения периода прогнозирования",
                "Анализ данных и построение прогнозов",
                "Отправка уведомлений (сервис уведомлений) о необходимости пополнить баланс",
                "По результатам расчета необходимо пополнить баланс",
                "Окончание работы метода balancePrediction() сервиса BalancePredictionService для счета в " + balanceProvider
        );
        assertThat(output).contains(logs);
    }

    @Test
    @Disabled
    void balancePrediction_isNothing(CapturedOutput output) {
        LocalDateTime now = LocalDateTime.now();
        BalanceProvider balanceProvider = BalanceProvider.ALFA_BANK;
        BalanceMetricDto minBalanceMetricDto = new BalanceMetricDto();
        minBalanceMetricDto.setTime(now.minusDays(2));
        BalanceMetricDto maxBalanceMetricDto = new BalanceMetricDto();
        maxBalanceMetricDto.setValue(10000000000L);
        maxBalanceMetricDto.setTime(now.minusDays(1));
        List<BalanceMetricDto> balanceMetricDtoList = List.of(minBalanceMetricDto, maxBalanceMetricDto);
        ProductionCalendarDto productionCalendarDto1 = new ProductionCalendarDto();
        productionCalendarDto1.setDate(now.toLocalDate().minusDays(2));
        productionCalendarDto1.setRiskCoefficient(BigDecimal.valueOf(1.5));
        ProductionCalendarDto productionCalendarDto2 = new ProductionCalendarDto();
        productionCalendarDto2.setDate(now.toLocalDate().minusDays(1));
        productionCalendarDto2.setRiskCoefficient(BigDecimal.valueOf(1.3));
        List<ProductionCalendarDto> productionCalendarDtoList = List.of(productionCalendarDto2);
        List<ProductionCalendarDto> predictionProductionCalendarDtoList = List.of();
        PredictDto predict = new PredictDto();
        predict.setLastMetricValue(10000000L);
        predict.setLastPredictionValue(-1000000L);
        BalanceDto balance = new BalanceDto();
        balance.setPredictionStatus(PredictionStatus.NOTHING);

        when(balanceService.getBalanceMetricsFromExternalService(any())).thenReturn(balanceMetricDtoList);
        when(productionCalendarService.getCalendarBetweenDate(any(), any())).thenReturn(productionCalendarDtoList);
        when(productionCalendarService.getCalendarBetweenStartAndNextWorkday(any())).thenReturn(predictionProductionCalendarDtoList);
        when(predictionService.createPrediction(anyList(), anyList(), any())).thenReturn(predict);
        when(balanceService.calculateBalance(any(), anyLong(), any())).thenReturn(balance);

        balancePredictionService.balancePrediction(balanceProvider);

        verify(balanceService, times(1)).getBalanceMetricsFromExternalService(any());
        verify(productionCalendarService, times(1)).getCalendarBetweenDate(any(), any());
        verify(productionCalendarService, times(1)).getCalendarBetweenStartAndNextWorkday(any());
        verify(predictionService, times(1)).createPrediction(anyList(), anyList(), any());
        verify(balanceService, times(1)).calculateBalance(any(), anyLong(), any());

        List<String> logs = List.of(
                "Начало работы метода balancePrediction() сервиса BalancePredictionService для счета в " + balanceProvider,
                "Получение баланса из BalanceService",
                "Обогащение баланса коэффициентами риска из производственного календаря",
                "Анализ производственного календаря для получения периода прогнозирования",
                "Анализ данных и построение прогнозов",
                "Отправка уведомлений (сервис уведомлений) о необходимости пополнить баланс",
                "По результатам расчета баланс пополнять не требуется",
                "Окончание работы метода balancePrediction() сервиса BalancePredictionService для счета в " + balanceProvider
        );
        assertThat(output).contains(logs);
    }

    @Test
    @Disabled
    @Deprecated
    void balancePrediction_whenBusinessException(CapturedOutput output) {
        BalanceProvider balanceProvider = BalanceProvider.ALFA_BANK;
        LocalDateTime now = LocalDateTime.now();
        BalanceMetricDto minBalanceMetricDto = new BalanceMetricDto();
        minBalanceMetricDto.setTime(now.minusDays(2));
        BalanceMetricDto maxBalanceMetricDto = new BalanceMetricDto();
        maxBalanceMetricDto.setValue(10000000000L);
        maxBalanceMetricDto.setTime(now.minusDays(1));
        List<BalanceMetricDto> balanceMetricDtoList = List.of(minBalanceMetricDto, maxBalanceMetricDto);

        when(balanceService.getBalanceMetricsFromExternalService(any())).thenReturn(balanceMetricDtoList);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> balancePredictionService.balancePrediction(balanceProvider)
        );

        verify(balanceService, times(1)).getBalanceMetricsFromExternalService(any());

        List<String> logs = List.of(
                "Начало работы метода balancePrediction() сервиса BalancePredictionService для счета в " + balanceProvider,
                "Получение баланса из BalanceService"
        );
        assertThat(output).contains(logs);
        assertEquals("Не найдена минимальная дата в метриках баланса", exception.getMessage());
    }
}
