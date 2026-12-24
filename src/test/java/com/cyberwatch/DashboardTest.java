package com.cyberwatch;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class DashboardTest {
    @Test
    public void accountWorkRunsOffTheEventThreadAndReturnsToIt() throws Exception {
        var completed = new CompletableFuture<Boolean>();
        SwingUtilities.invokeAndWait(() -> Main.runAsync(
                () -> !SwingUtilities.isEventDispatchThread(),
                background -> completed.complete(Boolean.TRUE.equals(background)
                        && SwingUtilities.isEventDispatchThread())));
        assertTrue(completed.get(5, TimeUnit.SECONDS));
    }

    @Test
    public void refreshContainsAllFourTotals() throws Exception {
        var overview = new Overview(List.of(), List.of(), List.of(), List.of(), "2026-12-24",
                new AdminDAO.DashboardStats(9, 4, 2, 0));
        var mapper = new ObjectMapper();
        var stats = mapper.readTree(mapper.writeValueAsBytes(overview)).get("stats");
        assertEquals(mapper.readTree("""
                {"totalUsers":9,"failedLogins":4,"openIncidents":2,"blockedAccounts":0}
                """), stats);
    }
}
