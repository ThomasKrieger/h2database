package org.h2.test.jdbc;

import com.vmlens.api.AllInterleavings;
import com.vmlens.api.AllInterleavingsBuilder;
import org.h2.test.TestDb;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

public class TestConnectionVMLens extends TestDb  {


    @Override
    @Test
    public void test() throws Exception {
        testCloseAndCreate();
        testSetSavepoint();
    }

    private void testCloseAndCreate() throws SQLException, InterruptedException {
        try (AllInterleavings allInterleavings = new AllInterleavingsBuilder()
                .withMaximumAlternatingOrders(10)
                .build("testJdbcConnectionVMLens.testCloseAndCreate")) {
            while (allInterleavings.hasNext()) {
                final Connection conn = getConnection(getTestName());
                Thread first = new Thread() {
                    @Override
                    public void run() {
                        try {
                            conn.close();
                        } catch (SQLException e) {
                                e.printStackTrace();
                        }
                    }
                };
                first.start();
                try{
                    conn.createStatement();
                } catch(org.h2.jdbc.JdbcSQLNonTransientConnectionException exp) {
                }
                first.join();
            }
        }
    }

    private void testSetSavepoint() throws SQLException, InterruptedException {
        try (AllInterleavings allInterleavings = new AllInterleavingsBuilder()
                .withMaximumAlternatingOrders(10)
                .build("testJdbcConnectionVMLens.testSetSavepoint")) {
            while (allInterleavings.hasNext()) {
                final Connection conn = getConnection(getTestName());
                Thread first = new Thread() {
                    @Override
                    public void run() {
                        try {
                            conn.setSavepoint();
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        }
                    }
                };
                first.start();
                conn.setSavepoint();
                first.join();
            }
        }
    }

}
