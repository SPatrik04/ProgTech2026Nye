package hu.nye.progtech.service.map.validation;

import java.util.HashSet;
import java.util.Set;

import hu.nye.progtech.model.MapVO;
import hu.nye.progtech.service.exceptions.MapValidationException;

public class ColumnValidator implements MapValidatorInterface {

    @Override
    public void validate(MapVO map) throws MapValidationException {
        int[][] lines = map.getMap();
        int numberOfRows = map.getNumberOfRows();
        int numberOfColumns = map.getNumberOfColumns();

        for (int j = 0; j < numberOfColumns; j++) {
            Set<Integer> set = new HashSet<>();
            for (int i = 0; i < numberOfRows; i++) {
                int val = lines[i][j];
                if (val < 0 || val > 9) {
                    throw new MapValidationException("Nem megfelelő érték (%d, %d): %d.".formatted(i, j, val));
                }
                if (val != 0) {
                    if (!set.add(val)) {
                        throw new MapValidationException("Ismétlődő szám a(z) %d. oszlopban.".formatted(j + 1));
                    }
                }
            }
        }
    }
}