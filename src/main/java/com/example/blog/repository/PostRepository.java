package com.example.blog.repository;

import com.example.blog.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {

    @Query("select p from Post p where " +
            "(:keyword = '' or lower(p.title) like lower(concat('%', :keyword, '%')) " +
            " or lower(coalesce(p.summary, '')) like lower(concat('%', :keyword, '%')) " +
            " or lower(p.content) like lower(concat('%', :keyword, '%'))) " +
            "and (:category = '' or p.category = :category)")
    Page<Post> search(@Param("keyword") String keyword,
                      @Param("category") String category,
                      Pageable pageable);

    @Query("select distinct p.category from Post p where p.category is not null and p.category <> '' order by p.category")
    List<String> findDistinctCategories();

    @Query("select coalesce(sum(p.views), 0) from Post p")
    long sumViews();

    @Query("select p.id, p.views from Post p")
    List<Object[]> findIdAndViews();

    @Modifying(clearAutomatically = true)
    @Query("update Post p set p.views = p.views + 1 where p.id = :id")
    int incrementViews(@Param("id") Long id);
}
