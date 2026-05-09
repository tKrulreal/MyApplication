package com.example.myapplication;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PersonDao {

    @Insert
    void insert(Person person);

    @Query("SELECT * FROM person")
    List<Person> getAll();
    @Query("SELECT * FROM person WHERE id = :id")
    Person getPersonById(int id);
    //xoa person
    @Query("DELETE FROM person WHERE id = :id")
    void deletePersonById(int id);
}