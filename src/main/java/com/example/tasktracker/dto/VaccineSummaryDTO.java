package com.example.tasktracker.dto;

public class VaccineSummaryDTO {

    private Long id;
    private String name;
    private String manufacturer;
    private Integer stockDoses;

    public VaccineSummaryDTO() {
    }

    public VaccineSummaryDTO(Long id, String name, String manufacturer, Integer stockDoses) {
        this.id = id;
        this.name = name;
        this.manufacturer = manufacturer;
        this.stockDoses = stockDoses;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public Integer getStockDoses() {
        return stockDoses;
    }
}
