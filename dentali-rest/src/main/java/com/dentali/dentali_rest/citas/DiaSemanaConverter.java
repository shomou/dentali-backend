package com.dentali.dentali_rest.citas;

import java.time.DayOfWeek;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter 
public class DiaSemanaConverter implements AttributeConverter<DayOfWeek, Short> {

    @Override 
    public Short convertToDatabaseColumn(DayOfWeek dia){
        return dia == null ? null : (short) dia.getValue();
    }

    @Override
    public DayOfWeek convertToEntityAttribute(Short valor) {
        return valor == null ? null : DayOfWeek.of(valor);
    }

}
