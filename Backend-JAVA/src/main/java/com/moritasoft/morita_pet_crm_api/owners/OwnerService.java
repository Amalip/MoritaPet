package com.moritasoft.morita_pet_crm_api.owners;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class OwnerService {

    private final OwnerRepository ownerRepository;

    public OwnerService(OwnerRepository ownerRepository) {
        this.ownerRepository = ownerRepository;
    }

    @Transactional
    public OwnerResponse createFromClinicVisit(CreateOwnerRequest request) {
        if (ownerRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe un cliente registrado con ese número de teléfono"
            );
        }

        Owner owner = Owner.fromClinicVisit(
            request.fullName(),
            request.phoneNumber(),
            request.email(),
            request.notes()
        );

        return OwnerResponse.from(ownerRepository.save(owner));
    }

    @Transactional
    public OwnerResponse findOrCreateFromWhatsApp(String fullName, String phoneNumber) {
        Owner owner = ownerRepository.findByPhoneNumber(phoneNumber)
            .orElseGet(() -> ownerRepository.save(
                Owner.fromWhatsApp(fullName, phoneNumber)
            ));

        return OwnerResponse.from(owner);
    }

    @Transactional(readOnly = true)
    public List<OwnerResponse> findAll() {
        return ownerRepository.findAll()
            .stream()
            .map(OwnerResponse::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public OwnerResponse findOwnerByPhoneNumber(String phoneNumber) {
        Owner owner = ownerRepository.findByPhoneNumber(phoneNumber)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No se encontró un cliente con el teléfono: " + phoneNumber
            ));

        return OwnerResponse.from(owner);
    }

    @Transactional
    public OwnerResponse update(Long id, UpdateOwnerRequest request) {
        Owner owner = ownerRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No se encontró el cliente con id: " + id
            ));

        if (ownerRepository.existsByPhoneNumberAndIdNot(request.phoneNumber(), id)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe otro cliente registrado con ese número de teléfono"
            );
        }

        owner.update(
            request.fullName(),
            request.phoneNumber(),
            request.email(),
            request.notes()
        );

        return OwnerResponse.from(owner);
    }

    @Transactional
    public OwnerResponse markVisited(Long id) {
        Owner owner = ownerRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No se encontró el cliente con id: " + id
            ));

        owner.markVisited(Instant.now());
        return OwnerResponse.from(owner);
    }
}