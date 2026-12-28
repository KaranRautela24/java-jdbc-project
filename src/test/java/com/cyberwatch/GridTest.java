package com.cyberwatch;

import java.util.List;
import javax.swing.SwingUtilities;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class GridTest {
    @Test public void sortsScoresAndMissingIdsNumerically() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var table = OperationsPanel.grid("ID,Score", List.of(
                    List.of("10", "100"), List.of("—", "25"), List.of("2", "5")), 0, 1);
            table.getRowSorter().toggleSortOrder(1);
            assertEquals("5", table.getValueAt(0, 1));
            assertEquals("100", table.getValueAt(2, 1));
            table.getRowSorter().toggleSortOrder(0);
            assertEquals("—", table.getValueAt(0, 0));
            assertEquals("2", table.getValueAt(1, 0));
        });
    }
}
