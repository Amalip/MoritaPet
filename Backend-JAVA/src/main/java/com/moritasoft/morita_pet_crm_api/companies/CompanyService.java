package com.moritasoft.morita_pet_crm_api.companies;

import org.springframework.stereotype.Service;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;

    public CompanyService(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public Company getReferenceById(Long companyId) {
        return companyRepository.getReferenceById(companyId);
    }

}