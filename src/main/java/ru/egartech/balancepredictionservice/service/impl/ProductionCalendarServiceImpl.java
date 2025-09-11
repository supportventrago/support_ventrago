package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.egartech.balancepredictionservice.client.ProductionCalendarClient;
import ru.egartech.balancepredictionservice.config.properties.RiskCoefficientProperties;
import ru.egartech.balancepredictionservice.dto.ProductionCalendarDto;
import ru.egartech.balancepredictionservice.dto.enumeration.ProductionCalendarDayType;
import ru.egartech.balancepredictionservice.entity.ProductionCalendarEntity;
import ru.egartech.balancepredictionservice.exception.BusinessException;
import ru.egartech.balancepredictionservice.mapper.ProductionCalendarMapper;
import ru.egartech.balancepredictionservice.repository.ProductionCalendarRepository;
import ru.egartech.balancepredictionservice.service.ProductionCalendarService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.IntStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductionCalendarServiceImpl implements ProductionCalendarService {

    private static final int HOURS_IN_DAY = 24;
    private static final int FIRST_DAY_IN_JANUARY = 1;
    private static final int LAST_DAY_IN_DECEMBER = 31;

    private final RiskCoefficientProperties riskCoefficientProperties;

    private final ProductionCalendarClient productionCalendarClient;
    private final ProductionCalendarRepository productionCalendarRepository;
    private final ProductionCalendarMapper productionCalendarMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ProductionCalendarDto> getCalendarBetweenDate(LocalDate from, LocalDate to) {
        log.debug("Начало работы метода getCalendarBetweenDate() сервиса ProductionCalendarServiceImpl");
        List<ProductionCalendarEntity> productionCalendarEntities = productionCalendarRepository.findAllByDateIsBetween(from, to);
        setRiskCoefficient(productionCalendarEntities);
        List<ProductionCalendarDto> productionCalendarDtos = productionCalendarMapper.mapListEntityToListDto(productionCalendarEntities);
        log.debug("Окончание работы метода getCalendarBetweenDate() сервиса ProductionCalendarServiceImpl");
        return productionCalendarDtos;
    }

    @Override
    public List<ProductionCalendarDto> getCalendarBetweenStartAndNextWorkday(LocalDate startPredictionInterval) {
        log.debug("Начало работы метода getCalendarBetweenStartAndNextWorkday() сервиса ProductionCalendarServiceImpl");
        List<ProductionCalendarEntity> productionCalendarEntityList =
                productionCalendarRepository.findAllBetweenNowAndNextWorkday(startPredictionInterval);
        List<ProductionCalendarDto> productionCalendarDtoList = productionCalendarMapper.mapListEntityToListDto(productionCalendarEntityList);
        log.debug("Найдено {} дней до следующего рабочего дня", productionCalendarEntityList.size());
        log.debug("Окончание работы метода getCalendarBetweenStartAndNextWorkday() сервиса ProductionCalendarServiceImpl");
        return productionCalendarDtoList;
    }

    @Override
    @Transactional(readOnly = true)
    public long getCountHoursToWorkDay() {
        log.debug("Начало работы метода getCountHoursToWorkDay() сервиса ProductionCalendarServiceImpl");
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDate tomorrowMonthLater = tomorrow.plusMonths(1);
        ProductionCalendarEntity nextWorkday = productionCalendarRepository
                .findByDateAfterAndType(tomorrow, tomorrowMonthLater, ProductionCalendarDayType.WORKDAY)
                .orElseThrow(() -> new BusinessException("Не найден следующий рабочий день по производственному календарю"));
        long hours = ChronoUnit.DAYS.between(today, nextWorkday.getDate()) * HOURS_IN_DAY;
        log.debug("До следующего рабочего дня примерно {} часа(ов)", hours);
        log.debug("Окончание работы метода getCountHoursToWorkDay() сервиса ProductionCalendarServiceImpl");
        return hours;
    }

    @Override
    @Transactional
    public void fillCalendarFromNextYear() {
        log.debug("Начало работы метода fillCalendarFromNextYear() сервиса ProductionCalendarServiceImpl");
        int nextYear = LocalDate.now().plusYears(1).getYear();
        fillCalendarFromYear(nextYear);
        log.debug("Окончание работы метода fillCalendarFromNextYear() сервиса ProductionCalendarServiceImpl");
    }

    @Override
    @Transactional
    public void fillCalendarFromCurrentYear() {
        log.debug("Начало работы метода fillCalendarFromCurrentYear() сервиса ProductionCalendarServiceImpl");
        int currentYear = LocalDate.now().getYear();
        LocalDate from = LocalDate.of(currentYear, Month.JANUARY, FIRST_DAY_IN_JANUARY);
        LocalDate to = LocalDate.of(currentYear, Month.DECEMBER, LAST_DAY_IN_DECEMBER);
        List<ProductionCalendarEntity> calendarForCurrentYear = productionCalendarRepository.findAllByDateIsBetween(from, to);
        if (calendarForCurrentYear.isEmpty()) {
            fillCalendarFromYear(currentYear);
        } else {
            log.info("На текущий год производственный календарь уже заполнен");
        }
        log.debug("Окончание работы метода fillCalendarFromCurrentYear() сервиса ProductionCalendarServiceImpl");
    }

    public void fillCalendarFromYear(int year) {
        log.debug("Начало работы метода fillCalendarFromYear() сервиса ProductionCalendarServiceImpl");
        log.info("Производственный календарь заполняется на {} год", year);
        LocalDate firstDayOfNextYear = LocalDate.of(year, Month.JANUARY, FIRST_DAY_IN_JANUARY);
        List<Integer> rowCalendarResponse = productionCalendarClient.getCalendarFromYear(year);
        List<ProductionCalendarEntity> productionCalendarEntities = IntStream.range(0, rowCalendarResponse.size())
                .mapToObj(i -> {
                    ProductionCalendarEntity productionCalendarEntity = new ProductionCalendarEntity();
                    productionCalendarEntity.setDate(firstDayOfNextYear.plusDays(i));
                    ProductionCalendarDayType type = switch (rowCalendarResponse.get(i)) {
                        case 0 -> ProductionCalendarDayType.WORKDAY;
                        case 1 -> ProductionCalendarDayType.NON_WORKDAY;
                        default -> {
                            String text = String.format("Значение типа рабочего дня %s не замаплено", rowCalendarResponse.get(i));
                            throw new BusinessException(text);
                        }
                    };
                    productionCalendarEntity.setType(type);
                    productionCalendarEntity.setRiskCoefficient(BigDecimal.ONE);
                    return productionCalendarEntity;
                }).toList();
        productionCalendarRepository.saveAll(productionCalendarEntities);
        log.debug("Окончание работы метода fillCalendarFromYear() сервиса ProductionCalendarServiceImpl");
    }

    public void setRiskCoefficient(List<ProductionCalendarEntity> productionCalendarEntities) {
        log.info("Коэффициенты рисков из настроек: \n{}", riskCoefficientProperties.getRiskCoefficientToString());
        log.debug("Установка основных коэффициентов риска");
        productionCalendarEntities.forEach(productionCalendarEntity -> {
            if (ProductionCalendarDayType.NON_WORKDAY.equals(productionCalendarEntity.getType())) { // выходной день
                productionCalendarEntity.setRiskCoefficient(riskCoefficientProperties.getNonWorkdayRisk());
            } else {
                productionCalendarEntity.setRiskCoefficient(riskCoefficientProperties.getWorkdayRisk());
            }
        });
        log.debug("Установка коэффициентов риска для дней, окружающих выходные, а так же установка ручных значений коэффициентов");
        IntStream.range(0, productionCalendarEntities.size() - 1)
                .forEach(i -> {
                    if (ProductionCalendarDayType.NON_WORKDAY.equals(productionCalendarEntities.get(i).getType())) {
                        if (i > 0 && ProductionCalendarDayType.WORKDAY.equals(productionCalendarEntities.get(i - 1).getType())) {
                            productionCalendarEntities.get(i - 1).setRiskCoefficient(riskCoefficientProperties.getNearNonWorkdayRisk());
                        }
                        if (i > 1 && ProductionCalendarDayType.WORKDAY.equals(productionCalendarEntities.get(i - 1).getType()) &&
                                ProductionCalendarDayType.WORKDAY.equals(productionCalendarEntities.get(i - 2).getType())) {
                            productionCalendarEntities.get(i - 2).setRiskCoefficient(riskCoefficientProperties.getTwoDaysBeforeAndLaterNonWorkdayRisk());
                        }
                        if (i < productionCalendarEntities.size() - 1 &&
                                ProductionCalendarDayType.WORKDAY.equals(productionCalendarEntities.get(i + 1).getType())) {
                            productionCalendarEntities.get(i + 1).setRiskCoefficient(riskCoefficientProperties.getNearNonWorkdayRisk());
                        }
                        if (i < productionCalendarEntities.size() - 2 &&
                                ProductionCalendarDayType.WORKDAY.equals(productionCalendarEntities.get(i + 1).getType()) &&
                                ProductionCalendarDayType.WORKDAY.equals(productionCalendarEntities.get(i + 2).getType())) {
                            productionCalendarEntities.get(i + 2).setRiskCoefficient(riskCoefficientProperties.getTwoDaysBeforeAndLaterNonWorkdayRisk());
                        }
                    }
                    String stringMonthDay = productionCalendarEntities.get(i).getDate().format(DateTimeFormatter.ofPattern("MM-dd"));
                    if (riskCoefficientProperties.getManualRiskMap().containsKey(stringMonthDay)) {
                        productionCalendarEntities.get(i).setRiskCoefficient(riskCoefficientProperties.getManualRiskMap().get(stringMonthDay));
                    }
                });
    }
}
