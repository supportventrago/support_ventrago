package ru.egartech.balancepredictionservice.service;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.test.util.ReflectionTestUtils;
import ru.egartech.balancepredictionservice.client.BalanceServiceClient;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.entity.BalanceEntity;
import ru.egartech.balancepredictionservice.mapper.BalanceMapper;
import ru.egartech.balancepredictionservice.repository.BalanceRepository;
import ru.egartech.balancepredictionservice.service.impl.BalanceServiceImpl;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class})
public class BalanceServiceTest {

    @Spy
    private BalanceServiceClient balanceServiceClient;
    @Spy
    private BalanceMapper balanceMapper;
    @Spy
    private BalanceRepository balanceRepository;

    @InjectMocks
    private BalanceServiceImpl balanceService;

    @BeforeEach
    void setUp() {
        final Logger logger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        logger.setLevel(Level.DEBUG);

        int countDays = 30;
        int step = 3600;
        int startPageIndex = 1;
        int sizePage = 50;
        ReflectionTestUtils.setField(balanceService, "countDays", countDays);
        ReflectionTestUtils.setField(balanceService, "step", step);
        ReflectionTestUtils.setField(balanceService, "startPageIndex", startPageIndex);
        ReflectionTestUtils.setField(balanceService, "sizePage", sizePage);
    }

    @Test
    void saveBalance_happyPath() {
        when(balanceMapper.mapDtoToEntity(any())).thenReturn(new BalanceEntity());

        balanceService.saveBalance(any());

        verify(balanceMapper, times(1)).mapDtoToEntity(any());
        verify(balanceRepository, times(1)).save(any());
    }

    private List<BalanceMetricDto> getBalanceMetrics(LocalDateTime time, boolean isReplenished) {
        BalanceMetricDto balanceMetricDto1 = new BalanceMetricDto();
        balanceMetricDto1.setTime(time.minusHours(7));
        balanceMetricDto1.setValue(10000000L);
        BalanceMetricDto balanceMetricDto2 = new BalanceMetricDto();
        balanceMetricDto2.setTime(time.minusHours(6));
        balanceMetricDto2.setValue(9000000L);
        BalanceMetricDto balanceMetricDto3 = new BalanceMetricDto();
        balanceMetricDto3.setTime(time.minusHours(5));
        balanceMetricDto3.setValue(8000000L);
        BalanceMetricDto balanceMetricDto4 = new BalanceMetricDto();
        balanceMetricDto4.setTime(time.minusHours(4));
        balanceMetricDto4.setValue(isReplenished ? 11000000L : 7000000L);
        BalanceMetricDto balanceMetricDto5 = new BalanceMetricDto();
        balanceMetricDto5.setTime(time.minusHours(3));
        balanceMetricDto5.setValue(isReplenished ? 9000000L : 6000000L);
        BalanceMetricDto balanceMetricDto6 = new BalanceMetricDto();
        balanceMetricDto6.setTime(time.minusHours(2));
        balanceMetricDto6.setValue(isReplenished ? 7000000L : 5000000L);
        BalanceMetricDto balanceMetricDto7 = new BalanceMetricDto();
        balanceMetricDto7.setTime(time.minusHours(1));
        balanceMetricDto7.setValue(isReplenished ? 5000000L : 4000000L);
        return List.of(balanceMetricDto1, balanceMetricDto2, balanceMetricDto3,
                balanceMetricDto4, balanceMetricDto5, balanceMetricDto6, balanceMetricDto7);
    }

}
