package dao

import database.DatabaseConnection
import model.Pemesanan

class PemesananDAO {

    fun insert(p: Pemesanan) {
        val sql = "INSERT INTO pemesanan (nama, film, jam, kursi) VALUES (?,?,?,?)"
        val ps = DatabaseConnection.getConnection().prepareStatement(sql)
        ps.setString(1, p.nama)
        ps.setString(2, p.film)
        ps.setString(3, p.jam)
        ps.setString(4, p.kursi)
        ps.executeUpdate()
    }

    fun getAll(): List<Pemesanan> {
        val list = mutableListOf<Pemesanan>()
        val rs = DatabaseConnection.getConnection()
            .createStatement()
            .executeQuery("SELECT * FROM pemesanan")

        while (rs.next()) {
            list.add(
                Pemesanan(
                    id = rs.getInt("id"),
                    nama = rs.getString("nama"),
                    film = rs.getString("film"),
                    jam = rs.getString("jam"),
                    kursi = rs.getString("kursi")
                )
            )
        }
        return list
    }

    fun delete(id: Int) {
        val sql = "DELETE FROM pemesanan WHERE id=?"
        val ps = DatabaseConnection.getConnection().prepareStatement(sql)
        ps.setInt(1, id)
        ps.executeUpdate()
    }

    fun update(p: Pemesanan) {
        val sql = "UPDATE pemesanan SET nama=?, film=?, jam=?, kursi=? WHERE id=?"
        val ps = DatabaseConnection.getConnection().prepareStatement(sql)
        ps.setString(1, p.nama)
        ps.setString(2, p.film)
        ps.setString(3, p.jam)
        ps.setString(4, p.kursi)
        ps.setInt(5,p.id)
        ps.executeUpdate()
    }

    fun getKursiTerpesan(): Set<String> {
        val kursiSet = mutableSetOf<String>()
        val sql = "SELECT kursi FROM pemesanan"

        val rs = DatabaseConnection.getConnection()
            .createStatement()
            .executeQuery(sql)

        while (rs.next()) {
            kursiSet.add(rs.getString("kursi"))
        }
        return kursiSet
    }

    fun search(keyword: String): List<Pemesanan> {
        val list = mutableListOf<Pemesanan>()
        val sql = """
        SELECT * FROM pemesanan
        WHERE nama LIKE ? OR film LIKE ?
    """

        val ps = DatabaseConnection.getConnection().prepareStatement(sql)
        ps.setString(1, "%$keyword%")
        ps.setString(2, "%$keyword%")

        val rs = ps.executeQuery()
        while (rs.next()) {
            list.add(
                Pemesanan(
                    id = rs.getInt("id"),
                    nama = rs.getString("nama"),
                    film = rs.getString("film"),
                    jam = rs.getString("jam"),
                    kursi = rs.getString("kursi")
                )
            )
        }
        return list
    }
}
