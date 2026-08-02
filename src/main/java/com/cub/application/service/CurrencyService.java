package com.cub.application.service;

import com.cub.application.entity.Currency;
import com.cub.application.repository.CurrencyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CurrencyService {

    private final CurrencyRepository currencyRepository;

    @Autowired
    public CurrencyService(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }

    public List<Currency> findAll() {
        return currencyRepository.findAll();
    }

    public Optional<Currency> findByCode(String code) {
        return currencyRepository.findById(code);
    }

    public Optional<Currency> save(Currency currency) {
        if (currency.getCode() != null && currencyRepository.existsById(currency.getCode())) {
            return Optional.empty();
        }
        return Optional.of(currencyRepository.save(currency));
    }

    public Optional<Currency> update(String code, Currency updatedCurrency) {
        return currencyRepository.findById(code).map(existing -> {
            existing.setName(updatedCurrency.getName());
            return currencyRepository.save(existing);
        });
    }

    public void delete(String code) {
        currencyRepository.deleteById(code);
    }
}
