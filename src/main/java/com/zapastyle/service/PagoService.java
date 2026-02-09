package com.zapastyle.service;

import com.zapastyle.model.Pago;
import com.zapastyle.repository.PagoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@SuppressWarnings("null")
public class PagoService {
    
    @Autowired
    private PagoRepository pagoRepository;
    
    public Pago save(Pago pago) {
        return pagoRepository.save(pago);
    }
}