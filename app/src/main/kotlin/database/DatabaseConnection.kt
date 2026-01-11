package database

import java.sql.Connection
import java.sql.DriverManager

object DatabaseConnection {
    private var connection: Connection? = null

    fun getConnection(): Connection {
        if (connection == null) {
            connection = DriverManager.getConnection("jdbc:sqlite:pemesanan.db")
        }
        return connection!!
    }
}
