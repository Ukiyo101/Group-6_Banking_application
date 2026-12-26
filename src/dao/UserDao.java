/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author DELL
 */
// dao/UserDao.java

import database.Db;
import model.User;

public class UserDao {
    public int save(User u) throws java.sql.SQLException {
        return Db.update("INSERT INTO users(name,email,phone,doc_type,id_path,selfie_path) VALUES(?,?,?,?,?,?)",
            u.name(), u.email(), u.phone(), u.docType(), u.idPath(), u.selfiePath());
    }
}