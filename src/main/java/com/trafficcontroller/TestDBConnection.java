
package com.trafficcontroller;

import com.trafficcontroller.util.DBConnection;
import java.sql.Connection;

public class TestDBConnection {

    public static void main(String[] args) {

        Connection connection = DBConnection.getConnection();

        if (connection != null) {
            System.out.println("Database connection test PASSED!");

            try {
                connection.close();
                System.out.println("Connection closed.");
            } catch (Exception e) {
                e.printStackTrace();
            }

        } else {
            System.out.println("Database connection test FAILED!");
        }
    }
}
