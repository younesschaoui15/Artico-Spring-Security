package com.chaoui.artico.repository;

import com.chaoui.artico.entity.Author;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {

    /*
    * Examples of solution for N+1 problem
    * Instead of fetching all authors with their articles using "findAll()"
    * */

    @EntityGraph(attributePaths = {"articles"})
    List<Author> findAllWithArticles1();

    @Query("""
       SELECT a
       FROM Author a
       JOIN FETCH a.articles
       """)
    List<Author> findAllWithArticles2();
}
