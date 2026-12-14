package com.placewise.service;

import com.placewise.dao.CompanyDAO;
import com.placewise.database.DatabaseConnection;
import com.placewise.exception.AuthorizationException;
import com.placewise.exception.ValidationException;
import com.placewise.model.Company;
import com.placewise.security.SessionManager;
import com.placewise.util.ValidationUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service managing corporate partners, company listings, and organizational metadata.
 */
public class CompanyService {

    private final CompanyDAO companyDAO = new CompanyDAO();
    private final MockDataStore mockStore = MockDataStore.getInstance();

    public List<Company> getAllCompanies() {
        if (DatabaseConnection.getInstance().isAvailable()) {
            return companyDAO.findAll();
        }
        return new ArrayList<>(mockStore.companies.values());
    }

    public List<Company> getActiveCompanies() {
        if (DatabaseConnection.getInstance().isAvailable()) {
            return companyDAO.findActive();
        }
        return mockStore.companies.values().stream()
                .filter(Company::isActive)
                .collect(Collectors.toList());
    }

    public Optional<Company> getCompanyById(int id) {
        if (DatabaseConnection.getInstance().isAvailable()) {
            return companyDAO.findById(id);
        }
        return Optional.ofNullable(mockStore.companies.get(id));
    }

    public int saveCompany(Company company) {
        if (!SessionManager.getInstance().isAdmin()) {
            throw new AuthorizationException("Only administrators can add or modify partner companies.");
        }
        if (company == null) {
            throw new ValidationException("Company payload cannot be null.", "company");
        }
        ValidationUtil.requireNonBlank(company.getName(), "name", "Company name cannot be blank.");
        if (ValidationUtil.isNonEmpty(company.getWebsite()) && !ValidationUtil.isValidUrl(company.getWebsite())) {
            throw new ValidationException("Please enter a valid company website URL (e.g., https://company.com).", "website");
        }
        if (DatabaseConnection.getInstance().isAvailable()) {
            if (company.getId() > 0) {
                companyDAO.update(company);
                return company.getId();
            } else {
                return companyDAO.create(company);
            }
        } else {
            if (company.getId() <= 0) {
                company.setId(mockStore.nextCompId());
            }
            mockStore.companies.put(company.getId(), company);
            return company.getId();
        }
    }

    public List<Company> searchCompanies(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllCompanies();
        }
        String term = keyword.trim().toLowerCase();
        return getAllCompanies().stream()
                .filter(c -> (c.getName() != null && c.getName().toLowerCase().contains(term)) ||
                        (c.getIndustry() != null && c.getIndustry().toLowerCase().contains(term)) ||
                        (c.getHeadquarters() != null && c.getHeadquarters().toLowerCase().contains(term)))
                .collect(Collectors.toList());
    }
}