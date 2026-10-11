package hu.nye.progtech.service.map.validation;

import java.util.HashSet;
import java.util.Set;

import hu.nye.progtech.model.MapVO;
import hu.nye.progtech.service.exceptions.MapValidationException;

public class BoxValidator implements MapValidatorInterface {

    @Override
    public void validate(MapVO map) throws MapValidationException {
        int[][] lines = map.getMap();
        int numberOfRows = map.getNumberOfRows();
        int numberOfColumns = map.getNumberOfColumns();

        if (numberOfRows != 9 || numberOfColumns != 9) {
            return;
        }

        for (int boxRow = 0; boxRow < 3; boxRow++) {
            for (int boxCol = 0; boxCol < 3; boxCol++) {
                Set<Integer> set = new HashSet<>();
                for (int i = boxRow * 3; i < boxRow * 3 + 3; i++) {
                    for (int j = boxCol * 3; j < boxCol * 3 + 3; j++) {
                        int val = lines[i][j];
                        if (val != 0) {
                            if (!set.add(val)) {
                                throw new MapValidationException(
                                        "Ismétlődő szám a(z) (%d, %d) koordinátájú 3x3-as blokkban."
                                                .formatted(boxRow + 1, boxCol + 1)
                                );
                            }
                        }
                    }
                }
            }
        }
    }
}