package com.example.todoapp;

import java.util.List;
import java.time.LocalDate;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TodoMapper {
    List<Todo> search(@Param("keyword") String keyword, @Param("category") String category,
            @Param("order") String order, @Param("from") LocalDate from, @Param("to") LocalDate to,
            @Param("showCompleted") boolean showCompleted, @Param("limit") int limit,
            @Param("offset") int offset);

    List<Todo> searchAll(@Param("keyword") String keyword, @Param("category") String category,
            @Param("order") String order, @Param("from") LocalDate from, @Param("to") LocalDate to,
            @Param("showCompleted") boolean showCompleted);

    int count(@Param("keyword") String keyword, @Param("category") String category,
            @Param("showCompleted") boolean showCompleted);

    int insert(Todo todo);

    Todo findById(@Param("id") Long id);

    int update(Todo todo);

    int deleteById(@Param("id") Long id);
}
