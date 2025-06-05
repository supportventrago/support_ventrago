package ru.egartech.balancepredictionservice.service;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.test.util.ReflectionTestUtils;
import ru.egartech.balancepredictionservice.client.BalanceServiceClient;
import ru.egartech.balancepredictionservice.dto.BalanceDto;
import ru.egartech.balancepredictionservice.dto.BalanceMetricDto;
import ru.egartech.balancepredictionservice.dto.enumeration.BalanceProvider;
import ru.egartech.balancepredictionservice.entity.BalanceEntity;
import ru.egartech.balancepredictionservice.exception.BusinessException;
import ru.egartech.balancepredictionservice.mapper.BalanceMapper;
import ru.egartech.balancepredictionservice.model.balance.BalanceDataResponseModel;
import ru.egartech.balancepredictionservice.model.pagination.PaginationModel;
import ru.egartech.balancepredictionservice.repository.BalanceRepository;
import ru.egartech.balancepredictionservice.service.impl.BalanceServiceImpl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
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

        int countMonths = 3;
        int step = 3600;
        int startPageIndex = 1;
        int sizePage = 50;
        ReflectionTestUtils.setField(balanceService, "countMonths", countMonths);
        ReflectionTestUtils.setField(balanceService, "step", step);
        ReflectionTestUtils.setField(balanceService, "startPageIndex", startPageIndex);
        ReflectionTestUtils.setField(balanceService, "sizePage", sizePage);

    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3})
    void getBalanceMetricsFromExternalService_pagination(int totalPages) {
        BalanceDataResponseModel balanceDataResponseModel = new BalanceDataResponseModel();
        PaginationModel paginationModel = new PaginationModel();
        paginationModel.setTotalPages(totalPages);
        paginationModel.setSizePage(50);
        balanceDataResponseModel.setPagination(paginationModel);

        List<BalanceMetricDto> balanceMetricDtos =
                List.of(new BalanceMetricDto(), new BalanceMetricDto(), new BalanceMetricDto());

        when(balanceServiceClient.getBalanceRange(any(), any(), any(), anyInt(), anyInt(), anyInt()))
                .thenReturn(balanceDataResponseModel);
        when(balanceMapper.mapModelListToDtoList(any())).thenReturn(balanceMetricDtos);

        List<BalanceMetricDto> actualBalanceMetricDtos =
                balanceService.getBalanceMetricsFromExternalService(BalanceProvider.ALFA_BANK);

        verify(balanceServiceClient, times(totalPages))
                .getBalanceRange(any(), any(), any(), anyInt(), anyInt(), anyInt());
        verify(balanceMapper, times(totalPages)).mapModelListToDtoList(any());
        assertEquals(totalPages * balanceMetricDtos.size(), actualBalanceMetricDtos.size());
    }

    @Test
    void getLastBalance_happyPath() {
        when(balanceRepository.findFirstByBalanceProviderOrderByTimestampDesc(any()))
                .thenReturn(Optional.of(new BalanceEntity()));
        when(balanceMapper.mapEntityToDto(any())).thenReturn(new BalanceDto());

        balanceService.getLastBalance(any());

        verify(balanceRepository, times(1))
                .findFirstByBalanceProviderOrderByTimestampDesc(any());
        verify(balanceMapper, times(1)).mapEntityToDto(any());
    }

    @Test
    void getLastBalance_whenOptionalIsEmpty() {
        when(balanceRepository.findFirstByBalanceProviderOrderByTimestampDesc(any()))
                .thenReturn(Optional.empty());

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> balanceService.getLastBalance(BalanceProvider.ALFA_BANK)
        );

        assertEquals("Не найден последний прогнозируемый баланс для счета: ALFA_BANK", exception.getMessage());
    }

    @Test
    void saveBalance_happyPath() {
        when(balanceMapper.mapDtoToEntity(any())).thenReturn(new BalanceEntity());

        balanceService.saveBalance(any());

        verify(balanceMapper, times(1)).mapDtoToEntity(any());
        verify(balanceRepository, times(1)).save(any());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void isBalanceReplenishedOrIsNewBalance_happyPath(boolean isReplenished) {
        LocalDateTime now = LocalDateTime.now();
        List<BalanceMetricDto> balanceMetrics = getBalanceMetrics(now, isReplenished);
        BalanceDto lastBalance = new BalanceDto();
        lastBalance.setTimestamp(now.minusHours(balanceMetrics.size()).minusMinutes(1));

        when(balanceRepository.findFirstByBalanceProviderOrderByTimestampDesc(any()))
                .thenReturn(Optional.of(new BalanceEntity()));
        when(balanceMapper.mapEntityToDto(any())).thenReturn(lastBalance);

        boolean actualResult = balanceService.isBalanceReplenishedOrIsNewBalance(BalanceProvider.ALFA_BANK, balanceMetrics);

        verify(balanceRepository, times(1)).findFirstByBalanceProviderOrderByTimestampDesc(any());
        verify(balanceMapper, times(1)).mapEntityToDto(any());
        assertEquals(actualResult, isReplenished);
    }

    @Test
    void isBalanceReplenishedOrIsNewBalance_whenBalanceIsNew() {
        when(balanceRepository.findFirstByBalanceProviderOrderByTimestampDesc(any()))
                .thenReturn(Optional.empty());

        boolean actualResult = balanceService.isBalanceReplenishedOrIsNewBalance(BalanceProvider.ALFA_BANK, any());

        verify(balanceRepository, times(1)).findFirstByBalanceProviderOrderByTimestampDesc(any());
        assertTrue(actualResult);
    }

    @Test
    void calculateMetricsWithoutUpBalance_whenHappyPath() {
        LocalDateTime now = LocalDateTime.now();
        BalanceMetricDto dto1_1 = new BalanceMetricDto(now.minusHours(11), 10000L);
        BalanceMetricDto dto1_2 = new BalanceMetricDto(now.minusHours(10), 9000L);
        BalanceMetricDto dto1_3 = new BalanceMetricDto(now.minusHours(9), 8000L);
        BalanceMetricDto dto1_4 = new BalanceMetricDto(now.minusHours(8), 7000L);
        BalanceMetricDto dto1_5 = new BalanceMetricDto(now.minusHours(7), 15000L);
        BalanceMetricDto dto1_6 = new BalanceMetricDto(now.minusHours(6), 14000L);
        BalanceMetricDto dto1_7 = new BalanceMetricDto(now.minusHours(5), 13000L);
        BalanceMetricDto dto1_8 = new BalanceMetricDto(now.minusHours(4), 20000L);
        BalanceMetricDto dto1_9 = new BalanceMetricDto(now.minusHours(3), 19000L);
        BalanceMetricDto dto1_10 = new BalanceMetricDto(now.minusHours(2), 18000L);
        BalanceMetricDto dto1_11 = new BalanceMetricDto(now.minusHours(1), 17000L);
        BalanceMetricDto dto1_12 = new BalanceMetricDto(now, 16000L);
        List<BalanceMetricDto> sourceBalanceMetrics =
                List.of(dto1_1, dto1_2, dto1_3, dto1_4, dto1_5, dto1_6, dto1_7, dto1_8, dto1_9, dto1_10, dto1_11, dto1_12);
        List<BalanceMetricDto> test = new ArrayList<>(sourceBalanceMetrics);
        BalanceMetricDto dto2_1 = new BalanceMetricDto(now.minusHours(11), 10000L);
        BalanceMetricDto dto2_2 = new BalanceMetricDto(now.minusHours(10), 9000L);
        BalanceMetricDto dto2_3 = new BalanceMetricDto(now.minusHours(9), 8000L);
        BalanceMetricDto dto2_4 = new BalanceMetricDto(now.minusHours(8), 7000L);
        BalanceMetricDto dto2_5 = new BalanceMetricDto(now.minusHours(7), 6000L);
        BalanceMetricDto dto2_6 = new BalanceMetricDto(now.minusHours(6), 5000L);
        BalanceMetricDto dto2_7 = new BalanceMetricDto(now.minusHours(5), 4000L);
        BalanceMetricDto dto2_8 = new BalanceMetricDto(now.minusHours(4), 3000L);
        BalanceMetricDto dto2_9 = new BalanceMetricDto(now.minusHours(3), 2000L);
        BalanceMetricDto dto2_10 = new BalanceMetricDto(now.minusHours(2), 1000L);
        BalanceMetricDto dto2_11 = new BalanceMetricDto(now.minusHours(1), 0L);
        BalanceMetricDto dto2_12 = new BalanceMetricDto(now, -1000L);
        List<BalanceMetricDto> actualBalanceMetrics =
                List.of(dto2_1, dto2_2, dto2_3, dto2_4, dto2_5, dto2_6, dto2_7, dto2_8, dto2_9, dto2_10, dto2_11, dto2_12);
        //        List<BalanceMetricDto> sourceBalanceMetrics = ReadCsv.readBalanceMetricList();

        balanceService.calculateMetricsWithoutUpBalance(test);

        Assertions.assertEquals(test.size(), actualBalanceMetrics.size());
        Assertions.assertEquals(test.get(11), actualBalanceMetrics.get(11));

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
