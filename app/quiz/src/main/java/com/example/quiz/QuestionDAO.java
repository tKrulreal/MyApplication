package com.example.quiz;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface QuestionDAO {
    @Insert
    void insert(Question question);
    @Insert
    void insertAll(List<Question> questions);
    @Query("SELECT * FROM Question where id = :id")
    Question getQuestionById(int id);
    @Query("SELECT * FROM Question")
    List<Question> getAllQuestions();
    @Delete
    void deleteQuestion(Question question);

    @Update
    void updateQuestion(Question question);

}
