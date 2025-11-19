package model.data;

import javafx.css.converter.StringConverter;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;
import javafx.util.converter.NumberStringConverter;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public class FormattageCellule<S> extends TableCell<S, Double> {
   private final DecimalFormat format;

    public FormattageCellule(String pattern) {
        this.format = new DecimalFormat(pattern);
    }

    @Override
    protected void updateItem(Double item, boolean empty) {
        super.updateItem(item, empty);

        if (empty || item == null) {
            setText(null);
        } else {
            setText(format.format(item));
        }
    }
}