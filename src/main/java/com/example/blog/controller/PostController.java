package com.example.blog.controller;

import com.example.blog.entity.Post;
import com.example.blog.service.PostService;
import com.example.blog.util.HtmlHelper;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;

@Controller
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/posts";
    }

    @GetMapping("/posts")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String category,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Page<Post> posts = postService.search(keyword, category, page);
        model.addAttribute("posts", posts);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("category", category == null ? "" : category);
        model.addAttribute("categories", postService.categories());
        model.addAttribute("totalPosts", postService.count());
        model.addAttribute("totalViews", postService.totalViews());
        return "index";
    }

    @GetMapping("/posts/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("post", postService.view(id));
        return "post/detail";
    }

    @GetMapping("/posts/new")
    public String createForm(Model model, Authentication authentication) {
        Post post = new Post();
        String author = (authentication != null && authentication.isAuthenticated())
                ? authentication.getName()
                : "博主";
        post.setAuthor(author);
        model.addAttribute("post", post);
        model.addAttribute("categories", postService.categories());
        return "post/form";
    }

    @PostMapping("/posts")
    public String create(@Valid @ModelAttribute("post") Post post,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        rejectEmptyContent(post, result);
        if (result.hasErrors()) {
            model.addAttribute("categories", postService.categories());
            return "post/form";
        }
        Post saved = postService.create(post);
        redirectAttributes.addFlashAttribute("message", "文章发布成功");
        return "redirect:/posts/" + saved.getId();
    }

    @GetMapping("/posts/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("post", postService.get(id));
        model.addAttribute("categories", postService.categories());
        return "post/form";
    }

    @PostMapping("/posts/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("post") Post post,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        post.setId(id);
        rejectEmptyContent(post, result);
        if (result.hasErrors()) {
            model.addAttribute("categories", postService.categories());
            return "post/form";
        }
        postService.update(id, post);
        redirectAttributes.addFlashAttribute("message", "文章修改成功");
        return "redirect:/posts/" + id;
    }

    @PostMapping("/posts/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        postService.delete(id);
        redirectAttributes.addFlashAttribute("message", "文章已删除");
        return "redirect:/posts";
    }

    private void rejectEmptyContent(Post post, BindingResult result) {
        if (!result.hasFieldErrors("content")
                && HtmlHelper.plainText(post.getContent()).isEmpty()) {
            result.rejectValue("content", "blank", "正文不能为空");
        }
    }
}
