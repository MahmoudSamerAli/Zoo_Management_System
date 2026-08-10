package com.zoo.factory.report;

import com.zoo.domain.model.Animal;
import com.zoo.domain.model.Enclosure;
import com.zoo.domain.model.enums.HealthStatus;
import com.zoo.domain.report.Report;
import com.zoo.domain.service.AnimalService;
import com.zoo.domain.service.EnclosureService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AnimalReportGenerator extends ReportGenerator {
    @Override
    protected Report generateReport() {
        List<String> headers = List.of("Statistic", "Value");
        List<List<String>> rows = new ArrayList<>();
        var animals = AnimalService.getInstance().getAllAnimals();

        rows.add(List.of("Total Animals", String.valueOf(animals.size())));
        Map<String, Long> speciesCount = animals.stream()
                .collect(Collectors.groupingBy(a -> a.getSpecies().getCommonName(), Collectors.counting()));
        
        for (Map.Entry<String, Long> e : speciesCount.entrySet())
            rows.add(List.of("  " + e.getKey(), String.valueOf(e.getValue())));
        
        Map<String, Long> encCount = animals.stream()
                .collect(Collectors.groupingBy(a -> {
                    String eid = a.getEnclosureId();
                    Enclosure enc = EnclosureService.getInstance().getAllEnclosures().stream()
                            .filter(en -> en.getId().equals(eid)).findFirst().orElse(null);
                    return enc != null ? enc.getName() : "Unassigned";
                }, Collectors.counting()));
        
        for (Map.Entry<String, Long> e : encCount.entrySet())
            rows.add(List.of("  " + e.getKey(), String.valueOf(e.getValue())));
        
        rows.add(List.of("Male", String.valueOf(animals.stream().filter(a -> a.getGender().name().equals("MALE")).count())));
        rows.add(List.of("Female", String.valueOf(animals.stream().filter(a -> a.getGender().name().equals("FEMALE")).count())));
        
        Map<HealthStatus, Long> health = animals.stream()
                .collect(Collectors.groupingBy(Animal::getHealthStatus, Collectors.counting()));
        
        for (Map.Entry<HealthStatus, Long> e : health.entrySet())
            rows.add(List.of("  " + e.getKey().toString(), String.valueOf(e.getValue())));
        
        LocalDate now = LocalDate.now();
        long young = animals.stream().filter(a -> a.getBirthDate() != null && a.getBirthDate().plusYears(1).isAfter(now)).count();
        long adult = animals.stream().filter(a -> a.getBirthDate() != null && !a.getBirthDate().plusYears(1).isAfter(now) && !a.getBirthDate().plusYears(5).isAfter(now)).count();
        long senior = animals.stream().filter(a -> a.getBirthDate() != null && a.getBirthDate().plusYears(5).isBefore(now)).count();
        rows.add(List.of("Young (<1 year)", String.valueOf(young)));
        rows.add(List.of("Adult (1-5 years)", String.valueOf(adult)));
        rows.add(List.of("Senior (>5 years)", String.valueOf(senior)));

        return new Report(headers, rows);
    }
}