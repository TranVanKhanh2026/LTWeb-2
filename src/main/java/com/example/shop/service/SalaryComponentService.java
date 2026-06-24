package com.example.shop.service;

import com.example.shop.entity.SalaryComponent;

import java.util.List;

public interface SalaryComponentService {

    List<SalaryComponent> getAllComponents();

    List<SalaryComponent> getComponentsByType(String type);

    SalaryComponent getComponentById(Long id);

    SalaryComponent createComponent(SalaryComponent component);

    SalaryComponent updateComponent(Long id, SalaryComponent component);

    void deleteComponent(Long id);
}