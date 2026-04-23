package edu.univ.erp;

import java.sql.Connection;

import edu.univ.erp.data.DatabaseFactory;

public class Main {
    public static void main(String[] args) {
        System.out.println("--- Starting Database Check ---");

        try (Connection conn = DatabaseFactory.getAuthConnection()) {
            if (conn != null) {
                System.out.println("✅ SUCCESS: Connected to Auth DB!");
            }
        } catch (Exception e) {
            System.out.println("❌ ERROR: Could not connect to Auth DB.");
            e.printStackTrace();
        }

        try (Connection conn = DatabaseFactory.getErpConnection()) {
            if (conn != null) {
                System.out.println("✅ SUCCESS: Connected to ERP DB!");
            }
        } catch (Exception e) {
            System.out.println("❌ ERROR: Could not connect to ERP DB.");
            e.printStackTrace();
        }
    }
}
