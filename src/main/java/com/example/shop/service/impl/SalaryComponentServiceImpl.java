package com.example.shop.service.impl;

import com.example.shop.entity.SalaryComponent;
import com.example.shop.repository.SalaryComponentRepository;
import com.example.shop.service.SalaryComponentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class SalaryComponentServiceImpl implements SalaryComponentService {

    @Autowired
    private SalaryComponentRepository salaryComponentRepository;

    @Override
    public List<SalaryComponent> getAllComponents() {
        return salaryComponentRepository.findAll();
    }

    @Override
    public List<SalaryComponent> getComponentsByType(String type) {
        return salaryComponentRepository.findByTypeOrderByNameAsc(type);
    }

    @Override
    public SalaryComponent getComponentById(Long id) {
        return salaryComponentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Salary component not found with id: " + id));
    }

    @Override
    public SalaryComponent createComponent(SalaryComponent component) {
        // Validate
        if (component.getName() == null || component.getName().trim().isEmpty()) {
            throw new RuntimeException("Component name is required");
        }

        if (component.getType() == null ||
                (!component.getType().equals("ALLOWANCE") && !component.getType().equals("DEDUCTION"))) {
            throw new RuntimeException("Component type must be ALLOWANCE or DEDUCTION");
        }

        if (component.getValue() == null) {
            component.setValue(BigDecimal.ZERO);
        }

        if (component.getIsPercentage() == null) {
            component.setIsPercentage(false);
        }

        return salaryComponentRepository.save(component);
    }

    @Override
    public SalaryComponent updateComponent(Long id, SalaryComponent component) {
        SalaryComponent existing = getComponentById(id);

        existing.setName(component.getName());
        existing.setType(component.getType());
        existing.setValue(component.getValue() != null ? component.getValue() : BigDecimal.ZERO);
        existing.setIsPercentage(component.getIsPercentage() != null ? component.getIsPercentage() : false);

        return salaryComponentRepository.save(existing);
    }

    @Override
    public void deleteComponent(Long id) {
        SalaryComponent component = getComponentById(id);
        salaryComponentRepository.delete(component);
    }
}