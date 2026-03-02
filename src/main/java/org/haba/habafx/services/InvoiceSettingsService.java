package org.haba.habafx.services;

import org.haba.habafx.dto.requests.UpdateInvoiceSettingsRequest;
import org.haba.habafx.dto.responses.InvoiceSettingsResponse;
import org.haba.habafx.entities.InvoiceSettings;
import org.haba.habafx.entities.User;
import org.haba.habafx.enums.InvoicePaperSize;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.InvoiceSettingsRepository;
import org.haba.habafx.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InvoiceSettingsService {

    private final InvoiceSettingsRepository invoiceSettingsRepository;
    private final UserRepository userRepository;

    @Autowired
    public InvoiceSettingsService(InvoiceSettingsRepository invoiceSettingsRepository,
                                  UserRepository userRepository) {
        this.invoiceSettingsRepository = invoiceSettingsRepository;
        this.userRepository = userRepository;
    }

    public InvoiceSettingsResponse getCurrentSettings() {
        InvoiceSettings settings = getOrCreateDefaultSettings();
        return mapToResponse(settings);
    }

    public InvoiceSettingsResponse getSettingsById(Integer id) {
        InvoiceSettings settings = invoiceSettingsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("InvoiceSettings", id));
        return mapToResponse(settings);
    }

    public InvoiceSettingsResponse updateSettings(UpdateInvoiceSettingsRequest request, Integer updatedById) {
        InvoiceSettings settings = getOrCreateDefaultSettings();
        return updateSettingsInternal(settings, request, updatedById);
    }

    public InvoiceSettingsResponse updateSettingsById(Integer id, UpdateInvoiceSettingsRequest request, Integer updatedById) {
        InvoiceSettings settings = invoiceSettingsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("InvoiceSettings", id));
        return updateSettingsInternal(settings, request, updatedById);
    }

    private InvoiceSettingsResponse updateSettingsInternal(InvoiceSettings settings, UpdateInvoiceSettingsRequest request, Integer updatedById) {
        User updatedBy = userRepository.findById(updatedById)
                .orElseThrow(() -> new ResourceNotFoundException("User", updatedById));

        if (request.getCompanyName() != null) {
            String companyName = request.getCompanyName().trim();
            if (companyName.isEmpty()) {
                throw new ValidationException("Company name cannot be empty");
            }
            settings.setCompanyName(companyName);
        }
        if (request.getCompanyAddress() != null) {
            settings.setCompanyAddress(request.getCompanyAddress().trim());
        }
        if (request.getCompanyPhone() != null) {
            settings.setCompanyPhone(request.getCompanyPhone().trim());
        }
        if (request.getCompanyEmail() != null) {
            settings.setCompanyEmail(request.getCompanyEmail().trim());
        }
        if (request.getCompanyTin() != null) {
            settings.setCompanyTin(request.getCompanyTin().trim());
        }
        if (request.getLogoUrl() != null) {
            settings.setLogoUrl(request.getLogoUrl().trim());
        }
        if (request.getHeaderText() != null) {
            settings.setHeaderText(request.getHeaderText().trim());
        }
        if (request.getFooterText() != null) {
            settings.setFooterText(request.getFooterText().trim());
        }
        if (request.getShowLogo() != null) {
            settings.setShowLogo(request.getShowLogo());
        }
        if (request.getShowTin() != null) {
            settings.setShowTin(request.getShowTin());
        }
        if (request.getShowCashier() != null) {
            settings.setShowCashier(request.getShowCashier());
        }
        if (request.getShowExchangeRate() != null) {
            settings.setShowExchangeRate(request.getShowExchangeRate());
        }
        if (request.getShowTransactionReference() != null) {
            settings.setShowTransactionReference(request.getShowTransactionReference());
        }
        InvoicePaperSize paperSelection =
                request.getPaperSize() != null ? request.getPaperSize() : request.getPaperType();
        if (paperSelection != null) {
            settings.setPaperSize(paperSelection);
        }
        if (request.getPrintCopies() != null) {
            if (request.getPrintCopies() < 1) {
                throw new ValidationException("Print copies must be at least 1");
            }
            settings.setPrintCopies(request.getPrintCopies());
        }
        if (request.getInvoicePrefix() != null) {
            String prefix = request.getInvoicePrefix().trim();
            if (prefix.isEmpty()) {
                throw new ValidationException("Invoice prefix cannot be empty");
            }
            settings.setInvoicePrefix(prefix);
        }
        if (request.getNextInvoiceNumber() != null) {
            if (request.getNextInvoiceNumber() < 1) {
                throw new ValidationException("Next invoice number must be positive");
            }
            settings.setNextInvoiceNumber(request.getNextInvoiceNumber());
        }
        if (request.getResetNumberDaily() != null) {
            settings.setResetNumberDaily(request.getResetNumberDaily());
        }
        if (request.getIsActive() != null) {
            settings.setIsActive(request.getIsActive());
        }

        settings.setUpdatedBy(updatedBy);
        settings = invoiceSettingsRepository.save(settings);
        return mapToResponse(settings);
    }

    private InvoiceSettings getOrCreateDefaultSettings() {
        return invoiceSettingsRepository.findFirstByIsActiveTrueOrderByIdAsc()
                .orElseGet(() -> {
                    InvoiceSettings settings = new InvoiceSettings();
                    settings.setCompanyName("HabaFX Forex Bureau");
                    settings.setPaperSize(InvoicePaperSize.RECEIPT_80MM);
                    settings.setPrintCopies(1);
                    settings.setInvoicePrefix("INV");
                    settings.setNextInvoiceNumber(1L);
                    settings.setShowLogo(true);
                    settings.setShowTin(true);
                    settings.setShowCashier(true);
                    settings.setShowExchangeRate(true);
                    settings.setShowTransactionReference(true);
                    settings.setResetNumberDaily(false);
                    settings.setIsActive(true);
                    return invoiceSettingsRepository.save(settings);
                });
    }

    private InvoiceSettingsResponse mapToResponse(InvoiceSettings settings) {
        InvoiceSettingsResponse response = new InvoiceSettingsResponse();
        response.setId(settings.getId());
        response.setCompanyName(settings.getCompanyName());
        response.setCompanyAddress(settings.getCompanyAddress());
        response.setCompanyPhone(settings.getCompanyPhone());
        response.setCompanyEmail(settings.getCompanyEmail());
        response.setCompanyTin(settings.getCompanyTin());
        response.setLogoUrl(settings.getLogoUrl());
        response.setHeaderText(settings.getHeaderText());
        response.setFooterText(settings.getFooterText());
        response.setShowLogo(settings.getShowLogo());
        response.setShowTin(settings.getShowTin());
        response.setShowCashier(settings.getShowCashier());
        response.setShowExchangeRate(settings.getShowExchangeRate());
        response.setShowTransactionReference(settings.getShowTransactionReference());
        response.setPaperSize(settings.getPaperSize());
        response.setPaperType(settings.getPaperSize());
        response.setPrintCopies(settings.getPrintCopies());
        response.setInvoicePrefix(settings.getInvoicePrefix());
        response.setNextInvoiceNumber(settings.getNextInvoiceNumber());
        response.setResetNumberDaily(settings.getResetNumberDaily());
        response.setIsActive(settings.getIsActive());
        response.setCreatedAt(settings.getCreatedAt());
        response.setUpdatedAt(settings.getUpdatedAt());
        if (settings.getUpdatedBy() != null) {
            response.setUpdatedById(settings.getUpdatedBy().getId());
            response.setUpdatedByName(settings.getUpdatedBy().getName());
        }
        return response;
    }
}
