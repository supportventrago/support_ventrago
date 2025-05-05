package ru.egartech.balancepredictionservice.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.egartech.balancepredictionservice.client.ProductionCalendarClient;
import ru.egartech.balancepredictionservice.dto.enumeration.ProductionCalendarDayType;
import ru.egartech.balancepredictionservice.entity.ProductionCalendarEntity;
import ru.egartech.balancepredictionservice.exception.BusinessException;
import ru.egartech.balancepredictionservice.repository.ProductionCalendarRepository;
import ru.egartech.balancepredictionservice.service.ProductionCalendarService;

import java.time.LocalDate;
import java.time.Month;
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

    private final ProductionCalendarClient productionCalendarClient;
    private final ProductionCalendarRepository productionCalendarRepository;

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
            log.debug("На текущий год производственный календарь уже заполнен");
        }
        log.debug("Окончание работы метода fillCalendarFromCurrentYear() сервиса ProductionCalendarServiceImpl");
    }

    private void fillCalendarFromYear(int year) {
        log.debug("Начало работы метода fillCalendarFromYear() сервиса ProductionCalendarServiceImpl");
        log.debug("Производственный календарь заполняется на {} год", year);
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
                    return productionCalendarEntity;
                }).toList();
        productionCalendarRepository.saveAll(productionCalendarEntities);
        log.debug("Окончание работы метода fillCalendarFromYear() сервиса ProductionCalendarServiceImpl");
    }
}
