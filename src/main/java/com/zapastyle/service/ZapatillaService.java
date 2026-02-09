package com.zapastyle.service;

import com.zapastyle.model.Zapatilla;
import java.util.List;

public interface ZapatillaService {
    Zapatilla add(Zapatilla z);
    List<Zapatilla> listAll();
    Zapatilla findById(Long id);
    Zapatilla consultarPorId(Long id);
    List<Zapatilla> findByNombre(String nombre);
    List<Zapatilla> findByCategoria(String categoria);
    boolean delete(Long id);
}
