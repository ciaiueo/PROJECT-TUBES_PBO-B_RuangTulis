package com.ruangtulis.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.ruangtulis.database.Database;
import com.ruangtulis.model.Admin;
import com.ruangtulis.model.Pelanggan;
import com.ruangtulis.model.User;

//Class UserDAO digunakan untuk mengambil data pengguna dari database.
public class UserDAO {

    //Mencari pengguna berdasarkan username.
    public User cariBerdasarkanUsername(String username)
            throws SQLException {

        String sql = """
                SELECT
                    u.id_user,
                    u.nama,
                    u.username,
                    u.password,
                    u.role,
                    p.id_pelanggan
                FROM users u
                LEFT JOIN pelanggan p
                    ON u.id_user = p.id_user
                WHERE u.username = ?
                """;

        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    int idUser = result.getInt("id_user");
                    String nama = result.getString("nama");
                    String usernameDB =
                            result.getString("username");
                    String passwordDB =
                            result.getString("password");
                    String role = result.getString("role");

                    if (role.equalsIgnoreCase("Admin")) {

                        return new Admin(
                                idUser,
                                nama,
                                usernameDB,
                                passwordDB
                        );

                    } else if (role.equalsIgnoreCase("Pelanggan")) {

                        int idPelanggan =
                                result.getInt("id_pelanggan");

                        return new Pelanggan(
                                idUser,
                                nama,
                                usernameDB,
                                passwordDB,
                                idPelanggan
                        );
                    }
                }
            }
        }

        return null;
    }
}