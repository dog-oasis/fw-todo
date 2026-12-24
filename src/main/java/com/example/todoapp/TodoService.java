package com.example.todoapp;

import java.util.List;
import java.time.LocalDate;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TodoService {

    private static final int PAGE_SIZE = 10;

    private final TodoMapper todoMapper;

    public TodoService(TodoMapper todoMapper) {
        this.todoMapper = todoMapper;
    }

    public List<Todo> search(String keyword, String category, String order) {
        return todoMapper.searchAll(keyword, category, order, null, null, true);
    }

    public List<Todo> search(String keyword, String category, String order, boolean showCompleted) {
        return todoMapper.searchAll(keyword, category, order, null, null, showCompleted);
    }

    public List<Todo> searchPage(String keyword, String category, String order, boolean showCompleted,
            int page) {
        return todoMapper.search(keyword, category, order, null, null, showCompleted,
                PAGE_SIZE, (page - 1) * PAGE_SIZE);
    }

    public int count(String keyword, String category, boolean showCompleted) {
        return todoMapper.count(keyword, category, showCompleted);
    }

    public List<Todo> search(String keyword, String category, String order, LocalDate from, LocalDate to) {
        return todoMapper.searchAll(keyword, category, order, from, to, true);
    }

    public Todo findById(Long id) {
        return todoMapper.findById(id);
    }

    public int create(Todo todo) {
        int result = todoMapper.insert(todo);
        log.info("登録 id={}", todo.getId());
        return result;
    }

    public int update(Todo todo) {
        int result = todoMapper.update(todo);
        log.info("編集 id={}", todo.getId());
        return result;
    }

    public int delete(Long id) {
        int result = todoMapper.deleteById(id);
        log.info("削除 id={}", id);
        return result;
    }
}
