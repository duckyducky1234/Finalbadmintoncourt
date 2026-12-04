
package com.ducky.booking.dao;

import com.ducky.booking.config.DatabaseConnection;
import com.ducky.booking.exception.*;
import java.sql.*;

public final class JdbcTransactionManager {

    private final DatabaseConnection database;

    public JdbcTransactionManager(DatabaseConnection db) {
        this.database = db;
    }

    @FunctionalInterface
    public interface Work<T> {
        T run(Connection c) throws SQLException;
    }

    public <T> T read(Work<T> work) {
        return transaction(work);
    }

    public <T> T transaction(Work<T> work) {

        try (Connection c = database.open()) {

            c.setAutoCommit(false);

            try {
                database.selectTransactionSchema(c);

                T result = work.run(c);

                c.commit();
                return result;

            } catch (Exception e) {
                c.rollback();

                if (e instanceof SQLException sql) {
                    throw sql;
                }

                if (e instanceof RuntimeException rt) {
                    throw rt;
                }

                throw new IllegalStateException(e);
            }

        } catch (SQLException e) {

            // Temporary database debugging
            System.err.println("===== DATABASE ERROR =====");
            System.err.println("SQLSTATE: " + e.getSQLState());
            System.err.println("MESSAGE: " + e.getMessage());

            if (e instanceof org.postgresql.util.PSQLException pg) {
                var detail = pg.getServerErrorMessage();

                if (detail != null) {
                    System.err.println(
                        "CONSTRAINT: " + detail.getConstraint()
                    );

                    System.err.println(
                        "TABLE: " + detail.getTable()
                    );
                }
            }

            e.printStackTrace();

            // PostgreSQL unique constraint violation
            if ("23505".equals(e.getSQLState())) {
                throw new BusinessException(
                    "CONFLICT",
                    "Dữ liệu đã tồn tại hoặc khung giờ vừa được người khác giữ.",
                    409
                );
            }

            throw new DataAccessException(e);
        }
    }
}
