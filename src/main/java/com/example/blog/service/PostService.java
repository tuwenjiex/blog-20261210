package com.example.blog.service;

import com.example.blog.entity.Post;
import com.example.blog.repository.PostRepository;
import com.example.blog.util.HtmlHelper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PostService {

    public static final int PAGE_SIZE = 6;

    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public Page<Post> search(String keyword, String category, int page) {
        String kw = keyword == null ? "" : keyword.trim();
        String cat = category == null ? "" : category.trim();
        Pageable pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE,
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));
        return postRepository.search(kw, cat, pageable);
    }

    public List<String> categories() {
        return postRepository.findDistinctCategories();
    }

    public long count() {
        return postRepository.count();
    }

    public long totalViews() {
        return postRepository.sumViews();
    }

    @Transactional(readOnly = true)
    public List<Object[]> viewCounts() {
        return postRepository.findIdAndViews();
    }

    public Post get(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "文章不存在"));
    }

    /** 阅读文章：阅读量 +1 并返回最新内容。 */
    @Transactional
    public Post view(Long id) {
        if (!postRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "文章不存在");
        }
        postRepository.incrementViews(id);
        return get(id);
    }

    @Transactional
    public Post create(Post form) {
        Post post = new Post();
        apply(form, post);
        return postRepository.save(post);
    }

    @Transactional
    public Post update(Long id, Post form) {
        Post post = get(id);
        apply(form, post);
        return postRepository.save(post);
    }

    @Transactional
    public void delete(Long id) {
        if (!postRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "文章不存在");
        }
        postRepository.deleteById(id);
    }

    private void apply(Post form, Post post) {
        String cleanContent = HtmlHelper.sanitize(form.getContent());
        post.setTitle(form.getTitle() == null ? "" : form.getTitle().trim());
        post.setContent(cleanContent);

        String summary = form.getSummary() == null ? "" : form.getSummary().trim();
        if (summary.isEmpty()) {
            summary = HtmlHelper.shorten(HtmlHelper.plainText(cleanContent), 120);
        }
        post.setSummary(summary);

        String author = form.getAuthor() == null ? "" : form.getAuthor().trim();
        post.setAuthor(author.isEmpty() ? "博主" : author);

        String category = form.getCategory() == null ? "" : form.getCategory().trim();
        post.setCategory(category.isEmpty() ? "未分类" : category);

        post.setTags(form.getTags() == null ? "" : form.getTags().trim());
    }
}
