package com.logistics.qa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.qa.entity.KnowledgeBase;
import com.logistics.qa.service.KnowledgeBaseService;
import com.logistics.qa.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeBaseController {

    @Autowired
    private KnowledgeBaseService knowledgeBaseService;

    @GetMapping("/list")
    public Result<Page<KnowledgeBase>> getList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category) {
        Page<KnowledgeBase> result = knowledgeBaseService.getList(page, size, category);
        return Result.ok(result);
    }

    @GetMapping("/{id}")
    public Result<KnowledgeBase> getById(@PathVariable Long id) {
        KnowledgeBase kb = knowledgeBaseService.getById(id);
        if (kb == null) {
            return Result.error(404, "知识条目不存在");
        }
        return Result.ok(kb);
    }

    @PostMapping("/create")
    public Result<KnowledgeBase> create(@RequestBody KnowledgeBase knowledgeBase) {
        KnowledgeBase created = knowledgeBaseService.create(knowledgeBase);
        return Result.ok(created);
    }

    @PutMapping("/update")
    public Result<KnowledgeBase> update(@RequestBody KnowledgeBase knowledgeBase) {
        KnowledgeBase updated = knowledgeBaseService.update(knowledgeBase);
        return Result.ok(updated);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = knowledgeBaseService.delete(id);
        return Result.ok(result);
    }

    @GetMapping("/search")
    public Result<List<KnowledgeBase>> search(@RequestParam String keyword) {
        List<KnowledgeBase> results = knowledgeBaseService.searchByTitle(keyword);
        return Result.ok(results);
    }
}
