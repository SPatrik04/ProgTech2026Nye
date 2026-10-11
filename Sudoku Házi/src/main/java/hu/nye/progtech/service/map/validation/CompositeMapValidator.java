package hu.nye.progtech.service.map.validation;

import java.util.List;

import hu.nye.progtech.model.MapVO;
import hu.nye.progtech.service.exceptions.MapValidationException;

public class CompositeMapValidator implements MapValidatorInterface {

    private final List<MapValidatorInterface> validators;

    public CompositeMapValidator(List<MapValidatorInterface> validators) {
        this.validators = validators;
    }

    @Override
    public void validate(MapVO map) throws MapValidationException {
        for (MapValidatorInterface validator : validators) {
            validator.validate(map);
        }
    }
}